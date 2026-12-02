package me.RafaelAulerDeMeloAraujo.SpecialAbility;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import me.RafaelAulerDeMeloAraujo.main.Main;

public final class Monk implements Listener {
    @EventHandler(ignoreCancelled = true)
    public void aoMonk(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND || !(event.getRightClicked() instanceof Player target)
                || !Habilidade.is(player, "Monk") || !Join.game.contains(player.getName())
                || !Join.game.contains(target.getName()) || target.hasMetadata("NPC")
                || player.getInventory().getItemInMainHand().getType() != Material.BLAZE_ROD) return;
        if (API.isInRegion(player) || API.isInRegion(target)) {
            player.sendMessage("§cYou cannot use this kit in a protected zone.");
            return;
        }
        if (Cooldown.add(player)) {
            API.MensagemCooldown(player);
            return;
        }
        event.setCancelled(true);
        var inventory = target.getInventory();
        int held = inventory.getHeldItemSlot();
        int size = inventory.getStorageContents().length;
        if (size <= 1) return;
        int slot = ThreadLocalRandom.current().nextInt(size - 1);
        if (slot >= held) slot++;
        ItemStack selected = inventory.getItem(slot);
        ItemStack hand = inventory.getItem(held);
        inventory.setItem(held, selected);
        inventory.setItem(slot, hand);
        target.sendMessage(Main.messages.getString("MonkedMessage", "&cYour held item was switched.").replace('&', '§'));
        player.sendMessage(Main.messages.getString("MonkUse", "&aYou switched %player%'s item.")
                .replace('&', '§').replace("%player%", target.getName()));
        Cooldown.add(player, Main.kits.getInt("MonkCooldown"));
    }
}
