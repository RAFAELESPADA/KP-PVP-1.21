package me.RafaelAulerDeMeloAraujo.Listeners;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Join;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.NewKitMenu;
import me.RafaelAulerDeMeloAraujo.main.GameplayRules;
import me.RafaelAulerDeMeloAraujo.main.Main;

public class Soup implements Listener {
    private final Main main;
    public int vida = 7;
    public int fome = 7;

    public Soup(Main main) {
        this.main = main;
    }

    @SuppressWarnings("deprecation")
    @EventHandler
    public void UsarSopa(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        EquipmentSlot hand = event.getHand();
        if (hand != EquipmentSlot.HAND && hand != EquipmentSlot.OFF_HAND) return;
        ItemStack clicked = event.getItem();
        if (clicked == null || clicked.getType() != Material.MUSHROOM_STEW) return;
        Player player = event.getPlayer();
        if (!Join.game.contains(player.getName())) return;
        var inventory = player.getInventory();
        ItemStack held = inventory.getItem(hand);
        if (held == null || held.getType() != Material.MUSHROOM_STEW || held.getAmount() <= 0) return;
        double health = player.getHealth();
        double max = player.getMaxHealth();
        double healed = GameplayRules.soupHealth(health, max, vida);
        if (!(healed > health)) return;
        event.setCancelled(true);
        player.setHealth(healed);
        if (max >= 20) player.setFoodLevel(20);
        boolean keepBowl = main.getConfig().getBoolean("KeepBowl");
        if (held.getAmount() == 1) {
            inventory.setItem(hand, keepBowl ? new ItemStack(Material.BOWL) : null);
        } else {
            ItemStack remaining = held.clone();
            remaining.setAmount(held.getAmount() - 1);
            inventory.setItem(hand, remaining);
            if (keepBowl) {
                for (ItemStack leftover : inventory.addItem(new ItemStack(Material.BOWL)).values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), leftover);
                }
            }
        }
        NewKitMenu.playSound(player, main.getConfig().getString("Sound.Soup"), 1.0F, 1.0F);
    }

    /** Legacy entry point; never clear the unrelated main hand. */
    @Deprecated
    public static void setOffhandItem(Player player, ItemStack item) {
        player.getInventory().setItemInOffHand(item);
    }

    @Deprecated
    public static int versionToNumber() {

	String version = Bukkit.getVersion();

	if (version.contains("1.8")) {
		return 18;
	} else if (version.contains("1.9")) {
		return 19;
	} else if (version.contains("1.10")) {
		return 110;
	} else if (version.contains("1.11")) {
		return 111;
	} else if (version.contains("1.12")) {
		return 112;
	} else if (version.contains("1.13")) {
		return 113;
	} else if (version.contains("1.14")) {
		return 114;
	} else if (version.contains("1.15")) {
		return 115;
	} else if (version.contains("1.16")) {
		return 116;
	} else if (version.contains("1.17")) {
		return 117;
	} else if (version.contains("1.18")) {
		return 118;
	}
		return 500;
		
	}
}
