package me.RafaelAulerDeMeloAraujo.SpecialAbility;

import java.util.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import me.RafaelAulerDeMeloAraujo.main.Main;

public final class NewKitMenu implements Listener, CommandExecutor {
    private final Main main;
    private static final Set<String> invalidSounds = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public NewKitMenu(Main main) { this.main = main; }

    private static final class KitHolder implements InventoryHolder {
        final Map<Integer, KitMenuCatalog.Entry> slots = new HashMap<>();
        final UUID viewer;
        Inventory inventory;
        KitHolder(UUID viewer) { this.viewer = viewer; }
        @Override public Inventory getInventory() { return inventory; }
    }

    private static boolean eligible(Player p) {
        return Join.game.contains(p.getName()) && !Join.isLeaving(p)
            && !Habilidade.ContainsAbility(p);
    }
    private static boolean available(Player p, KitMenuCatalog.Entry kit) {
        return !Main.kits.getBoolean(kit.disabledKey())
            && (kit.permission().isEmpty() || p.hasPermission(kit.permission()) || p.hasPermission("kitpvp.kit.*"));
    }
    public static void OPENKIT(Player p) {
        if (!eligible(p)) {
            p.sendMessage("§cYou can only choose a kit while waiting in KitPvP.");
            return;
        }
        KitHolder holder = new KitHolder(p.getUniqueId());
        Inventory menu = Bukkit.createInventory(holder, 54, message("KitsInventoryName", "Kits"));
        holder.inventory = menu;
        int slot = 0;
        for (KitMenuCatalog.Entry kit : KitMenuCatalog.ENTRIES) {
            if (!available(p, kit)) continue;
            Material material = Material.matchMaterial(kit.material());
            if (material == null || !material.isItem() || material.isAir()) continue;
            if (slot >= 47) break;
            menu.setItem(slot, item(material, "§7Kit §e§l"+kit.name(), Main.kits.getString(kit.lore(), "").replace('&','§')));
            holder.slots.put(slot++,kit);
        }
        Material background = Material.matchMaterial(Main.getInstance().getConfig().getString("KITMENU-BACKGROUND-ITEM-MATERIAL","GRAY_STAINED_GLASS_PANE"));
        if (background == null || !background.isItem() || background.isAir()) background = Material.GRAY_STAINED_GLASS_PANE;
        for (int i=47; i<53; i++) menu.setItem(i,item(background," ",null));
        menu.setItem(53,item(Material.BARRIER,message("CloseKitMenuBottom","§cClose"),null));
        p.openInventory(menu);
    }
    private static String message(String key,String fallback) {
        return Main.messages.getString(key,fallback).replace('&','§');
    }
    private static ItemStack item(Material material,String title,String lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(title);
            if (lore != null) meta.setLore(List.of(lore));
            item.setItemMeta(meta);
        }
        return item;
    }
    public static void playSound(Player player,String soundName,float volume,float pitch) {
        if (soundName == null || soundName.isBlank()) return;
        try {
            player.playSound(player.getLocation(), Sound.valueOf(soundName), volume, pitch);
        } catch (IllegalArgumentException ex) {
            if (invalidSounds.add(soundName)) Main.getInstance().getLogger().warning("Invalid configured sound: "+soundName);
        }
    }
    @EventHandler
    public void kits(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof KitHolder holder)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player) || !holder.viewer.equals(player.getUniqueId())
            || event.getClickedInventory()!=holder.inventory || event.isShiftClick()
            || (!event.getClick().isLeftClick() && !event.getClick().isRightClick())) return;
        int slot=event.getRawSlot();
        KitMenuCatalog.Entry kit=holder.slots.get(slot);
        if (slot!=53 && kit==null) return;
        Main.getFolia().getScheduler().runAtEntityLater(player, () -> {
            if (!player.isOnline() || player.getOpenInventory().getTopInventory()!=holder.inventory) return;
            player.closeInventory();
            if (slot==53) { player.sendMessage(message("KitMenuClosed","§7Menu closed.")); return; }
            if (!eligible(player) || !available(player,kit)) return;
            playSound(player,main.getConfig().getString("Sound.KitMenu"),1,1);
            Bukkit.dispatchCommand(player,kit.command());
        },1L);
    }
    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof KitHolder) event.setCancelled(true);
    }
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args) {
        if (sender instanceof Player player) OPENKIT(player);
        else sender.sendMessage("Only players can open the kit menu.");
        return true;
    }
}
