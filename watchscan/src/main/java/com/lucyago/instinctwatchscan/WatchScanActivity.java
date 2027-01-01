package com.lucyago.instinctwatchscan;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.*;
import java.util.UUID;

/** Foreground advertisement observation only, on retired laboratory equipment. */
public class WatchScanActivity extends Activity {
    private static final ParcelUuid REFERENCE = new ParcelUuid(UUID.fromString(ScanWindow.REFERENCE_UUID));
    private final Handler ui = new Handler(Looper.getMainLooper());
    private TextView countdown, status, detail;
    private CheckBox retired;
    private Button start, stop;
    private boolean running, resumed;
    private ScanWindow window;
    private BluetoothLeScanner scanner;
    private ScanCallback callback;
    private final Runnable tick = new Runnable() {
        public void run() {
            if (!running || window == null) return;
            if (window.expired(SystemClock.elapsedRealtime())) {
                finish(true, "Escaneo completo");
                return;
            }
            render();
            ui.postDelayed(this, 250);
        }
    };
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        int h = (int)(18 * getResources().getDisplayMetrics().density);
        l.setPadding(h, h, h, h);
        scroll.addView(l);
        label(l, "INSTINCT WATCH v10\nSIN GLUCOSA", 16);
        retired = new CheckBox(this);
        retired.setText("Solo sensor retirado\no equipo de prueba");
        l.addView(retired);
        countdown = label(l, "90 s", 28);
        status = label(l, "Sin conexión al sensor", 14);
        start = new Button(this);
        start.setText("ESCANEAR");
        l.addView(start, new LinearLayout.LayoutParams(-1, -2));
        stop = new Button(this);
        stop.setText("PARAR");
        l.addView(stop, new LinearLayout.LayoutParams(-1, -2));
        detail = label(l, "Anuncios: —\nCoincidencias: —", 14);
        setContentView(scroll);
        retired.setOnCheckedChangeListener((b, checked) -> render());
        start.setOnClickListener(v -> choose());
        stop.setOnClickListener(v -> finish(false, "Prueba cancelada"));
        render();
    }
    private TextView label(LinearLayout l, String value, int sp) {
        TextView t = new TextView(this);
        t.setGravity(Gravity.CENTER);
        t.setTextSize(sp);
        t.setText(value);
        l.addView(t);
        return t;
    }
    private String requiredPermission() {
        return Build.VERSION.SDK_INT >= 31 ? Manifest.permission.BLUETOOTH_SCAN
                : Manifest.permission.ACCESS_FINE_LOCATION;
    }
    private void choose() {
        if (running || !resumed || !retired.isChecked()) return;
        String permission = requiredPermission();
        if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{permission}, 10);
            return;
        }
        begin();
    }
    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] grants) {
        super.onRequestPermissionsResult(code, permissions, grants);
        if (code != 10) return;
        status.setText(grants.length > 0 && grants[0] == PackageManager.PERMISSION_GRANTED
                ? "Permiso concedido. Pulsa ESCANEAR." : "Permiso no concedido.");
    }
    private void begin() {
        window = new ScanWindow(SystemClock.elapsedRealtime());
        running = true;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        try {
            BluetoothManager manager = getSystemService(BluetoothManager.class);
            BluetoothAdapter adapter = manager == null ? null : manager.getAdapter();
            scanner = adapter == null ? null : adapter.getBluetoothLeScanner();
            if (scanner == null) { finish(false, "Bluetooth no disponible"); return; }
            callback = new ScanCallback() {
                @Override public void onScanResult(int type, ScanResult result) {
                    ui.post(() -> consume(this, result));
                }
                @Override public void onBatchScanResults(java.util.List<ScanResult> results) {
                    ui.post(() -> { if (results != null) for (ScanResult r : results) consume(this,r); });
                }
                @Override public void onScanFailed(int code) {
                    ui.post(() -> { if (running && callback == this) finish(false, "Error BLE " + code); });
                }
            };
            // Count all anonymous callbacks (radio control), then check reference UUID only.
            // No device objects, addresses, payload bytes, names, storage or transmission.
            scanner.startScan(null, new ScanSettings.Builder()
                    .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                    .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
                    .setReportDelay(0).build(), callback);
            status.setText("Observando anuncios BLE");
            tick.run();
        } catch (RuntimeException e) {
            finish(false, "Error: " + e.getClass().getSimpleName());
        }
    }
    private void consume(ScanCallback source, ScanResult result) {
        if (!running || callback != source || window == null || result == null) return;
        ScanRecord rec = result.getScanRecord();
        boolean matches = rec != null && rec.getServiceUuids() != null
                && rec.getServiceUuids().contains(REFERENCE);
        window.accept(SystemClock.elapsedRealtime(), result.getTimestampNanos() / 1000000L,
                matches, result.isConnectable(), result.getRssi());
    }
    private void render() {
        start.setEnabled(resumed && !running && retired.isChecked());
        retired.setEnabled(!running);
        stop.setEnabled(running);
        if (window == null) return;
        if (running) countdown.setText(window.remainingSeconds(SystemClock.elapsedRealtime())+" s");
        String report = "Anuncios: "+window.total+"\nCoinciden: "+window.matching
                +"\nAnuncian conexión: "+window.connectable;
        if (window.matching > 0) report += "\nPrimero: "+window.firstDelayMs()+" ms"
                +"\nRSSI: "+window.weakest+" a "+window.strongest+" dBm"
                +(window.maxGap >= 0 ? "\nMayor intervalo conjunto: "+window.maxGap+" ms" : "");
        detail.setText(report);
    }
    private void finish(boolean complete, String message) {
        if (!running) return;
        running = false;
        ui.removeCallbacks(tick);
        ScanCallback old = callback;
        callback = null;
        boolean stopped = true;
        try { if (scanner != null && old != null) scanner.stopScan(old); }
        catch (RuntimeException e) { stopped = false; }
        scanner = null;
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        countdown.setText(complete && stopped ? "FIN" : "PARCIAL");
        String result = complete && stopped
                ? window.total == 0 ? "Sin anuncios observados"
                : window.matching == 0 ? "Radio recibe; sin coincidencia UUID"
                : "UUID compatible observado; identidad no confirmada"
                : "Resultado parcial; no inferir ausencia";
        status.setText(message+"\n"+result+(stopped ? "" : "\nParada no confirmada."));
        retired.setChecked(false);
        render();
    }
    @Override public void onResume() { super.onResume(); resumed = true; render(); }
    @Override public void onPause() {
        resumed = false;
        if (running) finish(false, "Prueba detenida al salir");
        super.onPause();
    }
    @Override public void onDestroy() {
        if (running) finish(false, "Prueba detenida al cerrar");
        ui.removeCallbacks(tick);
        super.onDestroy();
    }
}
