package com.lucyago.instinctradiolab;

/** Monotonic, bounded test window; never interprets a packet as glucose. */
final class RadioWindow {
    static final String LAB_UUID = "ec3e1266-b874-43d9-a086-f2e3b7dd97bc";
    final long start, end;
    long first = -1, last = -1, largestGap = 0, count = 0;
    int rssi;
    RadioWindow(long start, long durationMs) {
        if (start < 0 || durationMs <= 0 || durationMs > 120000)
            throw new IllegalArgumentException("Invalid window");
        this.start = start;
        this.end = Math.addExact(start, durationMs);
    }
    boolean accept(boolean isLab, long stampMs, int signal) {
        if (!isLab || stampMs < start || stampMs >= end || (last >= 0 && stampMs < last))
            return false;
        if (first < 0) first = stampMs;
        if (last >= 0) largestGap = Math.max(largestGap, stampMs - last);
        last = stampMs;
        count++;
        rssi = signal;
        return true;
    }
    long remainingSeconds(long now) {
        long left = end - Math.max(start, now);
        return left <= 0 ? 0 : (left + 999) / 1000;
    }
    long firstDelayMs() { return first < 0 ? -1 : first - start; }
}
