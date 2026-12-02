package me.RafaelAulerDeMeloAraujo.SpecialAbility;

import java.util.Locale;
import org.bukkit.entity.Player;
import me.RafaelAulerDeMeloAraujo.main.Main;

public final class Habilidade {
    private static final AbilityRegistry REGISTRY = new AbilityRegistry();

    private Habilidade() {}

    private static String defaultName() {
        return Main.getInstance().getConfig().getString("NoKit-DefaultName", "None");
    }

    public static String NomeDoKit(String original) {
        if (original == null || original.isEmpty()) return original;
        return original.substring(0, 1).toUpperCase(Locale.ROOT) + original.substring(1);
    }

    public static String getAbility(Player player) {
        return REGISTRY.get(player.getUniqueId(), defaultName());
    }

    public static void setAbility(Player player, String ability) {
        String previous = getAbility(player);
        if (!previous.equalsIgnoreCase(ability)) {
            clearTransientState(player);
        }
        REGISTRY.select(player.getUniqueId(), ability);
    }

    public static boolean ContainsAbility(Player player) {
        return REGISTRY.has(player.getUniqueId(), defaultName());
    }

    public static boolean is(Player player, String ability) {
        return ability.equalsIgnoreCase(getAbility(player));
    }

    public static void removeAbility(Player player) {
        clearTransientState(player);
        REGISTRY.remove(player.getUniqueId());
    }

    public static void clearTransientState(Player player) {
        Cooldown.remove(player);
        cooldown1.WaveCooldown2.map.remove(player.getUniqueId());
        Ninja.clearTarget(player);
        TimeLord.clearFreeze(player);
        Phantom.clearFlight(player);
        DashAbility.cancel(player);
    }

    public static void clearAll() { REGISTRY.clear(); }
}
