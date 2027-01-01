package com.lucyago.jugglucobridgelab;

public final class BridgeGateTest {
    private static int checks;
    private static void is(Object actual,Object expected) {
        checks++; if(!actual.equals(expected)) throw new AssertionError(actual+" != "+expected);
    }
    public static void main(String[] args) {
        BridgeGate gate=new BridgeGate();
        long now=2_000_000L;
        gate.start(1000);
        is(gate.remainingSeconds(1000),180L);
        is(gate.remainingSeconds(1001),180L);
        is(gate.remainingSeconds(2000),179L);
        is(gate.ingest(BridgeGate.ACTION,"tk.glucodata",100,now,now,2000),BridgeGate.Result.ACCEPTED);
        is(gate.ingest(BridgeGate.ACTION,"tk.glucodata",100,now,now,2001),BridgeGate.Result.DUPLICATE);
        is(gate.ingest(BridgeGate.ACTION,null,100,now+1,now+1,2002),BridgeGate.Result.ACCEPTED);
        is(gate.unknownSender,1);
        is(gate.ingest(BridgeGate.ACTION,"other.app",100,now+2,now+2,2003),BridgeGate.Result.WRONG_SENDER);
        is(gate.ingest("wrong",null,100,now,now,2004),BridgeGate.Result.WRONG_ACTION);
        is(gate.ingest(BridgeGate.ACTION,null,null,now,now,2005),BridgeGate.Result.MALFORMED);
        is(gate.ingest(BridgeGate.ACTION,null,100,now+3,now,2006),BridgeGate.Result.MALFORMED);
        is(gate.ingest(BridgeGate.ACTION,null,100,now-200_000,now,2007),BridgeGate.Result.TOO_OLD);
        is(gate.ingest(BridgeGate.ACTION,null,100,now-1,now,2008),BridgeGate.Result.OUTSIDE_LAB_WINDOW);
        is(gate.accepted,2); is(gate.duplicates,1); is(gate.rejected,6);
        is(gate.remainingSeconds(180999),1L);
        is(gate.remainingSeconds(181000),0L);
        is(gate.running(),false);
        is(gate.ingest(BridgeGate.ACTION,null,100,now,now,181001),BridgeGate.Result.STOPPED);
        gate.start(200000); is(gate.accepted,0); is(gate.unknownSender,0);
        is(gate.remainingSeconds(199999),0L);
        gate.start(200000); gate.stop(); is(gate.running(),false);
        System.out.println("BridgeGate: "+checks+" checks passed");
    }
}
