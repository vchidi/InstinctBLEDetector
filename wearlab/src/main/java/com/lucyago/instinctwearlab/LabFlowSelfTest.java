package com.lucyago.instinctwearlab;

public final class LabFlowSelfTest {
    private static int checked;
    private static void check(boolean ok, String label) {
        checked++;
        if (!ok) throw new AssertionError(label);
    }
    public static void main(String[] args) {
        LabFlow flow = new LabFlow(3);
        LabFlow.Mailbox remote = new LabFlow.Mailbox();
        check(flow.freshness(0) == LabFlow.Freshness.EMPTY, "initial");
        check(flow.currentSequence(0) == 0, "no current sample");
        check(flow.accept(1, 0, 0), "accept first");
        check(flow.currentSequence(11999) == 1, "recent");
        check(flow.freshness(12000) == LabFlow.Freshness.STALE, "expiry boundary");
        check(flow.currentSequence(12000) == 0, "hide old display");
        check(flow.ageMs(12000) == 12000, "age");
        check(!flow.accept(1, 0, 12000), "duplicate");
        check(flow.duplicates() == 1, "duplicate counter");
        check(!flow.accept(2, 13000, 12000), "future rejected");
        check(flow.rejected() == 1, "reject counter");
        check(flow.accept(2, 12000, 12000), "recovery");
        check(!flow.accept(3, 11999, 12000), "timestamp regression");
        check(flow.currentSequence(12000) == 2, "recent after recovery");
        check(flow.sendOne(remote, false, false) == LabFlow.SendResult.OFFLINE, "offline");
        check(flow.pending() == 2 && remote.unique() == 0, "queue retained");
        check(flow.sendOne(remote, true, true) == LabFlow.SendResult.ACK_LOST, "ack lost");
        check(flow.pending() == 2 && remote.unique() == 1, "not removed yet");
        check(flow.sendOne(remote, true, false) == LabFlow.SendResult.ACKNOWLEDGED, "retry ack");
        check(flow.pending() == 1 && remote.unique() == 1 && remote.retries() == 1, "idempotent retry");
        check(flow.sendOne(remote, true, false) == LabFlow.SendResult.ACKNOWLEDGED, "next sample");
        check(flow.sendOne(remote, true, false) == LabFlow.SendResult.EMPTY, "queue empty");
        check(remote.highest() == 2 && remote.unique() == 2, "correct receiver");
        check(flow.accept(3, 13000, 13000), "new sample");
        check(flow.accept(4, 14000, 14000), "new sample");
        check(flow.accept(5, 15000, 15000), "queue full");
        check(flow.accept(6, 16000, 16000), "overflow");
        check(flow.pending() == 3 && flow.dropped() == 1, "bounded explicit loss");
        check(flow.sendOne(remote, true, false) == LabFlow.SendResult.ACKNOWLEDGED, "overflow recovery");
        check(remote.highest() == 4, "oldest dropped");
        check(!flow.accept(7, 15000, 15000), "clock regression");
        check(flow.currentSequence(15999) == 0, "clock backwards hides");
        LabFlow reset = new LabFlow(3);
        check(reset.pending() == 0 && reset.freshness(20000) == LabFlow.Freshness.EMPTY, "new run clean");
        System.out.println("LabFlowSelfTest OK (" + checked + " checks)");
    }
}
