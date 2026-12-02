package me.RafaelAulerDeMeloAraujo.ScoreboardManager;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import me.RafaelAulerDeMeloAraujo.Coins.Coins;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Habilidade;
import me.RafaelAulerDeMeloAraujo.main.Main;
import net.wavemc.core.bukkit.WaveBukkit;

public final class ScoreboardTask extends BukkitRunnable {
    public static void start() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (Main.getFolia().isFolia()) {
                Main.getFolia().getScheduler().runAtEntity(player,task -> update(player));
            } else update(player);
        }
    }
    private static void update(Player player) {
        if (!player.isOnline()) return;
        Scoreboard board = player.getScoreboard();
        if (board.getObjective("pvp")==null) return;
        var account = WaveBukkit.getPlayerManager().getPlayer(player.getName());
        if (account==null || account.getPvp()==null) return;
        var stats=account.getPvp();
        int xp=Math.max(0,stats.getXp());
        suffix(board,"kit",Habilidade.getAbility(player));
        suffix(board,"kills",Integer.toString(stats.getKills()));
        suffix(board,"deaths",Integer.toString(stats.getDeaths()));
        suffix(board,"killstreak",Integer.toString(stats.getKillstreak()));
        suffix(board,"coins",Integer.toString(Coins.getCoins(player)));
        suffix(board,"xp",Integer.toString(xp));
        suffix(board,"level",Integer.toString(LevelMath.level(xp,Level.requirement())));
    }
    private static void suffix(Scoreboard board,String key,String value) {
        var team=board.getTeam(key);
        if (team!=null && !team.getSuffix().equals(value)) team.setSuffix(value);
    }
    @Override public void run() { start(); }
}
