package com.lucyago.instinctradiolab;

public class RadioWindowSelfTest {
    private static int checks;
    private static void check(boolean yes) {
        checks++;
        if (!yes) throw new AssertionError("Check " + checks);
    }
    public static void main(String[] args) {
        RadioWindow w = new RadioWindow(10000, 90000);
        check(w.remainingSeconds(10000) == 90);
        check(w.remainingSeconds(9000) == 90);
        check(w.remainingSeconds(10001) == 90);
        check(w.remainingSeconds(11000) == 89);
        check(w.remainingSeconds(99999) == 1);
        check(w.remainingSeconds(100000) == 0);
        check(w.remainingSeconds(110000) == 0);
        check(!w.accept(false, 10200, -60));
        check(!w.accept(true, 9999, -60));
        check(w.count == 0 && w.firstDelayMs() == -1);
        check(w.accept(true, 10200, -71));
        check(w.firstDelayMs() == 200 && w.rssi == -71);
        check(!w.accept(true, 10199, -55));
        check(w.accept(true, 10500, -74));
        check(w.largestGap == 300 && w.count == 2);
        check(w.accept(true, 11500, -80));
        check(w.largestGap == 1000 && w.rssi == -80);
        check(!w.accept(true, 100000, -40));
        check(!w.accept(true, 120000, -40));
        check(w.count == 3 && w.last == 11500);
        RadioWindow phone = new RadioWindow(20, 120000);
        check(phone.remainingSeconds(20) == 120);
        check(phone.remainingSeconds(120020) == 0);
        check(phone.count == 0 && phone.last == -1);
        try { new RadioWindow(0, 0); throw new AssertionError(); }
        catch (IllegalArgumentException expected) { checks++; }
        try { new RadioWindow(0, 120001); throw new AssertionError(); }
        catch (IllegalArgumentException expected) { checks++; }
        System.out.println("RadioWindow: " + checks + " checks passed");
    }
}
