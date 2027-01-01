package com.lucyago.instinctwatchscan;

/** Anonymous aggregate of advertisements, not device identification or medical data. */
final class ScanWindow {
    static final long DURATION_MS = 90000L;
    static final String REFERENCE_UUID = "089810cc-ef89-11e9-81b4-2a2ae2dbcce4";
    final long start, end;
    long total, matching, connectable, first = -1;
    long latest = -1, maxGap = -1;
    int strongest = Integer.MIN_VALUE, weakest = Integer.MAX_VALUE;
    ScanWindow(long start) {
        if (start < 0) throw new IllegalArgumentException("Invalid start");
        this.start = start;
        this.end = Math.addExact(start, DURATION_MS);
    }
    boolean accept(long now, long stamp, boolean match, boolean canConnect, int rssi) {
        if (now < start || now >= end || stamp < start || stamp >= end || stamp > now) return false;
        total++;
        if (!match) return true;
        matching++;
        if (canConnect) connectable++;
        strongest = Math.max(strongest, rssi);
        weakest = Math.min(weakest, rssi);
        if (first < 0 || stamp < first) first = stamp;
        if (latest >= 0 && stamp >= latest) maxGap = Math.max(maxGap, stamp - latest);
        latest = Math.max(latest, stamp);
        return true;
    }
    boolean expired(long now) { return now >= end; }
    long remainingSeconds(long now) {
        long left = end - Math.max(start, now);
        return left <= 0 ? 0 : (left + 999) / 1000;
    }
    long firstDelayMs() { return first < 0 ? -1 : first - start; }
}
