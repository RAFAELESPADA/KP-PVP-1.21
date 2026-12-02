package me.RafaelAulerDeMeloAraujo.SpecialAbility;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import me.RafaelAulerDeMeloAraujo.main.Main;

public final class TimeLord implements Listener {
    private static final ConcurrentHashMap<UUID, Object> freezes = new ConcurrentHashMap<>();

    public TimeLord(Main main) {}

    public static void clearFreeze(Player player) { freezes.remove(player.getUniqueId()); }
    public static void clearAll() { freezes.clear(); }

    @EventHandler
    public void onTimerLord(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND || !Habilidade.is(player, "TimeLord")
                || !Join.game.contains(player.getName())
                || player.getInventory().getItemInMainHand().getType() != Material.CLOCK
                || (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)) return;
        event.setCancelled(true);
        if (Cooldown.add(player)) {
            API.MensagemCooldown(player);
            return;
        }
        if (API.isInRegion(player)) {
            player.sendMessage("§cLeave the protected zone to use this kit.");
            return;
        }
        Cooldown.add(player, Main.kits.getInt("TimelordCooldown"));
        player.sendMessage(message("TimelordUse", "&aAbility activated."));
        double radius = Math.max(0, Main.kits.getDouble("TimelordRadius"));
        for (var entity : player.getNearbyEntities(radius, radius, radius)) {
            if (!(entity instanceof Player target) || target.equals(player)) continue;
            Main.getFolia().getScheduler().runAtEntity(target, task -> {
                if (!target.isOnline() || !Join.game.contains(target.getName())
                        || !Habilidade.ContainsAbility(target) || API.isInRegion(target)
                        || target.hasMetadata("NPC")) return;
                UUID id = target.getUniqueId();
                Object activation = new Object();
                freezes.put(id, activation);
                target.sendMessage(message("Timelordfrozen", "&cYou are frozen."));
                Main.getFolia().getScheduler().runAtEntityLater(target, () -> {
                    if (freezes.remove(id, activation) && target.isOnline()) {
                        target.sendMessage(message("TimelordUnfrozen", "&aYou can move again."));
                    }
                }, 160L);
            });
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onTimerLordado(PlayerMoveEvent event) {
        if (freezes.containsKey(event.getPlayer().getUniqueId())
                && event.getTo() != null && event.getFrom().getWorld().equals(event.getTo().getWorld())
                && event.getFrom().distanceSquared(event.getTo()) > 0) {
            event.setCancelled(true);
        }
    }

    private static String message(String key, String fallback) {
        return Main.messages.getString(key, fallback).replace('&', '§');
    }
}
