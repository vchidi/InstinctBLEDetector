package com.lucyago.instinctpassive;

/** A monotonic, deterministic clock. All timestamps are supplied by the caller. */
public final class PhaseClock {
    private String phase = "";
    private long started, phaseStarted, deadline;
    private boolean active;

    public void start(String label, long now, long budgetMs) {
        if (active || label == null || label.isEmpty() || now < 0 || budgetMs <= 0)
            throw new IllegalArgumentException("Invalid phase start");
        deadline = Math.addExact(now, budgetMs);
        started = phaseStarted = now;
        phase = label;
        active = true;
    }

    /** Changes the subphase, retaining the original deadline. */
    public boolean advance(String label, long now) {
        if (!active || now < phaseStarted || now >= deadline || label == null || label.isEmpty())
            return false;
        phase = label;
        phaseStarted = now;
        return true;
    }

    public long remainingMs(long now) {
        return active ? Math.max(0, deadline - Math.max(now, started)) : 0;
    }

    public long remainingSeconds(long now) {
        long ms = remainingMs(now);
        return ms / 1000 + (ms % 1000 == 0 ? 0 : 1);
    }

    public boolean expired(long now) { return active && remainingMs(now) == 0; }
    public long elapsedMs(long now) { return active ? Math.max(0, now - started) : 0; }
    public long phaseElapsedMs(long now) { return active ? Math.max(0, now - phaseStarted) : 0; }
    public String phase() { return phase; }
    public boolean active() { return active; }
    public void stop() { active = false; phase = ""; }
}
