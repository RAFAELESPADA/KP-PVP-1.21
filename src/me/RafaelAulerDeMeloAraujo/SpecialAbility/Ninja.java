/*     */ package me.RafaelAulerDeMeloAraujo.SpecialAbility;
/*     */ import java.util.HashMap;
import java.util.concurrent.TimeUnit;

import org.bukkit.ChatColor;
/*     */ import org.bukkit.GameMode;
/*     */ import org.bukkit.Material;
/*     */ import org.bukkit.command.Command;
/*     */ import org.bukkit.command.CommandExecutor;
/*     */ import org.bukkit.command.CommandSender;
/*     */ import org.bukkit.entity.Player;
/*     */ import org.bukkit.event.EventHandler;
/*     */ import org.bukkit.event.Listener;
/*     */ import org.bukkit.event.entity.EntityDamageByEntityEvent;
/*     */ import org.bukkit.event.player.PlayerToggleSneakEvent;
/*     */ import org.bukkit.inventory.ItemStack;
/*     */ import org.bukkit.inventory.meta.ItemMeta;

/*     */ import me.RafaelAulerDeMeloAraujo.TitleAPI.TitleAPI;
/*     */ import me.RafaelAulerDeMeloAraujo.main.Main;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class Ninja
/*     */   implements Listener, CommandExecutor
/*     */ {
/*     */   private Main main;
/*     */   static Main plugin;
/*     */   
/*     */   public Ninja(Main main)
/*     */   {
/*  38 */     this.main = main;
/*  39 */     plugin = main;
/*     */   }
/*     */   
    private static final java.util.concurrent.ConcurrentMap<java.util.UUID, java.util.UUID> targets =
            new java.util.concurrent.ConcurrentHashMap<>();

    public static void clearTarget(Player player) {
        java.util.UUID id = player.getUniqueId();
        targets.remove(id);
        targets.entrySet().removeIf(entry -> entry.getValue().equals(id));
    }

    @EventHandler(ignoreCancelled = true)
    public void dano(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player attacker && event.getEntity() instanceof Player victim
                && Habilidade.is(attacker, "Ninja") && Join.game.contains(attacker.getName())
                && Join.game.contains(victim.getName()) && !victim.hasMetadata("NPC")) {
            targets.put(attacker.getUniqueId(), victim.getUniqueId());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void shift(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        if (!event.isSneaking() || !Habilidade.is(player, "Ninja")
                || !Join.game.contains(player.getName())) return;
        java.util.UUID targetId = targets.get(player.getUniqueId());
        if (targetId == null) return;
        Player target = org.bukkit.Bukkit.getPlayer(targetId);
        if (target == null || target.isDead() || !Join.game.contains(target.getName())
                || !player.getWorld().equals(target.getWorld())) return;
        if (API.isInRegion(player) || API.isInRegion(target)) {
            player.sendMessage("§cYou cannot use Ninja in a protected zone.");
            return;
        }
        double range = Math.max(0, Main.kits.getDouble("NinjaErrorBlockNumber"));
        if (player.getLocation().distanceSquared(target.getLocation()) > range * range) {
            player.sendMessage(Main.messages.getString("NinjaError", "&cTarget is too far away.").replace('&', '§'));
            return;
        }
        if (Cooldown.add(player)) {
            API.MensagemCooldown(player);
            return;
        }
        Cooldown.add(player, Main.kits.getInt("NinjaCooldown"));
        Main.getFolia().getScheduler().teleportAsync(player, target.getLocation());
        player.sendMessage(Main.messages.getString("NinjaTeleport", "&aTeleported to %player%.")
                .replace('&', '§').replace("%player%", target.getName()));
    }

/*     */   public boolean onCommand(CommandSender sender, Command command, String cmd, String[] args)
/*     */   {
/*  89 */     if (!(sender instanceof Player p)) { sender.sendMessage("Only players can select kits."); return true; }
/*  90 */     ItemStack dima = new ItemStack(Material.DIAMOND_SWORD);
/*  91 */     ItemMeta souperaa = dima.getItemMeta();
/*  92 */     souperaa.setDisplayName("§cSword");
/*  93 */     dima.setItemMeta(souperaa);
/*  94 */     ItemStack sopa = new ItemStack(Material.MUSHROOM_STEW);
/*  95 */     ItemMeta sopas = sopa.getItemMeta();
/*  96 */     sopas.setDisplayName("§6Soup");
/*  97 */     sopa.setItemMeta(sopas);
/*     */     
/*  99 */     ItemStack capacete0 = new ItemStack(Material.IRON_HELMET);
/*     */     
/* 101 */     ItemStack peitoral0 = new ItemStack(Material.IRON_CHESTPLATE);
/*     */     
/* 103 */     ItemStack calca0 = new ItemStack(Material.IRON_LEGGINGS);
/*     */     
/* 105 */     ItemStack Bota0 = new ItemStack(Material.IRON_BOOTS);
/*     */     
/*     */ 
/*     */ 
/* 109 */     if (cmd.equalsIgnoreCase("ninja")) {
/* 110 */       if (Habilidade.ContainsAbility(p)) {
/* 111 */         p.sendMessage(String.valueOf(this.main.getConfig().getString("Prefix").replace("&", "§")) + this.main.getConfig().getString("Message.KitUse").replace("&", "§"));
/* 112 */        NewKitMenu.playSound(p, Main.getInstace().getConfig().getString("Sound.StomperDamage"), 1.0F, 1.0F);
 return true;
/*     */       }
/* 115 */       if (!Join.game.contains(p.getName()))
/*     */       {
/* 117 */         p.sendMessage(String.valueOf(this.main.getConfig().getString("Prefix").replace("&", "§")) + " §eYou are not in kitpvp to choose this kit!");
/* 118 */         return true;
/*     */       }
/* 120 */       if (!p.hasPermission("kitpvp.kit.ninja")) {
/* 121 */         p.sendMessage(String.valueOf(this.main.getConfig().getString("Prefix").replace("&", "§")) + this.main.getConfig().getString("Permission").replace("&", "§").replaceAll("%permisson%", cmd));
/* 122 */         return true;
/*     */       }
/*     */       if (Main.kits.getBoolean("NinjaDisabled")) {
	p.sendMessage(API.NomeServer + ChatColor.RED + "The Ninja kit is disabled, sorry");
	return true;
}
/* 125 */       p.sendMessage(String.valueOf(this.main.getConfig().getString("Prefix").replace("&", "§")) + this.main.getConfig().getString("Message.Kit").replaceAll("%kit%", "Ninja").replace("&", "§"));
/* 126 */       p.setGameMode(GameMode.ADVENTURE);
/* 127 */       p.getInventory().clear();
/* 128 */       Habilidade.setAbility(p, "Ninja");
/*     */       
/* 130 */       p.getInventory().setHelmet(capacete0);
/* 131 */       p.getInventory().setChestplate(peitoral0);
/* 132 */       p.getInventory().setLeggings(calca0);
/* 133 */       p.getInventory().setBoots(Bota0);
/*     */       
/* 135 */       p.getInventory().addItem(new ItemStack[] { dima });
/*     */       API.give(p);
RTP.TeleportArenaRandom(p);
/* 137 */       for (int i = 0; i <= 34; i++) {
/* 138 */         p.getInventory().addItem(new ItemStack[] { sopa });
NewKitMenu.playSound(p, Main.getInstace().getConfig().getString("Sound.KitUse"), 1.0F, 1.0F);
/*     */       }
/*     */     }
/* 142 */     TitleAPI.sendTitle(p, Integer.valueOf(20), Integer.valueOf(60), Integer.valueOf(20), this.main.getConfig().getString("Title.KitTitle"), this.main.getConfig().getString("Title.KitSubTitle").replaceAll("%kit%", "Ninja"));
/*     */     
/*     */ 
/* 145 */     return false;
/*     */   }
/*     */ }


/* Location:              D:\Desktop\video\Minhas Coisas do Desktop\KP-PVPvB12 (1).jar!\me\RafaelAulerDeMeloAraujo\SpecialAbility\Ninja.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       0.7.1
 */
