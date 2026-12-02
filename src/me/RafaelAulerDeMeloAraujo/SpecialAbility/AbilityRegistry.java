package me.RafaelAulerDeMeloAraujo.SpecialAbility;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Objects;

/** Stores selected kits without retaining Bukkit players or allocating on reads. */
public final class AbilityRegistry {
    private final ConcurrentHashMap<UUID, String> abilities = new ConcurrentHashMap<>();

    public String get(UUID player, String defaultName) {
        return abilities.getOrDefault(player, defaultName);
    }

    public boolean has(UUID player, String defaultName) {
        String ability = abilities.get(player);
        return ability != null && !ability.equalsIgnoreCase(defaultName);
    }

    public void select(UUID player, String ability) {
        Objects.requireNonNull(ability, "ability");
        if (ability.isBlank()) throw new IllegalArgumentException("Blank ability");
        abilities.put(player, ability);
    }

    public void remove(UUID player) { abilities.remove(player); }
    public void clear() { abilities.clear(); }
}
