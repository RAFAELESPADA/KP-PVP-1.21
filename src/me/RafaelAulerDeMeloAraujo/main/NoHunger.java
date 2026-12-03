package me.RafaelAulerDeMeloAraujo.main;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Join;

public class NoHunger implements Listener {
    @EventHandler(ignoreCancelled = true)
    public void onFall(FoodLevelChangeEvent event) {
        if (event.isCancelled() || !(event.getEntity() instanceof Player player)) return;
        if (!Join.game.contains(player.getName())) return;
        if (GameplayRules.preventHunger(true,
                Main.getInstance().getConfig().getBoolean("DisableHungerOnKitPvP"))) {
            event.setCancelled(true);
        }
    }
}
