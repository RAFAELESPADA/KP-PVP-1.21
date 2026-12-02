package me.RafaelAulerDeMeloAraujo.SpecialAbility;

import java.util.UUID;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import me.RafaelAulerDeMeloAraujo.main.Main;

public final class DashAbility {
    private static final class Activation {
        final ItemStack[] armor;
        Activation(ItemStack[] armor) { this.armor = armor; }
    }
    private static final ActivationRegistry<UUID, Activation> ACTIVE = new ActivationRegistry<>();
    private DashAbility() {}

    public static boolean active(Player player) { return ACTIVE.get(player.getUniqueId()) != null; }
    public static void cancel(Player player) { ACTIVE.cancel(player.getUniqueId()); }
    public static void restoreBeforeQuit(Player player) {
        Activation activation = ACTIVE.cancel(player.getUniqueId());
        if (activation != null) player.getInventory().setArmorContents(Join.copyItems(activation.armor));
    }

    public static void use(PlayerInteractEvent event, String kit, Material trigger, Color color,
                           int boost, boolean poison, String finishMessage) {
        Player player = event.getPlayer();
        Action action = event.getAction();
        if (event.getHand() != EquipmentSlot.HAND || !Join.game.contains(player.getName())
                || !Habilidade.is(player, kit)
                || player.getInventory().getItemInMainHand().getType() != trigger
                || (action != Action.LEFT_CLICK_AIR && action != Action.LEFT_CLICK_BLOCK
                    && action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK)) return;
        event.setCancelled(true);
        if (active(player) || Cooldown.add(player)) {
            API.MensagemCooldown(player);
            return;
        }
        if (API.isInRegion(player)) {
            player.sendMessage("§cLeave the protected zone to use this kit.");
            return;
        }
        UUID uuid = player.getUniqueId();
        Activation activation = new Activation(Join.copyItems(player.getInventory().getArmorContents()));
        if (!ACTIVE.begin(uuid, activation)) return;
        int cooldown = Main.kits.getInt(kit + "Cooldown");
        Cooldown.add(player, cooldown);
        player.setVelocity(player.getEyeLocation().getDirection().multiply(boost));
        player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation(), 10);
        player.getInventory().setArmorContents(new ItemStack[]{
                armor(Material.LEATHER_BOOTS, color), armor(Material.LEATHER_LEGGINGS, color),
                armor(Material.LEATHER_CHESTPLATE, color), armor(Material.LEATHER_HELMET, color)
        });
        Main.getFolia().getScheduler().runAtEntityLater(player, () -> {
            if (!ACTIVE.finish(uuid, activation) || !player.isOnline() || player.isDead()
                    || !Join.game.contains(player.getName()) || !Habilidade.is(player, kit)) return;
            player.getInventory().setArmorContents(Join.copyItems(activation.armor));
        }, 60L);
        Main.getFolia().getScheduler().runAtEntityLater(player, () -> {
            if (player.isOnline() && Join.game.contains(player.getName())
                    && Habilidade.is(player, kit) && !Cooldown.add(player)) {
                player.sendMessage(Main.messages.getString(finishMessage, "&aAbility ready.").replace('&', '§'));
            }
        }, Math.max(1L, cooldown * 20L));

        for (var entity : player.getNearbyEntities(8, 8, 8)) {
            if (!(entity instanceof Player target) || target.equals(player)) continue;
            Main.getFolia().getScheduler().runAtEntity(target, task -> {
                if (ACTIVE.get(uuid) != activation || !target.isOnline() || target.isDead()
                        || !Join.game.contains(target.getName()) || !Habilidade.ContainsAbility(target)
                        || target.hasMetadata("NPC") || API.isInRegion(target)) return;
                target.damage(Main.kits.getDouble(kit + "Damage"), player);
                target.setVelocity(new Vector(0.1, 0, 0.1));
                if (poison) Main.darEfeito(target, PotionEffectType.POISON,
                    Main.kits.getInt("SonicPoisonTime"), Main.kits.getInt("SonicPoisonAmplifier"));
                else target.setFireTicks(120);
            });
        }
    }

    private static ItemStack armor(Material material, Color color) {
        ItemStack item = API.darArmadura(material, color);
        item.addEnchantment(Enchantment.PROTECTION, 3);
        return item;
    }
}
