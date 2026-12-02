package me.RafaelAulerDeMeloAraujo.main;

import java.util.List;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import me.RafaelAulerDeMeloAraujo.Coins.Coins;
import me.RafaelAulerDeMeloAraujo.Listeners.CustomHolder2;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Join;

public final class Shop implements Listener, CommandExecutor {
    // Kept for the existing hotbar menu integration.
    public static Inventory shop;
    private final Main main;

    public Shop(Main main) {
        this.main = main;
        if (shop == null) {
            shop = Bukkit.createInventory(new CustomHolder2(), 54,
                    message("ShopInventoryName", "Kit shop"));
        }
        render();
    }

    private static String message(String key, String fallback) {
        return Main.messages.getString(key, fallback).replace('&', '§');
    }

    private void render() {
        shop.clear();
        for (ShopCatalog.Kit kit : ShopCatalog.KITS) {
            shop.setItem(kit.slot(), item(Material.valueOf(kit.material()), "§c" + kit.name(),
                    message("ShopPriceLore", "§7Price:") + " " + kit.price()));
        }
        shop.setItem(53, item(Material.BARRIER, "§cClose", message("CloseShopLore", "Close the shop")));
        Material background = Material.matchMaterial(main.getConfig().getString(
                "SHOP-BACKGROUND-ITEM-MATERIAL", "GRAY_STAINED_GLASS_PANE"));
        if (background == null || !background.isItem() || background.isAir()) {
            background = Material.GRAY_STAINED_GLASS_PANE;
        }
        for (int i = 0; i < shop.getSize(); i++) {
            if (shop.getItem(i) == null) {
                shop.setItem(i, item(background, message("ShopItemContents", " "), null));
            }
        }
    }

    private static ItemStack item(Material material, String name, String lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore != null) meta.setLore(List.of(lore));
            item.setItemMeta(meta);
        }
        return item;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (sender instanceof Player player) openMenu(player);
        else sender.sendMessage("Only players can open the kit shop.");
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onShopAlias(PlayerCommandPreprocessEvent event) {
        String command = event.getMessage();
        if (command.equalsIgnoreCase("/kp shop") || command.equalsIgnoreCase("/kitpvp shop")) {
            event.setCancelled(true);
            openMenu(event.getPlayer());
        }
    }

    public void openMenu(Player player) {
        if (!Join.game.contains(player.getName())) {
            player.sendMessage("§cYou must be in KitPvP to open the shop.");
            return;
        }
        player.openInventory(shop);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (event.getView().getTopInventory() != shop) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (event.getClickedInventory() != shop) return;
        if (!event.getClick().isLeftClick() && !event.getClick().isRightClick()) return;
        if (event.isShiftClick()) return;
        if (event.getRawSlot() == 53) {
            closeNextTick(player);
            return;
        }
        ShopCatalog.Kit kit = ShopCatalog.at(event.getRawSlot());
        if (kit == null || !Join.game.contains(player.getName())) return;
        purchase(player, kit);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory() == shop) event.setCancelled(true);
    }

    private void purchase(Player player, ShopCatalog.Kit kit) {
        if (player.hasPermission("kitpvp.kit.*") || player.hasPermission(kit.permission())) {
            player.sendMessage("§cYou already have this kit.");
            return;
        }
        if (Main.kits.getBoolean(kit.disabledKey())) {
            player.sendMessage("§cThis kit is disabled.");
            return;
        }
        if (Coins.perms == null || !Coins.tryRemoveCoins(player, kit.price())) {
            player.sendMessage(message("NoFundsShop", "§cInsufficient coins or shop unavailable."));
            return;
        }

        boolean granted;
        try {
            granted = Coins.perms.playerAdd(player, kit.permission());
        } catch (RuntimeException ex) {
            // A provider exception may occur after applying a permission; do not blindly refund.
            main.getLogger().log(Level.SEVERE, "Uncertain kit purchase for " + player.getUniqueId()
                    + " (" + kit.permission() + ")", ex);
            player.sendMessage("§cPurchase could not be confirmed. Contact an administrator.");
            return;
        }

        if (!granted) {
            boolean refunded = Coins.tryAddCoins(player, kit.price());
            if (!refunded) main.getLogger().severe("Shop refund failed for " + player.getUniqueId());
            player.sendMessage(refunded ? "§cPurchase failed. Your coins were refunded."
                    : "§cPurchase failed. Contact an administrator.");
            return;
        }

        boolean saved = Coins.saveAccount(player);
        player.sendMessage("§aYou purchased " + kit.name() + " for " + kit.price() + " coins.");
        if (!saved) player.sendMessage("§cCould not confirm persistence. Contact an administrator.");
        closeNextTick(player);
    }

    private void closeNextTick(Player player) {
        Main.getFolia().getScheduler().runAtEntityLater(player, () -> {
            if (player.getOpenInventory().getTopInventory() == shop) player.closeInventory();
        }, 1L);
    }
}
