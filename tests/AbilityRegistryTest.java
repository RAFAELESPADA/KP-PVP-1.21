import java.util.UUID;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.AbilityRegistry;

public final class AbilityRegistryTest {
    private static int assertions;
    public static void main(String[] args) {
        AbilityRegistry registry = new AbilityRegistry();
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        check(registry.get(a, "None").equals("None"), "default read");
        check(!registry.has(a, "None"), "default is not selected");
        check(registry.get(a, "Nenhum").equals("Nenhum"), "read does not persist defaults");
        registry.select(a, new String("Ninja"));
        check(registry.has(a, "None"), "selected kit");
        check(registry.get(a, "None").equals("Ninja"), "value-based read");
        check(!registry.has(b, "None"), "UUID isolation");
        registry.select(a, "Phantom");
        check(registry.get(a, "None").equals("Phantom"), "kit replacement");
        registry.select(b, new String("NONE"));
        check(!registry.has(b, "None"), "default equality ignores case");
        registry.remove(a);
        check(!registry.has(a, "None"), "remove session");
        check(registry.get(a, "None").equals("None"), "default restored");
        registry.select(a, "Thor");
        registry.select(b, "Monk");
        registry.clear();
        check(!registry.has(a, "None") && !registry.has(b, "None"), "global clear");
        try {
            registry.select(a, " ");
            throw new AssertionError("blank kit accepted");
        } catch (IllegalArgumentException expected) { assertions++; }
        System.out.println(assertions + " ability registry assertions passed.");
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
        assertions++;
    }
}
