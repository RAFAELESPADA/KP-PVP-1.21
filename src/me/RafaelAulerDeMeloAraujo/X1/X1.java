package me.RafaelAulerDeMeloAraujo.X1;
import java.io.IOException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import me.RafaelAulerDeMeloAraujo.SpecialAbility.API;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Cooldown;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Habilidade;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.NewKitMenu;
import me.RafaelAulerDeMeloAraujo.TitleAPI.TitleAPI;
import me.RafaelAulerDeMeloAraujo.main.GiveKitUnlocker;
import me.RafaelAulerDeMeloAraujo.main.Main;
import net.wavemc.core.bukkit.WaveBukkit;
import net.wavemc.core.bukkit.account.WavePlayer;

public class X1
  implements Listener
{
  private Main main;
  
  public X1(Main main)
  {
    this.main = main;
  }
  
  
public static final Map<String, String> convites = new java.util.concurrent.ConcurrentHashMap<>();
  
  public static final Map<String, String> lutadores = new java.util.concurrent.ConcurrentHashMap<>();
  public static final java.util.Set<Player> hide = java.util.concurrent.ConcurrentHashMap.newKeySet();
  public static final java.util.Set<Player> inx1 = java.util.concurrent.ConcurrentHashMap.newKeySet();

  public static final java.util.Set<Player> frezze = java.util.concurrent.ConcurrentHashMap.newKeySet();

  
      private static final RoundRegistry ROUNDS = new RoundRegistry();
    private static final java.util.Map<String, Object> inviteTokens = new java.util.concurrent.ConcurrentHashMap<>();
    public static void shutdown() {
        for (Player player : new java.util.ArrayList<>(inx1)) {
            RoundRegistry.Round round = ROUNDS.current(player.getUniqueId());
            if (round != null) ROUNDS.finish(round);
            showAll(player);
        }
        inx1.clear();
        frezze.clear(); hide.clear(); lutadores.clear(); convites.clear(); inviteTokens.clear();
    }
    public static boolean participating(Player player) { return inx1.contains(player); }
    public static boolean fighting(Player player) { return ROUNDS.current(player.getUniqueId()) != null; }
    public static boolean canFight(Player a, Player b) { return ROUNDS.mayFight(a.getUniqueId(), b.getUniqueId()); }
    private static boolean eligible(Player player) {
        return player.isOnline() && !player.isDead() && !player.hasMetadata("NPC")
            && me.RafaelAulerDeMeloAraujo.SpecialAbility.Join.game.contains(player.getName())
            && inx1.contains(player)
            && Habilidade.is(player, Main.cfg_x1.getString("x1.ability", "X1"));
    }
    private static void clearInvites(String name) {
        inviteTokens.remove(name);
        convites.remove(name);
        convites.entrySet().removeIf(e -> {
            if (!e.getValue().equals(name)) return false;
            inviteTokens.remove(e.getKey());
            return true;
        });
    }
    public static void forget(Player player) {
        inx1.remove(player);
        frezze.remove(player);
        hide.remove(player);
        clearInvites(player.getName());
    }
    private static void showAll(Player player) {
        if (player == null) return;
        hide.remove(player);
        frezze.remove(player);
        for (Player online : Bukkit.getOnlinePlayers()) player.showPlayer(Main.getInstance(), online);
    }
    private static boolean endRound(RoundRegistry.Round round, Player first, Player second) {
        if (!ROUNDS.finish(round)) return false;
        for (Player player : new Player[]{first, second}) {
            if (player == null) continue;
            lutadores.remove(player.getName());
            clearInvites(player.getName());
            showAll(player);
        }
        // Remove any remaining entries even if a participant went offline.
        lutadores.clear();
        return true;
    }
    private static Player opponent(RoundRegistry.Round round, Player player) {
        return Bukkit.getPlayer(round.opponent(player.getUniqueId()));
    }
    private static void returnWaiting(Player player) {
        if (player != null && player.isOnline() && !player.isDead()
                && inx1.contains(player) && me.RafaelAulerDeMeloAraujo.SpecialAbility.Join.game.contains(player.getName())) {
            entrar1v1(player);
        }
    }
    public static void disconnect(Player player) {
        RoundRegistry.Round round = ROUNDS.current(player.getUniqueId());
        if (round != null) {
            Player other = opponent(round, player);
            if (endRound(round, player, other) && other != null && other.isOnline()) {
                other.sendMessage(Main.cfg_x1.getString("x1.msg.disconect", "&cOpponent disconnected.").replace('&', '§'));
                returnWaiting(other);
            }
        }
        forget(player);
    }
public static void sair1v1(Player p) {
    if (fighting(p)) { p.sendMessage("§cYou cannot leave during a match."); return; }
    String spawn = Main.plugin.getConfig().getString("Spawn.World");
    org.bukkit.World w = spawn == null ? null : Bukkit.getWorld(spawn);
    double x = Main.plugin.getConfig().getDouble("Spawn.X");
    double y = Main.plugin.getConfig().getDouble("Spawn.Y");
    double z = Main.plugin.getConfig().getDouble("Spawn.Z");
    if (w == null) { p.sendMessage("§cKitPvP lobby is unavailable."); return; }
    showAll(p);
    forget(p);
    Location lobby = new Location(w, x, y, z);
    lobby.setPitch((float)Main.plugin.getConfig().getDouble("Spawn.Pitch"));
    lobby.setYaw((float)Main.plugin.getConfig().getDouble("Spawn.Yaw"));
    p.getInventory().clear();
   ;
          Main.getFolia().getScheduler().teleportAsync(p, lobby);
    p.getInventory().setLeggings(new ItemStack(Material.AIR));
    p.getInventory().setBoots(new ItemStack(Material.AIR));
p.getInventory().setArmorContents(null);
if (!Main.getInstance().getConfig().getBoolean("DisableInitialItems")) {
	
      ItemStack kitsr = Main.getInstance().getConfig().getItemStack("KitsItem");
      ItemMeta kitsr2 = kitsr.getItemMeta();
      kitsr2.setDisplayName(Main.messages.getString("KitsItemName").replace("&", "§"));
      kitsr.setItemMeta(kitsr2);
      ItemStack kits = Main.getInstance().getConfig().getItemStack("ShopItem");
      ItemMeta kits2 = kits.getItemMeta();
      kits2.setDisplayName(Main.messages.getString("ShopItemName").replace("&", "§"));
      kits.setItemMeta(kits2);
      ItemStack st = Main.getInstance().getConfig().getItemStack("1v1Item");
      ItemMeta st2 = st.getItemMeta();
      st2.setDisplayName(Main.messages.getString("1v1ItemName").replace("&", "§"));
      st.setItemMeta(st2);
ItemStack stats = Main.getInstance().getConfig().getItemStack("StatsItem");
          ItemMeta stats2 = stats.getItemMeta();
          stats2.setDisplayName(Main.messages.getString("StatsItemName").replace("&", "§"));
          stats.setItemMeta(stats2);
p.getInventory().setItem(Main.getInstance().getConfig().getInt("StatsItemSlot"), stats);

ItemStack stats1 = Main.getInstance().getConfig().getItemStack("ClickTestItem");
          ItemMeta stats12 = stats1.getItemMeta();
          stats12.setDisplayName(Main.messages.getString("ClickTestItemName").replace("&", "§"));
          stats1.setItemMeta(stats12);
ItemStack warp = Main.getInstance().getConfig().getItemStack("WarpItem");
          ItemMeta warp2 = warp.getItemMeta();
          warp2.setDisplayName("§aWarps");
          warp.setItemMeta(warp2);
if (!Main.getInstance().getConfig().getBoolean("DisableWarpItem")) {
	p.getInventory().setItem(Main.getInstance().getConfig().getInt("WarpItemSlot"), warp);
	}
ItemStack sair = Main.getInstance().getConfig().getItemStack("LeaveItem");
          ItemMeta sair2 = sair.getItemMeta();
          sair2.setDisplayName(Main.messages.getString("LeaveItemName").replace("&", "§"));
          sair.setItemMeta(sair2);
if (!Main.getInstance().getConfig().getBoolean("DisableLeaveItem")) {
	p.getInventory().setItem(Main.getInstance().getConfig().getInt("LeaveItemSlot"), sair);
}
    
if (!Main.getInstance().getConfig().getBoolean("DisableClickTestItem")) {
	p.getInventory().setItem(Main.getInstance().getConfig().getInt("ClickTestItemSlot"), stats1);
	}
p.getInventory().setItem(Main.getInstance().getConfig().getInt("KitsItemSlot"), kitsr);
if (!Main.getInstance().getConfig().getBoolean("DisableShop")) {
    	p.getInventory().setItem(Main.getInstance().getConfig().getInt("ShopItemSlot"), kits);
}
      	p.getInventory().setItem(Main.getInstance().getConfig().getInt("1v1ItemSlot"), st);
      }

      p.updateInventory();
      p.updateInventory();
    Habilidade.removeAbility(p);
    API.vida(p);
    
GiveKitUnlocker.GiveUnlockers(p);

    p.updateInventory();
    p.sendMessage(Main.messages.getString("1v1Leave").replace("&", "§"));NewKitMenu.playSound(p, Main.getInstace().getConfig().getString("Sound.1v1"), 1.0F, 1.0F);

TitleAPI.sendTitle(p, Integer.valueOf(20), Integer.valueOf(60), Integer.valueOf(20), Main.getInstance().getConfig().getString("Title.1v1Leave").replace("&", "§"), "");
  }
  


  public static void entrar1v1(Player p)
  {
	
	
    
String worldName = Main.cfg_x1.getString("x1.coords.spawn.world");
    org.bukkit.World w = worldName == null ? null : Bukkit.getWorld(worldName);
    if (w == null || fighting(p) || Sumo.fighting(p)
            || me.RafaelAulerDeMeloAraujo.SpecialAbility.Gladiator.fighting(p)
            || !me.RafaelAulerDeMeloAraujo.SpecialAbility.Join.game.contains(p.getName())) return;
    Sumo.forget(p);
    p.setGameMode(org.bukkit.GameMode.SURVIVAL);
    inx1.add(p);
    clearInvites(p.getName());
   ;
          Main.getFolia().getScheduler().teleportAsync(p, new Location(w, Main.cfg_x1.getDouble("x1.coords.spawn.x"), 
      Main.cfg_x1.getDouble("x1.coords.spawn.y"), Main.cfg_x1.getDouble("x1.coords.spawn.z")));
    p.getInventory().clear();
    p.getInventory().setArmorContents(null);
    
    ItemStack v1 = new ItemStack(Material.BLAZE_ROD);
    ItemMeta v12 = v1.getItemMeta();
    v12.setDisplayName(Main.messages.getString("1v1InviteItemName").replace("&", "§"));
    v1.setItemMeta(v12);
    ItemStack rd1 = new ItemStack(Material.REDSTONE);
    ItemMeta rd12 = rd1.getItemMeta();
    rd12.setDisplayName(Main.messages.getString("1v1LeaveItemName").replace("&", "§"));
    rd1.setItemMeta(rd12);
    
    p.getInventory().setItem(0, v1);
    p.getInventory().setItem(8, rd1);
    
    Cooldown.remove(p);API.vida(p);
    
    p.setExp(0.0F);
    p.setLevel(0);
    Habilidade.setAbility(p, Main.cfg_x1.getString("x1.ability", "X1"));
NewKitMenu.playSound(p, Main.getInstace().getConfig().getString("Sound.1v1"), 1.0F, 1.0F);  }
  

  public static void set1v1(Player p)
  {
    p.getInventory().clear();
    p.getInventory().setArmorContents(null);
    ItemStack dima = new ItemStack(Material.DIAMOND_SWORD);
    ItemMeta souperaa = dima.getItemMeta();
    souperaa.setDisplayName("§cSword");
    dima.setItemMeta(souperaa);
    p.getInventory().addItem(new ItemStack[] { dima });
    p.getInventory().setHelmet(new ItemStack(Material.IRON_HELMET));
    p.getInventory().setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
    p.getInventory().setLeggings(new ItemStack(Material.IRON_LEGGINGS));
    p.getInventory().setBoots(new ItemStack(Material.IRON_BOOTS));
    
    ItemStack sopa = new ItemStack(Material.MUSHROOM_STEW);
    ItemMeta sopas = sopa.getItemMeta();
    sopas.setDisplayName("§6Soup");
    sopa.setItemMeta(sopas);
Habilidade.setAbility(p, "1v1Fight");
    for (int i = 0; i <= 7; i++) {
      p.getInventory().addItem(new ItemStack[] { sopa });
      p.updateInventory();
    }
  }
  @EventHandler
  public void cmdT(PrepareItemCraftEvent  e) {
	 for (HumanEntity entity : e.getViewers()) {
        if (entity instanceof Player) {
            Player p = (Player) entity;
    if (inx1.contains(p)) {
	ItemStack air = new ItemStack(Material.AIR);
	e.getInventory().setResult(air);
    }
        }
	 }
}
@EventHandler
  public void cmfdT(PlayerDropItemEvent  e) {
	if (e.getItemDrop().getItemStack() == new ItemStack(Material.DIAMOND_SWORD) || e.getItemDrop().getItemStack() == new ItemStack(Material.IRON_SWORD) || e.getItemDrop().getItemStack() == new ItemStack(Material.STONE_SWORD) || e.getItemDrop().getItemStack() == new ItemStack(Material.WOODEN_SWORD) || e.getItemDrop().getItemStack() == new ItemStack(Material.GOLDEN_SWORD)) {
		if (lutadores.containsKey(e.getPlayer().getName())) {
			e.setCancelled(true);
		}
	}
}



  public static void aceitar(Player p1, Player p2) {
    if (!eligible(p1) || !eligible(p2) || p1.equals(p2)) return;
    if (Main.getFolia().isFolia()) {
        p2.sendMessage("§cThis arena is currently supported on Paper only.");
        return;
    }
    Location first = arenaLocation("loc_1"), second = arenaLocation("loc_2");
    if (first == null || second == null || !first.getWorld().equals(second.getWorld())) {
        p2.sendMessage("§cArena is not configured.");
        return;
    }
    RoundRegistry.Round round = ROUNDS.reserve(p1.getUniqueId(), p2.getUniqueId());
    if (round == null) { p2.sendMessage("§cArena is occupied."); return; }
    clearInvites(p1.getName());
    clearInvites(p2.getName());
    lutadores.put(p1.getName(), p2.getName());
    lutadores.put(p2.getName(), p1.getName());
    frezze.add(p1); frezze.add(p2);
    try {
        var a = Main.getFolia().getScheduler().teleportAsync(p1, first);
        var b = Main.getFolia().getScheduler().teleportAsync(p2, second);
        a.thenCombine(b, (x, y) -> Boolean.TRUE.equals(x) && Boolean.TRUE.equals(y))
            .whenComplete((ok, error) -> Main.getFolia().getScheduler().runNextTick(task -> {
                if (!ROUNDS.current(round)) return;
                if (error != null || !Boolean.TRUE.equals(ok) || !eligible(p1) || !eligible(p2)) {
                    if (endRound(round, p1, p2)) { returnWaiting(p1); returnWaiting(p2); }
                    return;
                }
                set1v1(p1); set1v1(p2);
                for (Player online : Bukkit.getOnlinePlayers()) {
                    if (!online.equals(p1) && !online.equals(p2)) {
                        p1.hidePlayer(Main.getInstance(), online);
                        p2.hidePlayer(Main.getInstance(), online);
                    }
                }
                hide.add(p1); hide.add(p2);
                p1.showPlayer(Main.getInstance(), p2);
                p2.showPlayer(Main.getInstance(), p1);
                countdown(round, p1, p2, 3);
            }));
    } catch (RuntimeException ex) {
        if (endRound(round, p1, p2)) { returnWaiting(p1); returnWaiting(p2); }
        Main.getInstance().getLogger().warning("Could not prepare X1 arena: " + ex.getMessage());
    }
}
private static Location arenaLocation(String name) {
    String key = "x1.coords." + name + ".";
    String world = Main.cfg_x1.getString(key + "world");
    org.bukkit.World w = world == null ? null : Bukkit.getWorld(world);
    if (w == null) return null;
    return new Location(w, Main.cfg_x1.getDouble(key+"x"), Main.cfg_x1.getDouble(key+"y"),
        Main.cfg_x1.getDouble(key+"z"), (float)Main.cfg_x1.getDouble(key+"yaw"), (float)Main.cfg_x1.getDouble(key+"pitch"));
}
private static void countdown(RoundRegistry.Round round, Player p1, Player p2, int remaining) {
    if (!ROUNDS.current(round)) return;
    if (!p1.isOnline() || !p2.isOnline() || p1.isDead() || p2.isDead()) {
        if (endRound(round,p1,p2)) { returnWaiting(p1); returnWaiting(p2); }
        return;
    }
    if (remaining == 0) {
        if (!ROUNDS.start(round)) return;
        frezze.remove(p1); frezze.remove(p2);
    }
    String title = remaining == 0 ? "§a§lGO!" : "§e§l" + remaining;
    for (Player player : new Player[]{p1,p2}) {
        TitleAPI.sendTitle(player, 10, 10, 10, title, "");
        NewKitMenu.playSound(player, Main.getInstance().getConfig().getString("Sound.1v1"), 1, 1);
    }
    if (remaining > 0) Main.getFolia().getScheduler().runAtEntityLater(p1,
        () -> countdown(round,p1,p2,remaining-1),20L);
}

@EventHandler
  public void entrar(PlayerMoveEvent e)
  {
    if (frezze.contains(e.getPlayer()) && !(e instanceof org.bukkit.event.player.PlayerTeleportEvent) && e.getTo() != null && (e.getFrom().getX() != e.getTo().getX() || e.getFrom().getY() != e.getTo().getY() || e.getFrom().getZ() != e.getTo().getZ())) {
        e.setCancelled(true);
    }
  }
  @EventHandler
  public void interact(PlayerInteractEvent e) {
    if ((Habilidade.getAbility(e.getPlayer()).equalsIgnoreCase(Main.cfg_x1.getString("x1.ability"))) && 
      (((e.getAction() == Action.RIGHT_CLICK_AIR) || (e.getAction() == Action.RIGHT_CLICK_BLOCK))&& 
      (e.getPlayer().getItemInHand().getType().equals(Material.REDSTONE)))) {
	            e.setCancelled(true);
      sair1v1(e.getPlayer());
    }
  }
  

  @EventHandler
  public void entrar(PlayerJoinEvent e)
  {
    for (Player p : hide) {
      p.hidePlayer(Main.getInstance(), e.getPlayer());
    }
  }
  
  @EventHandler
  public void cmd(PlayerCommandPreprocessEvent e) {
    if (Habilidade.getAbility(e.getPlayer()).equalsIgnoreCase(Main.cfg_x1.getString("x1.ability"))) {
      e.getPlayer().sendMessage(Main.cfg_x1.getString("x1.msg.no_cmd").replace("&", "§"));
      e.setCancelled(true);
      return;
    }
  }
  
  @EventHandler
  public void kick(PlayerQuitEvent e) { disconnect(e.getPlayer()); }

@EventHandler
  public void morrer(PlayerDeathEvent event) {
    Player loser = event.getEntity();
    RoundRegistry.Round round = ROUNDS.current(loser.getUniqueId());
    if (round == null) return;
    Player winner = opponent(round, loser);
    boolean award = ROUNDS.live(round) && winner != null && winner.isOnline();
    if (!endRound(round, loser, winner)) return;
    event.getDrops().clear();
    event.setDroppedExp(0);
    if (award) recordResult(winner, loser);
    returnWaiting(winner);
    // The existing KitPvP respawn handler returns the deceased X1 player.
}
private static void recordResult(Player winner, Player loser) {
    try {
        WavePlayer w = WaveBukkit.getPlayerManager().getPlayer(winner.getName());
        WavePlayer l = WaveBukkit.getPlayerManager().getPlayer(loser.getName());
        if (w == null || l == null || w.getPvp() == null || l.getPvp() == null) return;
        w.getPvp().addWinsX1(1);
        w.getPvp().setWinstreakx1(w.getPvp().getWinstreakx1() + 1);
        l.getPvp().setWinstreakx1(0);
        l.getPvp().setDeathsx1(l.getPvp().getDeathsx1() + 1);
        WaveBukkit.getPlayerManager().getController().save(l);
        WaveBukkit.getPlayerManager().getController().save(w);
    } catch (Exception ex) {
        Main.getInstance().getLogger().log(java.util.logging.Level.WARNING, "Could not persist X1 result", ex);
    }
}

@EventHandler
  public void InteractItem(PlayerInteractEntityEvent event) {
    Player sender = event.getPlayer();
    if (event.getHand() != org.bukkit.inventory.EquipmentSlot.HAND
        || !(event.getRightClicked() instanceof Player target)
        || sender.equals(target) || !eligible(sender) || !eligible(target)
        || sender.getInventory().getItemInMainHand().getType() != Material.BLAZE_ROD) return;
    event.setCancelled(true);
    String from = sender.getName(), to = target.getName();
    if (from.equals(convites.get(to))) { aceitar(target, sender); return; }
    Object token = new Object();
    if (inviteTokens.putIfAbsent(from, token) != null) {
        sender.sendMessage(Main.cfg_x1.getString("x1.msg.invite_cooldown", "&cWait before inviting again.").replace('&','§'));
        return;
    }
    convites.put(from,to);
    sender.sendMessage(Main.cfg_x1.getString("x1.msg.invite", "&aInvited $player$.").replace("$player$",to).replace('&','§'));
    target.sendMessage(Main.cfg_x1.getString("x1.msg.guest", "&a$player$ invited you.").replace("$player$",from).replace('&','§'));
    Main.getFolia().getScheduler().runAtEntityLater(sender, () -> {
        if (inviteTokens.remove(from, token)) convites.remove(from,to);
    }, 80L);
}

private static ItemStack make(Material material, int amount, int shrt, String displayName, List<String> lore)
  {
    ItemStack item = new ItemStack(material, amount, (short)shrt);
    ItemMeta meta = item.getItemMeta();
    meta.setDisplayName(displayName);
    meta.setLore(lore);
    item.setItemMeta(meta);
    return item;
  }
}



