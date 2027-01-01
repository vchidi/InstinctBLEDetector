package com.lucyago.instinctwatchscan;

public class ScanWindowSelfTest {
    private static int checks;
    private static void check(boolean yes) {
        checks++;
        if (!yes) throw new AssertionError("Check "+ checks);
    }
    public static void main(String[] args) {
        ScanWindow w = new ScanWindow(10000L);
        check(w.remainingSeconds(10000) == 90);
        check(w.remainingSeconds(9000) == 90);
        check(w.remainingSeconds(10001) == 90);
        check(w.remainingSeconds(11000) == 89);
        check(w.remainingSeconds(99999) == 1);
        check(w.remainingSeconds(100000) == 0);
        check(w.remainingSeconds(110000) == 0);
        check(!w.expired(99999));
        check(w.expired(100000));
        check(w.firstDelayMs() == -1 && w.maxGap == -1);
        check(!w.accept(10001, 9999, true, true, -60));
        check(!w.accept(10001, 10002, true, true, -60));
        check(!w.accept(100000, 99999, true, true, -60));
        check(w.total == 0);
        check(w.accept(10500, 10400, false, true, -60));
        check(w.total == 1 && w.matching == 0 && w.connectable == 0);
        check(w.accept(11000, 10900, true, false, -72));
        check(w.matching == 1 && w.connectable == 0 && w.firstDelayMs() == 900);
        check(w.accept(11500, 11400, true, true, -60));
        check(w.matching == 2 && w.connectable == 1 && w.maxGap == 500);
        check(w.strongest == -60 && w.weakest == -72);
        check(w.accept(12000, 10800, true, false, -80)); // delayed callback
        check(w.firstDelayMs() == 800 && w.latest == 11400 && w.maxGap == 500);
        check(w.accept(13000, 12900, true, true, -64));
        check(w.total == 5 && w.matching == 4 && w.connectable == 2 && w.maxGap == 1500);
        check(w.strongest == -60 && w.weakest == -80);
        check(!w.accept(101000, 101000, true, false, -40));
        check(w.total == 5);
        try { new ScanWindow(-1); throw new AssertionError(); }
        catch (IllegalArgumentException expected) { checks++; }
        System.out.println("ScanWindow: "+checks+" checks passed");
    }
}
