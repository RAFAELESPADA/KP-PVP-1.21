package me.RafaelAulerDeMeloAraujo.Coins;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class Commands implements CommandExecutor {
    public static boolean isNumeric(String input) {
        try { Integer.parseInt(input); return true; }
        catch (NumberFormatException ex) { return false; }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("kitpvp.coins")) {
            sender.sendMessage("§cYou do not have permission.");
            return true;
        }
        if (args.length != 2 || !isNumeric(args[1]) || Integer.parseInt(args[1]) <= 0) {
            sender.sendMessage("§cUse: /givecoins <player> <positive amount>");
            return true;
        }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            sender.sendMessage("§cThis player is offline.");
            return true;
        }
        int amount = Integer.parseInt(args[1]);
        if (!Coins.tryAddCoins(target, amount)) {
            sender.sendMessage("§cBalance update failed.");
            return true;
        }
        boolean saved = Coins.saveAccount(target);
        sender.sendMessage("§aAdded " + amount + " coins to " + target.getName() + ".");
        target.sendMessage("§aYou received " + amount + " coins.");
        if (!saved) sender.sendMessage("§cCould not confirm persistence; check the server log.");
        return true;
    }
}
