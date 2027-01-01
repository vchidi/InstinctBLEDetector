package com.lucyago.jugglucobridgelab;

/** Transport-only diagnostic. Values are not retained, displayed or interpreted as medical data. */
public final class BridgeGate {
    public static final String ACTION = "glucodata.Minute";
    public static final String MGDL = ACTION + ".mgdl";
    public static final String TIME = ACTION + ".Time";
    public static final long TEST_MS = 180_000;
    private static final long MAX_SAMPLE_AGE_MS = 180_000; // Lab filter, not a medical cutoff
    public enum Result { ACCEPTED, WRONG_ACTION, WRONG_SENDER, MALFORMED, OUTSIDE_LAB_WINDOW, DUPLICATE, TOO_OLD, STOPPED }
    private long startedAt, lastTime, lastClock, endAt;
    private boolean running;
    public int accepted, rejected, duplicates, unknownSender;

    public void start(long elapsed) {
        if (elapsed < 0 || elapsed > Long.MAX_VALUE-TEST_MS) throw new IllegalArgumentException();
        startedAt = lastClock = elapsed; endAt = elapsed + TEST_MS;
        running = true; accepted = rejected = duplicates = unknownSender = 0; lastTime=0;
    }
    public void stop() { running=false; }
    public long remainingSeconds(long elapsed) {
        if (!running || elapsed<startedAt || elapsed<lastClock || elapsed>=endAt) { stop(); return 0; }
        lastClock=elapsed;
        return (endAt-elapsed+999)/1000;
    }
    public boolean running() { return running; }
    public Result ingest(String action, String sender, Object mgdl, Object timestamp, long wallNow, long elapsed) {
        if (remainingSeconds(elapsed)==0) return Result.STOPPED;
        if (!ACTION.equals(action)) return reject(Result.WRONG_ACTION);
        if (sender!=null && !"tk.glucodata".equals(sender)) return reject(Result.WRONG_SENDER);
        if (!(mgdl instanceof Integer) || !(timestamp instanceof Long) || wallNow<=0)
            return reject(Result.MALFORMED);
        int value=(Integer)mgdl;
        long time=(Long)timestamp;
        // Generic syntax bounds only; not a validity or clinical range claim.
        if (value<=0 || value>1000 || time<=0 || time>wallNow) return reject(Result.MALFORMED);
        if (wallNow-time>MAX_SAMPLE_AGE_MS) return reject(Result.TOO_OLD);
        if (time==lastTime) { duplicates++; return Result.DUPLICATE; }
        if (time<lastTime) return reject(Result.OUTSIDE_LAB_WINDOW);
        lastTime=time;
        accepted++;
        if (sender==null) unknownSender++;
        return Result.ACCEPTED;
    }
    private Result reject(Result r) { rejected++; return r; }
}
