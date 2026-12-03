package me.RafaelAulerDeMeloAraujo.main;

import java.util.List;
import java.util.Locale;

/** Pure policy shared by gameplay listeners and regression tests. */
public final class GameplayRules {
    private GameplayRules() {}

    public static boolean blockCommand(boolean inGame, boolean bypass, boolean blacklistEnabled,
            boolean whitelistEnabled, String message, List<String> blocked, List<String> allowed) {
        if (!inGame || bypass || (!blacklistEnabled && !whitelistEnabled)) return false;
        String label = commandLabel(message);
        if (label.isEmpty()) return whitelistEnabled;
        // Blacklisting an unqualified label also blocks namespaced aliases.
        String simple = label.substring(label.lastIndexOf(':') + 1);
        if (blacklistEnabled && blocked.stream().map(GameplayRules::commandLabel)
                .anyMatch(entry -> !entry.isEmpty() && (entry.equals(label) || entry.equals(simple)))) return true;
        // Whitelist requires the exact label, including namespace if present.
        return whitelistEnabled && allowed.stream().map(GameplayRules::commandLabel)
                .noneMatch(label::equals);
    }

    private static String commandLabel(String input) {
        if (input == null) return "";
        String trimmed = input.strip();
        if (trimmed.startsWith("/")) trimmed = trimmed.substring(1);
        if (trimmed.isEmpty() || Character.isWhitespace(trimmed.charAt(0))) return "";
        int end = 0;
        while (end < trimmed.length() && !Character.isWhitespace(trimmed.charAt(end))) end++;
        return trimmed.substring(0, end).toLowerCase(Locale.ROOT);
    }

    public static boolean preventHunger(boolean inGame, boolean configured) {
        return inGame && configured;
    }

    public static double soupHealth(double health, double maxHealth, int healing) {
        if (!Double.isFinite(health) || !Double.isFinite(maxHealth)
                || health <= 0 || maxHealth <= health || healing <= 0) return health;
        return Math.min(maxHealth, health + healing);
    }
}
