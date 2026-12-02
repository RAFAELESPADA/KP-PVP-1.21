package me.RafaelAulerDeMeloAraujo.SpecialAbility;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import me.RafaelAulerDeMeloAraujo.X1.X1;
import me.RafaelAulerDeMeloAraujo.X1.Sumo;
import me.RafaelAulerDeMeloAraujo.main.Main;

public final class Gladiator implements Listener {
    // Compatibility views for existing kit checks.
    public static final Set<String> gladgladiator = ConcurrentHashMap.newKeySet();
    public static final Map<String, String> lutando = new ConcurrentHashMap<>();
    private record Match(UUID first, UUID second, String firstName, String secondName,
                         Location firstReturn, Location secondReturn, Location origin,
                         Set<Location> shell) {
        UUID opponent(UUID id) { return first.equals(id) ? second : first; }
        Location returnLocation(UUID id) { return first.equals(id) ? firstReturn : secondReturn; }
        boolean inside(Location location) {
            return origin.getWorld().equals(location.getWorld())
                && Math.abs(location.getBlockX() - origin.getBlockX()) <= 8
                && Math.abs(location.getBlockZ() - origin.getBlockZ()) <= 8
                && location.getBlockY() >= origin.getBlockY() - 1
                && location.getBlockY() <= origin.getBlockY() + 4;
        }
    }
    private static final Map<UUID, Match> matches = new ConcurrentHashMap<>();
    private static final Set<Location> ownedBlocks = new HashSet<>();

    public static boolean fighting(Player player) { return matches.containsKey(player.getUniqueId()); }
    public static boolean opponents(Player a, Player b) {
        Match match = matches.get(a.getUniqueId());
        return match != null && match.opponent(a.getUniqueId()).equals(b.getUniqueId());
    }
    private static boolean current(Match match) { return matches.get(match.first()) == match; }

    @EventHandler(ignoreCancelled = true)
    public void aoComando(PlayerCommandPreprocessEvent event) {
        if (!fighting(event.getPlayer())) return;
        event.setCancelled(true);
        event.getPlayer().sendMessage(Main.messages.getString("NoCommandsInGlad", "&cYou cannot use commands during Gladiator.").replace('&','§'));
    }

