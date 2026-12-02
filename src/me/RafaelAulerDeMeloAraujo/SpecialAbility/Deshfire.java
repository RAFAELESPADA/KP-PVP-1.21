/*     */ package me.RafaelAulerDeMeloAraujo.SpecialAbility;
/*     */ 
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashMap;
/*     */ import java.util.List;

/*     */ import org.bukkit.Bukkit;
/*     */ import org.bukkit.Color;
/*     */ import org.bukkit.Effect;
/*     */ import org.bukkit.Location;
/*     */ import org.bukkit.Material;
/*     */ import org.bukkit.enchantments.Enchantment;
/*     */ import org.bukkit.entity.Entity;
/*     */ import org.bukkit.entity.Player;
/*     */ import org.bukkit.event.EventHandler;
/*     */ import org.bukkit.event.Listener;
/*     */ import org.bukkit.event.block.Action;
/*     */ import org.bukkit.event.player.PlayerDropItemEvent;
/*     */ import org.bukkit.event.player.PlayerInteractEvent;
/*     */ import org.bukkit.inventory.ItemStack;
/*     */ import org.bukkit.inventory.meta.LeatherArmorMeta;
/*     */ import org.bukkit.util.Vector;

/*     */ import me.RafaelAulerDeMeloAraujo.main.Main;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class Deshfire
/*     */   implements Listener
/*     */ {
/*  44 */   public int boost = Integer.valueOf(6).intValue();
/*  45 */  
/*  46 */   static ArrayList<String> fall = new ArrayList<String>();
/*  47 */   public static HashMap<String, ItemStack[]> Armadura = new HashMap();
/*  48 */   public static HashMap<String, ItemStack[]> saveinv = new HashMap();
/*  49 */   public static HashMap<String, ItemStack[]> armadura = new HashMap();
/*  50 */   public static HashMap<String, ItemStack[]> Armadura2 = new HashMap();
/*  51 */   public static List<Player> cooldownm = new ArrayList();
/*     */   public static Main plugin;
/*     */   
/*     */   @EventHandler
/*     */   public void DeshClick(PlayerInteractEvent event) {
    DashAbility.use(event, "Deshfire", Material.REDSTONE_BLOCK, Color.RED, boost, false, "DeshFireCooldownEnd");
}

@EventHandler
/*     */   public void onDrop(PlayerDropItemEvent event) {
/* 151 */     if (event.getItemDrop().getItemStack().getType() == Material.REDSTONE_BLOCK && Habilidade.ContainsAbility(event.getPlayer())) {
/* 152 */       event.setCancelled(true);
/*     */     }
/*     */   }
/*     */ }


/* Location:              D:\Desktop\video\Minhas Coisas do Desktop\KP-PVPvB12 (1).jar!\me\RafaelAulerDeMeloAraujo\SpecialAbility\Deshfire.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       0.7.1
 */
