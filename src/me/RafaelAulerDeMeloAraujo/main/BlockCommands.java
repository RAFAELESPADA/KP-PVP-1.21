package me.RafaelAulerDeMeloAraujo.main;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Join;

public class BlockCommands implements Listener {
    private final Main main;

    public BlockCommands(Main main) {
        this.main = main;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (event.isCancelled() || !Join.game.contains(player.getName())) return;
        if (player.isOp() || player.hasPermission("kitpvp.unblockedcmds") || player.hasPermission("kitpvp.*")) return;
        var config = main.getConfig();
        if (!GameplayRules.blockCommand(true, false,
                config.getBoolean("EnableCommandBlockingInKitPvP"),
                config.getBoolean("EnableOnlyCommandsAllowedInKitPvP"),
                event.getMessage(), config.getStringList("BLOCKED_COMMANDS"),
                config.getStringList("ALLOWED_COMMANDS"))) return;
        event.setCancelled(true);
        player.closeInventory();
        player.sendMessage((config.getString("Prefix", "")
                + config.getString("Message.BlockedCMD-OnKitPvP", "&cComando indisponível no KitPvP.")).replace('&', '§'));
    }
}
