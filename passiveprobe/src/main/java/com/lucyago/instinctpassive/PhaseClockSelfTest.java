package com.lucyago.instinctpassive;

public final class PhaseClockSelfTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        PhaseClock c = new PhaseClock();
        check(!c.active() && c.remainingSeconds(0) == 0, "inactive");
        c.start("scan", 100, 90000);
        check(c.remainingSeconds(100) == 90, "initial scan");
        check(c.remainingSeconds(1099) == 90, "ceil, before first second");
        check(c.remainingSeconds(1100) == 89, "one second elapsed");
        check(c.remainingSeconds(90099) == 1, "last millisecond");
        check(c.expired(90100), "exact deadline");
        check(c.remainingSeconds(91000) == 0, "never negative");
        check(!c.advance("late", 90100), "late callback rejected");
        c.stop();
        c.start("wait", 100000, 90000);
        check(c.remainingSeconds(100000) == 90, "new wait budget");
        c.stop();
        c.start("connect", 120000, 20000);
        check(c.advance("services", 122000), "change phase");
        check(c.remainingSeconds(122000) == 18, "same shared budget");
        check(c.phaseElapsedMs(123000) == 1000, "phase duration");
        check(c.elapsedMs(123000) == 3000, "total duration");
        check(c.advance("response", 125000), "response phase");
        check(c.remainingSeconds(125000) == 15, "no deadline reset");
        check(!c.advance("out of order", 124000), "stale phase");
        c.stop();
        check(c.remainingSeconds(126000) == 0 && !c.active(), "cancelled");
        check(!c.advance("late callback", 128000), "cancelled callback rejected");
        c.start("restart", 130000, 90000);
        check(c.remainingSeconds(130000) == 90, "restart clean");
        boolean duplicate = false;
        try { c.start("duplicate", 130000, 90000); } catch (IllegalArgumentException ex) { duplicate = true; }
        check(duplicate, "duplicate start rejected");
        c.stop();
        System.out.println("PhaseClockSelfTest OK (20 checks)");
    }
}
