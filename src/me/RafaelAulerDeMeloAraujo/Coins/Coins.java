package me.RafaelAulerDeMeloAraujo.Coins;

import java.io.IOException;
import java.util.HashMap;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import me.RafaelAulerDeMeloAraujo.main.Main;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.permission.Permission;
import net.wavemc.core.bukkit.WaveBukkit;
import net.wavemc.core.bukkit.account.WavePlayer;

public final class Coins {
    // Legacy public fields retained for compatibility with existing kits.
    public static HashMap<String, Double> bal = new HashMap<>();
    public static Economy econ;
    public static Permission perms;
    public static boolean VAULTON;

    private Coins() {}

    public static HashMap<String, Double> getCoinsMap() { return bal; }

    public static boolean setupEconomy() {
        VAULTON = Main.getInstance().getConfig().getBoolean("UseVault");
        RegisteredServiceProvider<Economy> provider =
                Bukkit.getServicesManager().getRegistration(Economy.class);
        econ = provider == null ? null : provider.getProvider();
        return !VAULTON || econ != null;
    }

    public static boolean setupPermissions() {
        RegisteredServiceProvider<Permission> provider =
                Bukkit.getServicesManager().getRegistration(Permission.class);
        perms = provider == null ? null : provider.getProvider();
        return perms != null;
    }

    private static WavePlayer account(Player player) {
        return WaveBukkit.getInstance().getPlayerManager().getPlayer(player.getName());
    }

    public static synchronized int getCoins(Player player) {
        if (VAULTON) {
            if (econ == null) return 0;
            double balance = econ.getBalance(player);
            return Double.isFinite(balance) && balance > 0
                    ? (int) Math.min(Integer.MAX_VALUE, balance) : 0;
        }
        WavePlayer data = account(player);
        return data == null || data.getPvp() == null ? 0 : Math.max(0, data.getPvp().getCoins());
    }

    public static synchronized boolean tryAddCoins(Player player, int amount) {
        if (amount <= 0) return false;
        if (VAULTON) {
            return econ != null && econ.depositPlayer(player, amount).transactionSuccess();
        }
        WavePlayer data = account(player);
        if (data == null || data.getPvp() == null) return false;
        int current = data.getPvp().getCoins();
        if (current < 0 || amount > Integer.MAX_VALUE - current) return false;
        data.getPvp().setCoins(current + amount);
        return true;
    }

    public static synchronized boolean tryRemoveCoins(Player player, int amount) {
        if (amount <= 0) return false;
        if (VAULTON) {
            return econ != null && econ.has(player, amount)
                    && econ.withdrawPlayer(player, amount).transactionSuccess();
        }
        WavePlayer data = account(player);
        if (data == null || data.getPvp() == null) return false;
        int current = data.getPvp().getCoins();
        if (current < amount) return false;
        data.getPvp().setCoins(current - amount);
        return true;
    }

    public static void addCoins(Player player, int amount) {
        tryAddCoins(player, amount);
    }

    public static synchronized void removeCoins(Player player, int amount) {
        if (amount <= 0) return;
        // Preserve the legacy internal-balance clamp for older callers.
        int debit = VAULTON ? amount : Math.min(amount, getCoins(player));
        if (debit > 0) tryRemoveCoins(player, debit);
    }

    public enum TransferResult { SUCCESS, INVALID, DEBIT_FAILED, CREDIT_FAILED, REFUND_FAILED }

    public static synchronized TransferResult transfer(Player from, Player to, int amount) {
        if (amount <= 0 || from.getUniqueId().equals(to.getUniqueId())) return TransferResult.INVALID;
        if (!tryRemoveCoins(from, amount)) return TransferResult.DEBIT_FAILED;
        if (tryAddCoins(to, amount)) return TransferResult.SUCCESS;
        if (tryAddCoins(from, amount)) return TransferResult.CREDIT_FAILED;
        Main.getInstance().getLogger().severe("Coin transfer refund failed for " + from.getUniqueId());
        return TransferResult.REFUND_FAILED;
    }

    /** Saves internal accounts only; Vault providers own their persistence. */
    public static boolean saveAccount(Player player) {
        if (VAULTON) return true;
        WavePlayer data = account(player);
        if (data == null) return false;
        try {
            WaveBukkit.getPlayerManager().getController().save(data);
            return true;
        } catch (IOException | RuntimeException ex) {
            Main.getInstance().getLogger().log(Level.WARNING, "Could not save coin account " + player.getUniqueId(), ex);
            return false;
        }
    }
}
