package me.RafaelAulerDeMeloAraujo.Coins;

import java.util.HashMap;
import java.util.UUID;
import org.bukkit.entity.Player;
import me.RafaelAulerDeMeloAraujo.ScoreboardManager.LevelMath;
import me.RafaelAulerDeMeloAraujo.main.Main;
import net.wavemc.core.bukkit.WaveBukkit;
import net.wavemc.core.bukkit.account.WavePlayer;

public final class XP {
    // Legacy compatibility field; internal XP is owned by KPCore.
    public static HashMap<Player,Integer> bal = new HashMap<>();
    private XP() {}
    public static HashMap<Player,Integer> getCoinsMap() { return bal; }

    private static WavePlayer account(Player player) {
        return player == null ? null : WaveBukkit.getPlayerManager().getPlayer(player.getName());
    }
    public static synchronized void addXP(Player player,int amount) {
        if (amount <= 0) return;
        WavePlayer a=account(player);
        if (a != null && a.getPvp()!=null) {
            a.getPvp().setXp(LevelMath.add(a.getPvp().getXp(),amount));
        }
    }
    public static synchronized void setXP(Player player,int amount) {
        WavePlayer a=account(player);
        if (a != null && a.getPvp()!=null) a.getPvp().setXp(Math.max(0,amount));
    }
    public static int getXP(UUID player) {
        if (player==null) return 0;
        WavePlayer a=WaveBukkit.getPlayerManager().getPlayers().stream()
            .filter(java.util.Objects::nonNull).filter(p -> player.equals(p.getUuid())).findFirst().orElse(null);
        return a==null || a.getPvp()==null ? 0 : Math.max(0,a.getPvp().getXp());
    }
    public static synchronized void removeXP(Player player,int amount) {
        if (amount<=0) return;
        WavePlayer a=account(player);
        if (a==null || a.getPvp()==null) return;
        int xp=Math.max(0,a.getPvp().getXp());
        int minimum=Math.max(0,Main.customization.getInt("MinimiumAmountOfXP"));
        a.getPvp().setXp(amount < xp ? xp-amount : Math.min(xp,minimum));
    }
}
