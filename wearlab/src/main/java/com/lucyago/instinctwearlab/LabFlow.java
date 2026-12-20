package com.lucyago.instinctwearlab;

import java.util.ArrayDeque;

/**
 * Synthetic transport laboratory: no medical values, device identifiers or real I/O.
 * One in-memory run, one monotonic clock. Sequence numbers are only test messages.
 */
public final class LabFlow {
    public enum Freshness { EMPTY, RECENT, STALE }
    public enum SendResult { EMPTY, OFFLINE, ACKNOWLEDGED, ACK_LOST }
    public static final long DEMO_STALE_MS = 12000;
    private static final class Sample {
        final long seq, captured;
        Sample(long seq, long captured) { this.seq = seq; this.captured = captured; }
    }

    /** In-memory remote peer; retries of the same or earlier test sequence are idempotent. */
    public static final class Mailbox {
        private long highest, unique, retries;
        private void receive(long seq) {
            if (seq <= highest) { retries++; return; }
            highest = seq;
            unique++;
        }
        public long unique() { return unique; }
        public long retries() { return retries; }
        public long highest() { return highest; }
    }

    private final ArrayDeque<Sample> outbox = new ArrayDeque<>();
    private final int capacity;
    private Sample latest;
    private long accepted, duplicates, rejected, dropped;
    private long lastReceive = -1;

    public LabFlow(int capacity) {
        if (capacity < 1 || capacity > 1000) throw new IllegalArgumentException("Invalid lab capacity");
        this.capacity = capacity;
    }

    public boolean accept(long seq, long captured, long now) {
        if (seq < 1 || captured < 0 || now < captured || now < lastReceive) {
            rejected++;
            return false;
        }
        if (latest != null && seq <= latest.seq) {
            duplicates++;
            return false;
        }
        if (latest != null && captured < latest.captured) {
            rejected++;
            return false;
        }
        latest = new Sample(seq, captured);
        accepted++;
        lastReceive = now;
        if (outbox.size() == capacity) {
            outbox.removeFirst();
            dropped++; // Explicit laboratory overflow, never silent.
        }
        outbox.addLast(latest);
        return true;
    }

    public Freshness freshness(long now) {
        if (latest == null) return Freshness.EMPTY;
        if (now < latest.captured || now - latest.captured >= DEMO_STALE_MS) return Freshness.STALE;
        return Freshness.RECENT;
    }

    /** Never display an old test sample as current. Zero means no current sample. */
    public long currentSequence(long now) {
        return freshness(now) == Freshness.RECENT ? latest.seq : 0;
    }

    public long ageMs(long now) {
        return latest == null || now < latest.captured ? -1 : now - latest.captured;
    }

    public SendResult sendOne(Mailbox peer, boolean online, boolean loseAck) {
        if (!online) return SendResult.OFFLINE;
        Sample first = outbox.peekFirst();
        if (first == null) return SendResult.EMPTY;
        peer.receive(first.seq);
        if (loseAck) return SendResult.ACK_LOST;
        outbox.removeFirst();
        return SendResult.ACKNOWLEDGED;
    }

    public long accepted() { return accepted; }
    public long duplicates() { return duplicates; }
    public long rejected() { return rejected; }
    public long dropped() { return dropped; }
    public int pending() { return outbox.size(); }
}
