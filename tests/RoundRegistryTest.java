import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import me.RafaelAulerDeMeloAraujo.X1.RoundRegistry;

public final class RoundRegistryTest {
    private static int checks;
    public static void main(String[] args) throws Exception {
        var rounds = new RoundRegistry();
        UUID a = UUID.randomUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();
        check(rounds.reserve(a,a) == null,"self match");
        check(rounds.current(a) == null,"initial state");
        var first = rounds.reserve(a,b);
        check(first != null,"reservation");
        check(rounds.reserve(b,c) == null,"occupied arena");
        check(rounds.current(b).equals(first),"opponent lookup");
        check(first.opponent(c) == null,"outsider");
        check(!rounds.mayFight(a,b),"countdown damage blocked");
        check(rounds.start(first),"start");
        check(!rounds.start(first),"duplicate start");
        check(rounds.mayFight(a,b) && rounds.mayFight(b,a),"mutual combat");
        check(!rounds.mayFight(a,c),"outside interference");
        var gate = new CountDownLatch(1);
        var wins = new AtomicInteger();
        Runnable end = () -> { try { gate.await(); if (rounds.finish(first)) wins.incrementAndGet(); }
            catch (InterruptedException ex) { Thread.currentThread().interrupt(); } };
        Thread t1 = new Thread(end), t2 = new Thread(end);
        t1.start(); t2.start(); gate.countDown(); t1.join(); t2.join();
        check(wins.get() == 1,"exactly one result");
        check(rounds.current(a) == null,"cleanup");
        var second = rounds.reserve(a,b);
        check(second != null && !second.equals(first),"new identity");
        check(!rounds.finish(first),"old completion rejected");
        check(!rounds.start(first),"old countdown rejected");
        check(rounds.current(second),"new match preserved");
        check(rounds.finish(second),"cancel countdown");
        check(!rounds.mayFight(a,b),"finished combat blocked");
        System.out.println(checks + " duel round checks passed.");
    }
    private static void check(boolean condition,String label) {
        if (!condition) throw new AssertionError(label);
        checks++;
    }
}
