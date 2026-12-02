package me.RafaelAulerDeMeloAraujo.SpecialAbility;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import me.RafaelAulerDeMeloAraujo.main.Main;

public final class Phantom implements Listener {
    private record Flight(ItemStack[] armor, boolean allowFlight, boolean flying) {}
    private static final ConcurrentHashMap<UUID, Flight> flights = new ConcurrentHashMap<>();

    public static void clearFlight(Player player) {
        Flight previous = flights.remove(player.getUniqueId());
        if (previous == null) return;
        // Do not re-equip an old kit during death, exit or kit replacement.
        player.setFlying(false);
        player.setAllowFlight(previous.allowFlight());
        if (previous.allowFlight() && previous.flying()) player.setFlying(true);
    }

    public static void finishFlightOnQuit(Player player) {
        Flight previous = flights.get(player.getUniqueId());
        if (previous == null) return;
        player.getInventory().setArmorContents(Join.copyItems(previous.armor()));
        clearFlight(player);
    }

    @EventHandler
    public void aogigante(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND || !Habilidade.is(player, "Phantom")
                || !Join.game.contains(player.getName())
                || player.getInventory().getItemInMainHand().getType() != Material.FEATHER
                || (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK)) return;
        event.setCancelled(true);
        UUID id = player.getUniqueId();
        if (flights.containsKey(id) || Cooldown.add(player)) {
            API.MensagemCooldown(player);
            return;
        }
        if (API.isInRegion(player)) {
            player.sendMessage("§cLeave the protected zone to use this kit.");
            return;
        }
        Flight activation = new Flight(Join.copyItems(player.getInventory().getArmorContents()),
                player.getAllowFlight(), player.isFlying());
        if (flights.putIfAbsent(id, activation) != null) return;
        player.getInventory().setArmorContents(new ItemStack[] {
            armor(Material.LEATHER_BOOTS), armor(Material.LEATHER_LEGGINGS),
            armor(Material.LEATHER_CHESTPLATE), armor(Material.LEATHER_HELMET)
        });
        player.setAllowFlight(true);
        player.setFlying(true);
        Cooldown.add(player, Main.kits.getInt("PhantomCooldown"));
        tickFlight(player, activation, 5);
    }

    private static ItemStack armor(Material material) {
        ItemStack item = API.darArmadura(material, Color.WHITE);
        item.addEnchantment(Enchantment.PROTECTION, 3);
        return item;
    }

    private static void tickFlight(Player player, Flight activation, int remaining) {
        UUID id = player.getUniqueId();
        if (flights.get(id) != activation || !player.isOnline()) return;
        if (remaining == 0) {
            if (!flights.remove(id, activation)) return;
            player.setFlying(false);
            player.setAllowFlight(activation.allowFlight());
            if (activation.allowFlight() && activation.flying()) player.setFlying(true);
            if (Habilidade.is(player, "Phantom") && Join.game.contains(player.getName()) && !player.isDead()) {
                player.getInventory().setArmorContents(Join.copyItems(activation.armor()));
                player.sendMessage(Main.messages.getString("PhantomFlyEnd", "&cFlight ended.").replace('&', '§'));
            }
            return;
        }
        player.sendMessage(Main.messages.getString("PhantomFly", "&aFlight: %time%s").replace('&', '§')
                .replace("%time%", Integer.toString(remaining)));
        player.getWorld().spawnParticle(Particle.PORTAL, player.getLocation(), 20);
        Main.getFolia().getScheduler().runAtEntityLater(player,
                () -> tickFlight(player, activation, remaining - 1), 20L);
    }

    @EventHandler
    public void aoinv(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player && flights.containsKey(player.getUniqueId())) {
            // Block alternate inventory actions that could move temporary armor.
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player && flights.containsKey(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }
}
