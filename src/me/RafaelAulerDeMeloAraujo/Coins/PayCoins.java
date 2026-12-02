package me.RafaelAulerDeMeloAraujo.Coins;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class PayCoins implements CommandExecutor {
    public static boolean isNumeric(String input) {
        try { Integer.parseInt(input); return true; }
        catch (NumberFormatException ex) { return false; }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can transfer coins.");
            return true;
        }
        if (args.length != 2 || !isNumeric(args[1]) || Integer.parseInt(args[1]) <= 0) {
            sender.sendMessage("§cUse: /paycoins <player> <positive amount>");
            return true;
        }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            player.sendMessage("§cThis player is offline.");
            return true;
        }
        int amount = Integer.parseInt(args[1]);
        switch (Coins.transfer(player, target, amount)) {
            case INVALID -> player.sendMessage("§cYou cannot transfer coins to yourself.");
            case DEBIT_FAILED -> player.sendMessage("§cInsufficient balance or payment unavailable.");
            case CREDIT_FAILED -> player.sendMessage("§cTransfer failed. Your coins were refunded.");
            case REFUND_FAILED -> player.sendMessage("§cTransfer failed. Contact an administrator.");
            case SUCCESS -> {
                boolean sourceSaved = Coins.saveAccount(player);
                boolean targetSaved = Coins.saveAccount(target);
                player.sendMessage("§aYou sent " + amount + " coins to " + target.getName() + ".");
                target.sendMessage("§aYou received " + amount + " coins from " + player.getName() + ".");
                if (!sourceSaved || !targetSaved) {
                    player.sendMessage("§cCould not confirm persistence. Contact an administrator.");
                }
            }
        }
        return true;
    }
}
