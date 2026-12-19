package com.lucyago.instinctpassive;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * V7 passive edition: no GATT, NFC, pairing, writes, access to credentials, network or glucose.
 * The laboratory flow demo is synthetic and never calls any Bluetooth API.
 */
public class MainActivity extends Activity {
    private static final UUID REFERENCE_SERVICE = UUID.fromString("089810cc-ef89-11e9-81b4-2a2ae2dbcce4");
    private static final long SCAN_MS = 90000;
    private static final int REQUEST_SCAN = 100;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final PhaseClock clock = new PhaseClock();
    private final Set<BluetoothDevice> devices = new HashSet<>();
    private final Map<BluetoothDevice, CandidateStats> candidates = new HashMap<>();
    private BluetoothLeScanner scanner;
    private ScanCallback activeCallback;
    private TextView countdown, summary, report;
    private Button scanButton, demoButton, cancelButton, shareButton;
    private boolean scanning, demo;
    private int advertisements, compatibleAds;
    private long generation;
    private int demoStage;
    private long demoStageStarted;
    private final Runnable tick = this::tick;

    private static final class CandidateStats {
        int count, connectable, min = 127, max = -127;
        long sum, last = -1, minGap = Long.MAX_VALUE, maxGap;
        void add(ScanResult r) {
            count++;
            int rssi = r.getRssi();
            min = Math.min(min, rssi); max = Math.max(max, rssi); sum += rssi;
            if (r.isConnectable()) {
                connectable++;
                long t = r.getTimestampNanos() / 1000000L;
                if (last >= 0 && t >= last) {
                    long gap = t - last;
                    minGap = Math.min(minGap, gap); maxGap = Math.max(maxGap, gap);
                }
                if (t >= last) last = t;
            }
        }
        String describe() {
            return count + " anuncios, " + connectable + " conectables; RSSI medio "
                    + (sum / count) + " dBm, rango " + min + " a " + max + " dBm"
                    + (minGap == Long.MAX_VALUE ? "" : "; intervalo entre conectables " + minGap + "–" + maxGap + " ms");
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 24, 28, 24);
        TextView title = new TextView(this);
        title.setText("Instinct Go · v7 pasiva");
        title.setTextSize(24);
        layout.addView(title);
        TextView description = new TextView(this);
        description.setText("Escaneo de anuncios BLE sin conexiones. No desconectes MiniMed Go. "
                + "La simulación de laboratorio no utiliza Bluetooth ni muestra glucosa real.");
        layout.addView(description);
        countdown = new TextView(this);
        countdown.setTextSize(26);
        countdown.setText("Listo");
        layout.addView(countdown);
        summary = new TextView(this);
        summary.setText("Sin prueba en curso.");
        layout.addView(summary);
        scanButton = new Button(this);
        scanButton.setText("Escanear 90 segundos");
        layout.addView(scanButton);
        demoButton = new Button(this);
        demoButton.setText("Simular fases (sin sensor)");
        layout.addView(demoButton);
        cancelButton = new Button(this);
        cancelButton.setText("Cancelar");
        layout.addView(cancelButton);
        shareButton = new Button(this);
        shareButton.setText("Compartir informe");
        layout.addView(shareButton);
        report = new TextView(this);
        report.setText("Instinct Go v7 · sin prueba");
        report.setTextIsSelectable(true);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(report);
        layout.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(layout);
        scanButton.setOnClickListener(v -> beginScan());
        demoButton.setOnClickListener(v -> beginDemo());
        cancelButton.setOnClickListener(v -> finishRun("Cancelado por la usuaria", false));
        shareButton.setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, "Instinct Go v7 · informe anónimo");
            send.putExtra(Intent.EXTRA_TEXT, report.getText().toString());
            startActivity(Intent.createChooser(send, "Compartir informe"));
        });
        updateButtons();
    }

    private long now() { return SystemClock.elapsedRealtime(); }
    private boolean busy() { return scanning || demo; }
    private void updateButtons() {
        scanButton.setEnabled(!busy());
        demoButton.setEnabled(!busy());
        cancelButton.setEnabled(busy());
        shareButton.setEnabled(!busy());
        if (busy()) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }
    private void log(String message) { report.append("\n" + message); }

    private void beginScan() {
        if (busy()) return;
        String permission = Build.VERSION.SDK_INT >= 31 ?
                Manifest.permission.BLUETOOTH_SCAN : Manifest.permission.ACCESS_FINE_LOCATION;
        if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{permission}, REQUEST_SCAN);
            return;
        }
        try {
            BluetoothManager manager = (BluetoothManager) getSystemService(BLUETOOTH_SERVICE);
            BluetoothAdapter adapter = manager == null ? null : manager.getAdapter();
            scanner = adapter == null ? null : adapter.getBluetoothLeScanner();
            if (scanner == null) {
                countdown.setText("Bluetooth no disponible");
                summary.setText("Activa Bluetooth en el Samsung y vuelve a escanear.");
                return;
            }
        } catch (SecurityException | IllegalStateException ex) {
            countdown.setText("Bluetooth no disponible");
            summary.setText("No se pudo acceder al escáner. Revisa permisos y Bluetooth.");
            return;
        }
        devices.clear(); candidates.clear(); advertisements = compatibleAds = 0;
        report.setText("Instinct Go v7 · ESCANEO REAL PASIVO · 90 s");
        final long token = ++generation;
        clock.start("Escaneando", now(), SCAN_MS);
        scanning = true;
        activeCallback = new ScanCallback() {
            @Override public void onScanResult(int type, ScanResult result) {
                handler.post(() -> consume(token, result));
            }
            @Override public void onBatchScanResults(java.util.List<ScanResult> results) {
                handler.post(() -> {
                    for (ScanResult r : results) consume(token, r);
                });
            }
            @Override public void onScanFailed(int code) {
                handler.post(() -> {
                    if (scanning && token == generation)
                        finishRun("Error Android BLE " + code, false);
                });
            }
        };
        try {
            scanner.startScan(null, new ScanSettings.Builder()
                    .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(), activeCallback);
            updateButtons();
            tick();
        } catch (SecurityException | IllegalStateException ex) {
            finishRun("No se pudo iniciar: " + ex.getClass().getSimpleName(), false);
        }
    }

    private void consume(long token, ScanResult result) {
        if (!scanning || generation != token || clock.expired(now()) ||
                result == null || result.getScanRecord() == null) return;
        advertisements++;
        BluetoothDevice device = result.getDevice();
        devices.add(device); // Only held in memory during the scan; never exported.
        if (result.getScanRecord().getServiceUuids() == null) return;
        boolean compatible = false;
        for (android.os.ParcelUuid uuid : result.getScanRecord().getServiceUuids()) {
            if (REFERENCE_SERVICE.equals(uuid.getUuid())) { compatible = true; break; }
        }
        if (!compatible) return;
        compatibleAds++;
        CandidateStats stats = candidates.get(device);
        if (stats == null) {
            stats = new CandidateStats();
            candidates.put(device, stats);
        }
        stats.add(result);
    }

    private void tick() {
        handler.removeCallbacks(tick);
        if (!busy()) return;
        long t = now();
        if (demo) {
            advanceDemo(t);
            if (!demo) return;
        } else if (clock.expired(t)) {
            finishRun("Escaneo completo", true);
            return;
        }
        countdown.setText(clock.phase() + " · quedan " + clock.remainingSeconds(t) + " s"
                + (demo ? " (SIMULACIÓN)" : ""));
        summary.setText(scanning
                ? devices.size() + " dispositivos · " + advertisements + " anuncios\n"
                    + candidates.size() + " candidatos · " + compatibleAds + " anuncios compatibles"
                : "Ensayo abreviado. Ningún dispositivo está conectado.");
        // Check the deadline with a monotonic clock even if callbacks are delayed.
        handler.postDelayed(tick, Math.min(250, Math.max(1, clock.remainingMs(t))));
    }

    private void beginDemo() {
        if (busy()) return;
        ++generation;
        demo = true; demoStage = 0;
        demoStageStarted = now();
        report.setText("SIMULACIÓN ABREVIADA · SIN BLUETOOTH · SIN DATOS REALES");
        clock.start("Escaneo simulado", demoStageStarted, 5000);
        updateButtons();
        tick();
    }

    private void advanceDemo(long t) {
        if (demoStage == 0 && clock.expired(t)) {
            log("Escaneo simulado: " + clock.elapsedMs(t) + " ms");
            clock.stop(); demoStage = 1; demoStageStarted = t;
            clock.start("Esperando anuncio simulado", t, 5000);
        } else if (demoStage == 1 && clock.expired(t)) {
            log("Espera simulada: " + clock.elapsedMs(t) + " ms");
            clock.stop(); demoStage = 2; demoStageStarted = t;
            clock.start("Conectando (simulado)", t, 8000);
        } else if (demoStage >= 2 && clock.expired(t)) {
            log("Presupuesto GATT simulado total: " + clock.elapsedMs(t) + " ms");
            finishRun("Simulación completada; ninguna conexión", true);
        } else if (demoStage == 2 && clock.elapsedMs(t) >= 2000) {
            log("Conexión simulada: " + clock.phaseElapsedMs(t) + " ms");
            if (clock.advance("Descubriendo servicios (simulado)", t)) demoStage = 3;
        } else if (demoStage == 3 && clock.elapsedMs(t) >= 4000) {
            log("Descubrimiento simulado: " + clock.phaseElapsedMs(t) + " ms");
            if (clock.advance("Esperando respuesta (simulada)", t)) demoStage = 4;
        }
    }

    private void finishRun(String reason, boolean complete) {
        if (!busy()) return;
        boolean wasScan = scanning;
        long duration = clock.elapsedMs(now());
        scanning = demo = false;
        ++generation;
        handler.removeCallbacks(tick);
        clock.stop();
        ScanCallback callback = activeCallback;
        activeCallback = null;
        if (callback != null && scanner != null) {
            try { scanner.stopScan(callback); }
            catch (RuntimeException ex) { log("No se pudo confirmar parada BLE: " + ex.getClass().getSimpleName()); }
        }
        scanner = null;
        log(reason + " · duración fase final: " + duration + " ms.");
        if (wasScan) {
            log("Dispositivos observados: " + devices.size());
            log("Anuncios totales: " + advertisements);
            log("Candidatos compatibles: " + candidates.size());
            log("Anuncios compatibles: " + compatibleAds);
            int i = 0;
            for (CandidateStats c : candidates.values()) log("Candidato " + (++i) + ": " + c.describe());
            if (!complete) log("Resultado parcial; no inferir ausencia de sensor.");
            else if (advertisements == 0) log("No se recibieron anuncios. Revisar entorno, permisos o Bluetooth.");
            else if (candidates.isEmpty()) log("BLE recibió anuncios, pero ninguno contenía el UUID de referencia. No prueba que el sensor esté apagado.");
            else log("Coincidencia de UUID, no identificación inequívoca.");
            log("Sin conexión GATT, sin MAC ni números de serie, sin lectura de glucosa.");
            summary.setText(devices.size() + " dispositivos · " + advertisements + " anuncios\n"
                    + candidates.size() + " candidatos · " + compatibleAds + " anuncios compatibles");
            devices.clear(); candidates.clear();
        } else {
            log("Resultado sintético. No se obtuvo ningún dato de sensor.");
            summary.setText("Simulación finalizada. No se utilizó Bluetooth.");
        }
        countdown.setText(reason);
        updateButtons();
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] grants) {
        super.onRequestPermissionsResult(code, permissions, grants);
        if (code != REQUEST_SCAN) return;
        if (grants.length > 0 && grants[0] == PackageManager.PERMISSION_GRANTED) beginScan();
        else {
            countdown.setText("Permiso denegado");
            summary.setText("Sin permiso no se inicia el escaneo.");
        }
    }

    @Override protected void onPause() {
        finishRun("Cancelado al salir de la aplicación", false);
        super.onPause();
    }
    @Override protected void onDestroy() {
        finishRun("Cancelado al cerrar", false);
        handler.removeCallbacks(tick);
        super.onDestroy();
    }
}
