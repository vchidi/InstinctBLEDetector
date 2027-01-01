package com.lucyago.instinctradiolab;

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
import java.util.Collections;
import java.util.UUID;

/**
 * Two explicit roles, generic non-connectable laboratory beacon only.
 * No patient peripherals, GATT, pairing, NFC, internet, logging or device identifiers.
 */
public class RadioActivity extends Activity {
    private static final ParcelUuid LAB = new ParcelUuid(UUID.fromString(RadioWindow.LAB_UUID));
    private static final int SCAN = 1, BEACON = 2;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private TextView heading, timer, status, details;
    private Button scanButton, beaconButton, stopButton;
    private int role = 0, requestedRole = 0, lastRole = 0;
    private boolean visible = false, broadcasting = false;
    private RadioWindow window;
    private BluetoothLeScanner scanner;
    private ScanCallback scanCallback;
    private BluetoothLeAdvertiser advertiser;
    private AdvertiseCallback advCallback;
    private final Runnable tick = new Runnable() {
        public void run() {
            if (role == 0 || window == null) return;
            if (window.remainingSeconds(SystemClock.elapsedRealtime()) == 0) {
                finishRun(role == SCAN
                        ? (window.count > 0 ? "FIN: baliza LAB recibida" : "FIN: no se recibió la baliza")
                        : (broadcasting ? "FIN: emisión de prueba" : "FIN: emisión no confirmada"));
                return;
            }
            render();
            ui.postDelayed(this, 200);
        }
    };
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = (int)(16 * getResources().getDisplayMetrics().density);
        l.setPadding(pad, pad, pad, pad);
        scroll.addView(l);
        heading = label(l, "RADIO LAB v9\nSIN GLUCOSA REAL", 16);
        timer = label(l, "-- s", 28);
        status = label(l, "Reloj: recibir. Android: emitir.", 15);
        details = label(l, "Solo una baliza artificial propia.", 13);
        scanButton = button(l, "RECIBIR · 90 s", () -> choose(SCAN));
        beaconButton = button(l, "EMITIR · 120 s", () -> choose(BEACON));
        stopButton = button(l, "PARAR", () -> finishRun("Prueba finalizada manualmente"));
        setContentView(scroll);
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
    private Button button(LinearLayout l, String value, Runnable task) {
        Button b = new Button(this);
        b.setText(value);
        b.setOnClickListener(v -> task.run());
        l.addView(b, new LinearLayout.LayoutParams(-1, -2));
        return b;
    }
    private String requiredPermission(int type) {
        if (Build.VERSION.SDK_INT >= 31) {
            return type == SCAN ? Manifest.permission.BLUETOOTH_SCAN : Manifest.permission.BLUETOOTH_ADVERTISE;
        }
        return type == SCAN ? Manifest.permission.ACCESS_FINE_LOCATION : null;
    }
    private void choose(int type) {
        if (!visible || role != 0 || requestedRole != 0) return;
        String permission = requiredPermission(type);
        if (permission != null && checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            requestedRole = type;
            render();
            requestPermissions(new String[]{permission}, 9);
        } else begin(type);
    }
    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] grants) {
        super.onRequestPermissionsResult(code, permissions, grants);
        if (code != 9) return;
        int type = requestedRole;
        requestedRole = 0;
        if (type != 0 && visible && grants.length > 0 && grants[0] == PackageManager.PERMISSION_GRANTED)
            begin(type);
        else { status.setText("Permiso no concedido o prueba cancelada. Pulsa de nuevo."); render(); }
    }
    private void begin(int type) {
        if (!visible || role != 0) return;
        window = new RadioWindow(SystemClock.elapsedRealtime(), type == SCAN ? 90000 : 120000);
        role = type;
        lastRole = type;
        broadcasting = false;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        try {
            BluetoothManager manager = getSystemService(BluetoothManager.class);
            BluetoothAdapter adapter = manager == null ? null : manager.getAdapter();
            if (adapter == null) { finishRun("Bluetooth LE no disponible"); return; }
            if (type == SCAN) startReceiver(adapter);
            else startBeacon(adapter);
            if (role != 0) ui.post(tick);
        } catch (RuntimeException e) {
            finishRun("No se pudo iniciar: " + e.getClass().getSimpleName());
        }
    }
    private void startReceiver(BluetoothAdapter adapter) {
        scanner = adapter.getBluetoothLeScanner();
        if (scanner == null) { finishRun("Bluetooth apagado o receptor no disponible"); return; }
        ScanCallback cb = new ScanCallback() {
            @Override public void onScanResult(int type, ScanResult result) {
                ui.post(() -> {
                    if (scanCallback != this || role != SCAN || window == null) return;
                    ScanRecord rec = result == null ? null : result.getScanRecord();
                    boolean own = rec != null && rec.getServiceUuids() != null
                            && rec.getServiceUuids().contains(LAB);
                    if (own) {
                        window.accept(true, result.getTimestampNanos() / 1000000, result.getRssi());
                        if (window.count > 0) status.setText("Baliza LAB recibida");
                        render();
                    }
                });
            }
            @Override public void onScanFailed(int code) {
                ui.post(() -> { if (scanCallback == this) finishRun("Escaneo rechazado. Código " + code); });
            }
        };
        scanCallback = cb;
        scanner.startScan(Collections.singletonList(new ScanFilter.Builder().setServiceUuid(LAB).build()),
                new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                        .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES).setReportDelay(0).build(), cb);
        status.setText("Buscando únicamente baliza LAB");
    }
    private void startBeacon(BluetoothAdapter adapter) {
        advertiser = adapter.getBluetoothLeAdvertiser();
        if (advertiser == null) { finishRun("Emisor BLE no disponible o Bluetooth apagado"); return; }
        AdvertiseCallback cb = new AdvertiseCallback() {
            @Override public void onStartSuccess(AdvertiseSettings settings) {
                ui.post(() -> {
                    if (advCallback != this || role != BEACON) return;
                    broadcasting = true;
                    status.setText("Baliza LAB emitiendo. Inicia el reloj.");
                    render();
                });
            }
            @Override public void onStartFailure(int code) {
                ui.post(() -> { if (advCallback == this) finishRun("Emisión rechazada. Código " + code); });
            }
        };
        advCallback = cb;
        advertiser.startAdvertising(new AdvertiseSettings.Builder()
                        .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
                        .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM)
                        .setConnectable(false).setTimeout(120000).build(),
                new AdvertiseData.Builder().setIncludeDeviceName(false).setIncludeTxPowerLevel(false)
                        .addServiceUuid(LAB).build(), cb);
        status.setText("Iniciando baliza LAB...");
    }
    private void finishRun(String message) {
        ui.removeCallbacks(tick);
        ScanCallback oldScan = scanCallback;
        AdvertiseCallback oldAdv = advCallback;
        scanCallback = null;
        advCallback = null;
        int previous = role;
        role = 0;
        broadcasting = false;
        boolean stopError = false;
        try { if (scanner != null && oldScan != null) scanner.stopScan(oldScan); }
        catch (RuntimeException e) { stopError = true; }
        try { if (advertiser != null && oldAdv != null) advertiser.stopAdvertising(oldAdv); }
        catch (RuntimeException e) { stopError = true; }
        scanner = null;
        advertiser = null;
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        timer.setText(previous == 0 ? "-- s" : "FIN");
        status.setText(stopError ? message + "\nParada no confirmada." : message);
        render();
    }
    private void render() {
        scanButton.setEnabled(role == 0 && requestedRole == 0);
        beaconButton.setEnabled(role == 0 && requestedRole == 0);
        stopButton.setEnabled(role != 0);
        if (window != null && role != 0)
            timer.setText(window.remainingSeconds(SystemClock.elapsedRealtime()) + " s");
        if (window != null) {
            if (window.count > 0) {
                details.setText("Anuncios LAB: " + window.count + "\nPrimero: " + window.firstDelayMs()
                        + " ms\nRSSI último: " + window.rssi + " dBm\nMayor intervalo: "
                        + window.largestGap + " ms");
            } else details.setText(lastRole == BEACON ? "Sin nombre ni datos personales." : "Anuncios LAB recibidos: 0");
        }
    }
    @Override public void onStart() { super.onStart(); visible = true; }
    @Override public void onStop() {
        visible = false; requestedRole = 0;
        if (role != 0) finishRun("Prueba detenida al salir");
        super.onStop();
    }
}
