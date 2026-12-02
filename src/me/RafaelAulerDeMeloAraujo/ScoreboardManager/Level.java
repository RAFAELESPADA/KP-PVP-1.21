package me.RafaelAulerDeMeloAraujo.ScoreboardManager;

import java.util.List;
import java.util.UUID;
import org.bukkit.entity.Player;
import me.RafaelAulerDeMeloAraujo.Coins.XP;
import me.RafaelAulerDeMeloAraujo.main.Main;

public final class Level {
    private Level() {}
    public static int requirement() {
        return Main.customization.getInt("XP-Required-To-LevelUP",600);
    }
    public static Integer getLevel(UUID player) {
        return LevelMath.level(XP.getXP(player),requirement());
    }
    public static int getXPToLevelUp(UUID player) {
        return LevelMath.remaining(XP.getXP(player),requirement());
    }
    public static List<Integer> getXPAllLevels() {
        return Main.customization.getIntegerList("Levels.Levels.");
    }
    public static String getPlayerLevelPrefix(Player player) {
        String level = String.valueOf(getLevel(player.getUniqueId()));
        return Main.customization.getString("Levels.Levels."+level+".Prefix","&7[%level%]")
            .replace("%level%",level).replace('&','§');
    }
}
