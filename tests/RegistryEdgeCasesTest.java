import java.nio.file.*;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.CooldownRegistry;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.ActivationRegistry;
import me.RafaelAulerDeMeloAraujo.X1.RoundRegistry;
import me.RafaelAulerDeMeloAraujo.session.ReturnLocationStore;

public final class RegistryEdgeCasesTest {
    private static int checks;
    public static void main(String[] args) throws Exception {
        AtomicLong time=new AtomicLong(Long.MAX_VALUE-500_000_000L);
        var cooldowns=new CooldownRegistry<String>(time::get);
        cooldowns.start("a",2);
        check(cooldowns.remainingSeconds("a")==2,"monotonic clock near wraparound");
        time.addAndGet(1_500_000_000L);
        check(cooldowns.remainingSeconds("a")==1,"wraparound remaining");
        time.addAndGet(500_000_000L);
        cooldowns.pruneExpired();
        check(!cooldowns.active("a"),"wraparound expiry");
        cooldowns.start("a",Integer.MAX_VALUE);
        check(cooldowns.remainingSeconds("a")==Integer.MAX_VALUE,"max duration");
        cooldowns.start("a",-1);
        check(!cooldowns.active("a"),"negative clears");
        var activations=new ActivationRegistry<String,Object>();
        Object first=new Object(), second=new Object();
        check(activations.begin("a",first),"first registration");
        check(activations.begin("b",second),"independent registration");
        check(!activations.finish("a",second),"wrong token");
        activations.clear();
        check(activations.get("a")==null && activations.get("b")==null,"shutdown clear");
        check(activations.cancel("missing")==null,"absent cancel");
        var rounds=new RoundRegistry();
        UUID a=UUID.randomUUID(), b=UUID.randomUUID(), c=UUID.randomUUID();
        check(!rounds.live(null),"null round not live");
        var round=rounds.reserve(a,b);
        check(!rounds.live(round),"reserved not live");
        check(!rounds.mayFight(a,b),"pre-start damage");
        check(round.opponent(b).equals(a),"reverse opponent");
        check(!round.contains(c),"outsider excluded");
        check(rounds.start(round) && rounds.live(round),"live transition");
        check(!rounds.mayFight(c,a),"outsider cannot attack");
        check(rounds.finish(round),"end round");
        check(!rounds.live(round),"expired round");
        Path dir=Files.createTempDirectory("kp-returns-edge");
        try {
            var store=new ReturnLocationStore(dir);
            for(String invalid:new String[]{"world=invalid", "world="+a+"\nx=NaN\ny=2\nz=3\nyaw=0\npitch=0", "world="+a+"\nx=1\ny=2\nz=3\nyaw=Infinity\npitch=0", "world=\\uZZZZ"}) {
                Files.writeString(dir.resolve(b+".properties"),invalid);
                try { store.load(b); throw new AssertionError("accepted corrupt journal"); }
                catch(IOException expected) { checks++; }
            }
            for(double invalid:new double[]{Double.NaN,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY}) {
                try { new ReturnLocationStore.Destination(a,0,invalid,0,0,0); throw new AssertionError("invalid coordinate"); }
                catch(IllegalArgumentException expected) { checks++; }
            }
            try { new ReturnLocationStore.Destination(null,0,0,0,0,0); throw new AssertionError("null world"); }
            catch(IllegalArgumentException expected) { checks++; }
        } finally {
            try(var files=Files.walk(dir)) {
                for(var file:files.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(file);
            }
        }
        System.out.println(checks+" registry edge-case checks passed.");
    }
    private static void check(boolean value,String message) {
        if(!value) throw new AssertionError(message);
        checks++;
    }
}
