import java.nio.file.*;
import java.io.IOException;
import java.util.UUID;
import me.RafaelAulerDeMeloAraujo.session.ReturnLocationStore;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.ActivationRegistry;

public final class SessionPersistenceTest {
    private static int checks;
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("kppvp-return-test");
        try {
            var store = new ReturnLocationStore(dir);
            UUID a = UUID.randomUUID(), b = UUID.randomUUID(), world = UUID.randomUUID();
            var first = new ReturnLocationStore.Destination(world, 1.25, 64, -123.5, 90, -30);
            var second = new ReturnLocationStore.Destination(world, 20, 100, 30, 0, 0);
            check(store.load(a).isEmpty(), "missing file");
            store.save(a, first);
            check(new ReturnLocationStore(dir).load(a).orElseThrow().equals(first), "restart recovery");
            check(store.load(b).isEmpty(), "UUID isolation");
            store.save(a, second);
            check(store.load(a).orElseThrow().equals(second), "replace destination");
            store.delete(a);
            store.delete(a);
            check(store.load(a).isEmpty(), "idempotent delete");
            Files.writeString(dir.resolve(b + ".properties"), "world=invalid");
            try { store.load(b); throw new AssertionError("corruption accepted"); }
            catch (IOException expected) { checks++; }
            try { new ReturnLocationStore.Destination(world, Double.NaN, 64, 0, 0, 0);
                throw new AssertionError("non-finite coordinate accepted"); }
            catch (IllegalArgumentException expected) { checks++; }

            var registry = new ActivationRegistry<UUID, Object>();
            Object old = new Object(), fresh = new Object();
            check(registry.begin(a, old), "first activation");
            check(!registry.begin(a, fresh), "duplicate activation blocked");
            check(registry.cancel(a) == old, "cancel returns original");
            check(registry.begin(a, fresh), "new activation after cancel");
            check(!registry.finish(a, old), "stale callback ignored");
            check(registry.get(a) == fresh, "fresh activation preserved");
            check(registry.finish(a, fresh), "matching completion");
            check(registry.get(a) == null, "completion cleanup");
            System.out.println(checks + " session and activation checks passed.");
        } finally {
            try (var paths = Files.walk(dir)) {
                for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
    }
    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
        checks++;
    }
}