    @EventHandler(ignoreCancelled = true)
    public void OnGladiatorKit(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND || !(event.getRightClicked() instanceof Player target)
                || !Habilidade.is(player, "Gladiator")
                || player.getInventory().getItemInMainHand().getType() != Material.IRON_BARS) return;
        event.setCancelled(true);
        // Dynamic block mutation is not yet safe across Folia regions.
        if (Main.getFolia().isFolia()) {
            player.sendMessage("§cGladiator arenas are currently supported on Paper only.");
            return;
        }
        if (player.equals(target) || !player.getWorld().equals(target.getWorld())
                || !Join.game.contains(player.getName()) || !Join.game.contains(target.getName())
                || !Habilidade.ContainsAbility(target) || target.hasMetadata("NPC")
                || target.isDead() || X1.participating(player) || X1.participating(target)
                || Sumo.participating(player) || Sumo.participating(target)
                || Join.isLeaving(player) || Join.isLeaving(target)) return;
        if (fighting(player) || fighting(target)) {
            player.sendMessage(Main.messages.getString("AlreadyInGlad", "&cA player is already fighting.").replace('&','§'));
            return;
        }
        if (API.isInRegion(player) || API.isInRegion(target)) {
            player.sendMessage("§cLeave the protected zone to use this kit.");
            return;
        }
        if (Cooldown.add(player)) { API.MensagemCooldown(player); return; }
        World world = player.getWorld();
        int y = player.getLocation().getBlockY() + ThreadLocalRandom.current().nextInt(30, 130);
        if (y - 1 < world.getMinHeight() || y + 4 >= world.getMaxHeight()) {
            player.sendMessage("§cThere is not enough space to create an arena.");
            return;
        }
        Location origin = new Location(world, player.getLocation().getBlockX(), y, player.getLocation().getBlockZ());
        Set<Location> shell = new HashSet<>();
        for (int x = -8; x <= 8; x++) for (int z = -8; z <= 8; z++) for (int dy = -1; dy <= 4; dy++) {
            Location at = origin.clone().add(x, dy, z);
            if (!at.getBlock().isEmpty() || ownedBlocks.contains(at)) {
                player.sendMessage(Main.messages.getString("NoGladCreateArena", "&cThere is no clear space for the arena.").replace('&','§'));
                return;
            }
            if (dy == -1 || dy == 4 || Math.abs(x) == 8 || Math.abs(z) == 8) shell.add(at);
        }
        Match match = new Match(player.getUniqueId(), target.getUniqueId(), player.getName(), target.getName(),
            player.getLocation().clone(), target.getLocation().clone(), origin, Set.copyOf(shell));
        matches.put(match.first(), match); matches.put(match.second(), match);
        lutando.put(match.firstName(),match.secondName()); lutando.put(match.secondName(),match.firstName());
        gladgladiator.add(match.firstName()); gladgladiator.add(match.secondName());
        try {
            for (Location at : shell) {
                ownedBlocks.add(at);
                at.getBlock().setType(Material.GLASS, false);
            }
            Location a = origin.clone().add(-5,0,-5); a.setYaw(-75);
            Location b = origin.clone().add(6,0,6); b.setYaw(75);
            if (!player.teleport(a) || !target.teleport(b)) {
                finish(match, null, true);
                return;
            }
            for (Player p : new Player[]{player,target}) {
                p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,110,5));
                p.sendMessage("§7Gladiator started. You have five seconds of resistance.");
            }
            Main.getFolia().getScheduler().runAtEntityLater(player, () -> {
                if (!current(match)) return;
                for (UUID id : new UUID[]{match.first(),match.second()}) {
                    Player p = Bukkit.getPlayer(id);
                    if (p != null && p.isOnline()) p.addPotionEffect(new PotionEffect(PotionEffectType.WITHER,2400,3));
                }
            }, 2400L);
            Main.getFolia().getScheduler().runAtEntityLater(player, () -> {
                if (!current(match)) return;
                finish(match,null,true);
                for (UUID id : new UUID[]{match.first(),match.second()}) {
                    Player p = Bukkit.getPlayer(id);
                    if (p != null) p.sendMessage(Main.messages.getString("GladNoWinner","&7Match ended without a winner.").replace('&','§'));
                }
            }, 4800L);
        } catch (RuntimeException ex) {
            finish(match,null,true);
            Main.getInstance().getLogger().log(java.util.logging.Level.WARNING,"Gladiator creation failed",ex);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onTeleportENDER(PlayerTeleportEvent event) {
        if (event.getCause() == PlayerTeleportEvent.TeleportCause.ENDER_PEARL && fighting(event.getPlayer())) event.setCancelled(true);
    }
    @EventHandler
    public void onPlayerInteractGlad(PlayerInteractEvent event) {
        if (Habilidade.is(event.getPlayer(),"Gladiator")
            && event.getPlayer().getInventory().getItemInMainHand().getType()==Material.IRON_BARS) event.setCancelled(true);
    }
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (ownedBlocks.contains(event.getBlock().getLocation())) event.setCancelled(true);
    }
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        for (Match match : matches.values()) if (match.inside(event.getBlock().getLocation())) {
            event.setCancelled(true); return;
        }
    }
    @EventHandler(ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) { event.blockList().removeIf(b -> ownedBlocks.contains(b.getLocation())); }
    @EventHandler(ignoreCancelled = true)
    public void onExplode(BlockExplodeEvent event) { event.blockList().removeIf(b -> ownedBlocks.contains(b.getLocation())); }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerLeftt(PlayerQuitEvent event) { cancelForReset(event.getPlayer()); }
    @EventHandler(priority = EventPriority.LOWEST)
    public void onDeathGladiator(PlayerDeathEvent event) { cancelForReset(event.getEntity()); }

    public static void cancelForReset(Player player) {
        Match match = matches.get(player.getUniqueId());
        if (match != null) finish(match,player.getUniqueId(),true);
    }
    public void removeGlad(Player player) { cancelForReset(player); }

    private static void finish(Match match, UUID excluded, boolean teleport) {
        if (!matches.remove(match.first(),match)) return;
        matches.remove(match.second(),match);
        lutando.remove(match.firstName()); lutando.remove(match.secondName());
        gladgladiator.remove(match.firstName()); gladgladiator.remove(match.secondName());
        for (UUID id : new UUID[]{match.first(),match.second()}) {
            Player player = Bukkit.getPlayer(id);
            if (player == null) continue;
            player.removePotionEffect(PotionEffectType.WITHER);
            if (teleport && !id.equals(excluded) && player.isOnline() && !player.isDead()) {
                player.teleport(match.returnLocation(id));
                if (Main.kits.getBoolean("GladiatorHasCooldown") && Habilidade.is(player,"Gladiator"))
                    Cooldown.add(player, Main.kits.getInt("GladiatorCooldown"));
            }
        }
        for (Location at : match.shell()) {
            if (ownedBlocks.remove(at) && at.getBlock().getType() == Material.GLASS) at.getBlock().setType(Material.AIR,false);
        }
    }
    public static void shutdown() {
        for (Match match : new HashSet<>(matches.values())) finish(match,null,false);
        ownedBlocks.clear();
    }
}
