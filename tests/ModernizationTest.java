import java.util.HashSet;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.CooldownRegistry;
import me.RafaelAulerDeMeloAraujo.main.ShopCatalog;

public final class ModernizationTest {
    private static int assertions;

    public static void main(String[] args) {
        var now = new AtomicLong();
        var registry = new CooldownRegistry<UUID>(now::get);
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        check(!registry.active(first), "initial state");
        check(registry.remainingSeconds(first) == 0, "missing cooldown");
        registry.start(first, 2);
        check(registry.active(first), "started");
        check(registry.remainingSeconds(first) == 2, "full duration");
        check(!registry.active(second), "isolated players");
        now.set(1_500_000_000L);
        check(registry.remainingSeconds(first) == 1, "round up remaining");
        registry.start(first, 4);
        now.set(2_000_000_000L);
        registry.pruneExpired();
        check(registry.active(first), "renewal survives old deadline");
        now.set(5_500_000_000L);
        check(!registry.active(first), "exact expiry");
        registry.start(first, 10);
        registry.clear(first);
        check(!registry.active(first), "manual clear");
        registry.start(second, 10);
        registry.start(second, 0);
        check(!registry.active(second), "zero duration clears");
        registry.start(first, 10);
        registry.start(second, 10);
        registry.clearAll();
        check(!registry.active(first) && !registry.active(second), "shutdown clear");
        check(ShopCatalog.KITS.size() == 42, "all previous visible kits");
        var slots = new HashSet<Integer>();
        var permissions = new HashSet<String>();
        for (var kit : ShopCatalog.KITS) {
            check(slots.add(kit.slot()), "unique slot");
            check(permissions.add(kit.permission()), "unique permission");
            check(kit.price() > 0, "positive price");
            check(ShopCatalog.at(kit.slot()).equals(kit), "slot roundtrip");
        }
        check(ShopCatalog.at(22).permission().equals("kitpvp.kit.wasp"), "Wasp slot");
        check(ShopCatalog.at(35).permission().equals("kitpvp.kit.monk"), "Monk slot");
        check(ShopCatalog.at(38).price() == 8000, "Milkman displayed price");
        check(ShopCatalog.at(4).price() == 6500, "Switcher displayed price");
        check(ShopCatalog.at(35).price() == 6000, "Monk displayed price");
        check(ShopCatalog.at(42) == null && ShopCatalog.at(53) == null, "non-purchase slots");
        System.out.println(assertions + " modernization assertions passed.");
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
        assertions++;
    }
}
