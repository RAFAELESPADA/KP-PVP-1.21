package me.RafaelAulerDeMeloAraujo.SpecialAbility;

import java.util.UUID;
import org.bukkit.entity.Player;

public final class Cooldown extends API {
    private static final CooldownRegistry<UUID> REGISTRY = new CooldownRegistry<>(System::nanoTime);

    public static void add(Player player, int seconds) {
        REGISTRY.start(player.getUniqueId(), seconds);
    }

    public static long cooldown(Player player) {
        return REGISTRY.remainingSeconds(player.getUniqueId());
    }

    public static boolean add(Player player) {
        return REGISTRY.active(player.getUniqueId());
    }

    public static void remove(Player player) {
        REGISTRY.clear(player.getUniqueId());
    }

    public static void pruneExpired() { REGISTRY.pruneExpired(); }
    public static void clearAll() { REGISTRY.clearAll(); }
}
