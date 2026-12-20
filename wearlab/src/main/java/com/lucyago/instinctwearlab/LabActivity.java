package com.lucyago.instinctwearlab;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Standalone Wear OS lab, entirely synthetic, no sensor, network, glucose or medical alerts. */
public final class LabActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private static final long PERIOD_MS = 3000;
    private LabFlow flow;
    private LabFlow.Mailbox mailbox;
    private boolean running, signal, network, loseAck;
    private long sequence, nextSample;
    private String result = "";
    private TextView status, counters, timer;
    private Button start, signalButton, networkButton, ackButton;
    private final Runnable tick = this::tick;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        int p = Math.round(24 * getResources().getDisplayMetrics().density);
        layout.setPadding(p, p, p, p);
        scroll.addView(layout);
        TextView heading = text(layout, "LAB v8\nSIN GLUCOSA REAL", 17);
        heading.setTextColor(Color.rgb(255, 195, 91));
        status = text(layout, "", 18);
        timer = text(layout, "", 14);
        counters = text(layout, "", 14);
        start = button(layout, "Iniciar");
        signalButton = button(layout, "Pausar señal");
        networkButton = button(layout, "Pausar envío");
        ackButton = button(layout, "Simular ACK perdido");
        setContentView(scroll);
        start.setOnClickListener(v -> { if (running) stopRun(); else startRun(); });
        signalButton.setOnClickListener(v -> { if (running) { signal = !signal; nextSample = now(); render(); } });
        networkButton.setOnClickListener(v -> { if (running) { network = !network; render(); } });
        ackButton.setOnClickListener(v -> { if (running) { loseAck = true; render(); } });
        clear();
        render();
    }

    private TextView text(LinearLayout layout, String value, int size) {
        TextView t = new TextView(this);
        t.setGravity(Gravity.CENTER);
        t.setText(value);
        t.setTextSize(size);
        layout.addView(t);
        return t;
    }

    private Button button(LinearLayout layout, String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setAllCaps(false);
        layout.addView(b, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return b;
    }

    private long now() { return SystemClock.elapsedRealtime(); }

    private void clear() {
        flow = new LabFlow(12);
        mailbox = new LabFlow.Mailbox();
        sequence = 0;
        signal = network = true;
        loseAck = false;
        result = "Todo es local y simulado.";
    }

    private void startRun() {
        clear();
        running = true;
        nextSample = now();
        tick();
    }

    private void stopRun() {
        running = false;
        handler.removeCallbacks(tick);
        clear(); // A restarted/paused lab never presents a previous value.
        render();
    }

    private void tick() {
        handler.removeCallbacks(tick);
        if (!running) return;
        long t = now();
        if (signal && t >= nextSample) {
            flow.accept(++sequence, t, t);
            nextSample = t + PERIOD_MS;
        }
        LabFlow.SendResult sent = flow.sendOne(mailbox, network, loseAck);
        if (sent == LabFlow.SendResult.ACK_LOST) {
            loseAck = false;
            result = "ACK perdido; se reintentará.";
        } else if (sent == LabFlow.SendResult.ACKNOWLEDGED) {
            result = "Confirmación local simulada.";
        } else if (sent == LabFlow.SendResult.OFFLINE) {
            result = "Envío pausado (simulado).";
        }
        render();
        handler.postDelayed(tick, 500);
    }

    private void render() {
        long t = now();
        LabFlow.Freshness freshness = flow.freshness(t);
        if (!running) status.setText("Sin prueba");
        else if (freshness == LabFlow.Freshness.RECENT)
            status.setText("Muestra de prueba #" + flow.currentSequence(t));
        else if (freshness == LabFlow.Freshness.STALE) status.setText("SIN MUESTRA RECIENTE");
        else status.setText("Esperando muestra de prueba");
        long age = flow.ageMs(t);
        long remain = Math.max(0, nextSample - t);
        timer.setText(!running ? "Inicia una simulación" :
                (age < 0 ? "Sin muestra" : "Antigüedad: " + age / 1000 + " s")
                + "\n" + (signal ? "Siguiente: " + ((remain + 999)/1000) + " s" : "Señal pausada"));
        counters.setText("Pendientes: " + flow.pending() + "\nConfirmadas: " + mailbox.unique()
                + " · Reintentos: " + mailbox.retries() + "\nDescartes por límite: " + flow.dropped()
                + "\n" + result);
        start.setText(running ? "Terminar y borrar" : "Iniciar demo");
        signalButton.setText(signal ? "Pausar señal" : "Reanudar señal");
        networkButton.setText(network ? "Pausar envío" : "Reanudar envío");
        ackButton.setText(loseAck ? "ACK perdido pendiente" : "Simular ACK perdido");
        signalButton.setEnabled(running);
        networkButton.setEnabled(running);
        ackButton.setEnabled(running && !loseAck);
    }

    @Override protected void onPause() {
        if (running) stopRun();
        super.onPause();
    }

    @Override protected void onDestroy() {
        handler.removeCallbacks(tick);
        super.onDestroy();
    }
}
