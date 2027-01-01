package com.lucyago.jugglucobridgelab;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Build;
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

/** Foreground receiver only. No BLE/NFC/network/storage permissions or raw medical output. */
public final class BridgeActivity extends Activity {
    private final BridgeGate gate=new BridgeGate();
    private final Handler handler=new Handler(Looper.getMainLooper());
    private boolean registered;
    private TextView status, timer, counts;
    private Button start;
    private String detail="Prueba parada.";
    private final Runnable tick=this::tick;
    private final BroadcastReceiver receiver=new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (!registered || !gate.running() || intent==null) return;
            try {
                Bundle b=intent.getExtras();
                String sender=Build.VERSION.SDK_INT>=34 ? getSentFromPackage() : null;
                BridgeGate.Result r=gate.ingest(intent.getAction(), sender,
                    b==null ? null : b.get(BridgeGate.MGDL),
                    b==null ? null : b.get(BridgeGate.TIME),
                    System.currentTimeMillis(), SystemClock.elapsedRealtime());
                detail=r==BridgeGate.Result.ACCEPTED ? "Formato recibido; origen no validado clínicamente." : "Evento: "+r.name();
            } catch (RuntimeException e) { detail="Mensaje no interpretable."; }
            render();
        }
    };
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setGravity(Gravity.CENTER_HORIZONTAL);
        int p=Math.round(24*getResources().getDisplayMetrics().density); root.setPadding(p,p,p,p);
        scroll.addView(root);
        TextView title=text(root,"BRIDGE LAB v12\nNO USO CLÍNICO",16);
        title.setTextColor(Color.rgb(255,195,91));
        status=text(root,"",15); timer=text(root,"",24); counts=text(root,"",14);
        start=new Button(this); start.setAllCaps(false); start.setText("Escuchar 180 s"); root.addView(start);
        start.setOnClickListener(v->{ if(registered) finishTest("Cancelada."); else begin(); });
        text(root,"Solo interfaz local de Juggluco. No accede al sensor. No muestra ni guarda glucosa.",12);
        setContentView(scroll); render();
    }
    private TextView text(LinearLayout layout,String value,int size) {
        TextView t=new TextView(this); t.setText(value); t.setTextSize(size); t.setGravity(Gravity.CENTER);
        layout.addView(t,new LinearLayout.LayoutParams(-1,-2)); return t;
    }
    private boolean jugglucoInstalled() {
        try { getPackageManager().getPackageInfo("tk.glucodata",0); return true; }
        catch(PackageManager.NameNotFoundException e) { return false; }
    }
    private void begin() {
        if (!jugglucoInstalled()) {detail="Juggluco no detectado en este dispositivo."; render(); return;}
        gate.start(SystemClock.elapsedRealtime());
        try {
            IntentFilter filter=new IntentFilter(BridgeGate.ACTION);
            if(Build.VERSION.SDK_INT>=33) registerReceiver(receiver,filter,Context.RECEIVER_EXPORTED);
            else registerReceiver(receiver,filter);
            registered=true; detail="Esperando evento de interfaz pública."; tick();
        } catch(RuntimeException e) { finishTest("No se pudo registrar la escucha."); }
    }
    private void tick() {
        handler.removeCallbacks(tick);
        if (!registered) return;
        if(gate.remainingSeconds(SystemClock.elapsedRealtime())==0) {finishTest("Tiempo terminado.");return;}
        render(); handler.postDelayed(tick,250);
    }
    private void finishTest(String reason) {
        handler.removeCallbacks(tick);
        if(registered) {registered=false; unregisterReceiver(receiver);}
        gate.stop(); detail=reason; render();
    }
    private void render() {
        long left=registered ? gate.remainingSeconds(SystemClock.elapsedRealtime()):0;
        status.setText((jugglucoInstalled()?"Juggluco instalado":"Juggluco no detectado")+"\n"+detail);
        timer.setText(registered?left+" s":"—");
        counts.setText("Formato recibido: "+gate.accepted+"\nRepetidos: "+gate.duplicates+
                " · Rechazados: "+gate.rejected+"\nOrigen no identificado: "+gate.unknownSender);
        start.setText(registered?"Cancelar":"Escuchar 180 s");
    }
    @Override protected void onPause() {if(registered) finishTest("Prueba cerrada."); super.onPause();}
    @Override protected void onDestroy() {if(registered) finishTest("Prueba cerrada."); handler.removeCallbacks(tick); super.onDestroy();}
}
