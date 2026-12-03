import java.util.*;
import java.nio.file.Path;
import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.command.*;
import org.bukkit.configuration.file.*;
import org.bukkit.entity.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.scoreboard.Scoreboard;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import me.RafaelAulerDeMeloAraujo.main.*;
import me.RafaelAulerDeMeloAraujo.Listeners.*;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.*;
import me.RafaelAulerDeMeloAraujo.session.ReturnLocations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameplayListenerRegressionTest {
    @TempDir Path dir;
    Main main, oldInstance; org.bukkit.plugin.Plugin oldPlugin;
    YamlConfiguration config; Player player; PlayerInventory inv; UUID id; World world;
    @BeforeEach void init(){
        oldInstance=Main.instance;oldPlugin=Main.plugin;config=new YamlConfiguration();
        main=mock(Main.class);when(main.getConfig()).thenReturn(config);when(main.getName()).thenReturn("KP-PVP");when(main.namespace()).thenReturn("kp-pvp");when(main.getDataFolder()).thenReturn(dir.toFile());when(main.getLogger()).thenReturn(java.util.logging.Logger.getLogger("gameplay-test"));
        Main.instance=main;Main.plugin=main;
        player=mock(Player.class);id=UUID.randomUUID();when(player.getUniqueId()).thenReturn(id);when(player.getName()).thenReturn("TestPlayer");
        inv=mock(PlayerInventory.class);when(player.getInventory()).thenReturn(inv);world=mock(World.class);when(world.getName()).thenReturn("arena");when(world.getUID()).thenReturn(UUID.randomUUID());when(player.getWorld()).thenReturn(world);
    }
    @AfterEach void cleanup(){Join.game.remove(player.getName());Join.clearSavedState(player.getName(),false);NoBreakEvent.embuild.remove(player);Main.instance=oldInstance;Main.plugin=oldPlugin;}
    @Test void blacklistWhitelistBypass(){
        var listener=new BlockCommands(main);var event=mock(PlayerCommandPreprocessEvent.class);when(event.getPlayer()).thenReturn(player);when(event.getMessage()).thenReturn("/minecraft:kill Target");config.set("EnableCommandBlockingInKitPvP",true);config.set("BLOCKED_COMMANDS",List.of("kill"));config.set("Prefix","&7");config.set("Message.BlockedCMD-OnKitPvP","&cBlocked");
        listener.onPlayerCommandPreprocess(event);verify(event,never()).setCancelled(true);Join.game.add(player.getName());
        when(player.isOp()).thenReturn(true);listener.onPlayerCommandPreprocess(event);when(player.isOp()).thenReturn(false);when(player.hasPermission("kitpvp.unblockedcmds")).thenReturn(true);listener.onPlayerCommandPreprocess(event);when(player.hasPermission("kitpvp.unblockedcmds")).thenReturn(false);when(player.hasPermission("kitpvp.*")).thenReturn(true);listener.onPlayerCommandPreprocess(event);when(player.hasPermission("kitpvp.*")).thenReturn(false);verify(event,never()).setCancelled(true);
        listener.onPlayerCommandPreprocess(event);verify(event).setCancelled(true);verify(player).closeInventory();verify(player).sendMessage("§7§cBlocked");
        when(event.getMessage()).thenReturn("/spawn");listener.onPlayerCommandPreprocess(event);verify(event,times(1)).setCancelled(true);
        config.set("EnableCommandBlockingInKitPvP",false);config.set("EnableOnlyCommandsAllowedInKitPvP",true);config.set("ALLOWED_COMMANDS",List.of("spawn"));listener.onPlayerCommandPreprocess(event);verify(event,times(1)).setCancelled(true);when(event.getMessage()).thenReturn("/tp");listener.onPlayerCommandPreprocess(event);verify(event,times(2)).setCancelled(true);when(event.isCancelled()).thenReturn(true);listener.onPlayerCommandPreprocess(event);verify(event,times(2)).setCancelled(true);
    }
    @Test void hungerOnlyWhenConfiguredAndPlaying(){
        var listener=new NoHunger();var event=mock(FoodLevelChangeEvent.class);when(event.getEntity()).thenReturn(player);config.set("DisableHungerOnKitPvP",true);listener.onFall(event);verify(event,never()).setCancelled(true);Join.game.add(player.getName());config.set("DisableHungerOnKitPvP",false);listener.onFall(event);verify(event,never()).setCancelled(true);config.set("DisableHungerOnKitPvP",true);listener.onFall(event);verify(event).setCancelled(true);when(event.isCancelled()).thenReturn(true);listener.onFall(event);when(event.isCancelled()).thenReturn(false);when(event.getEntity()).thenReturn(mock(HumanEntity.class));listener.onFall(event);verify(event,times(1)).setCancelled(true);
    }
    @Test void soupOnlyConsumesCorrectHandAndHealsToMax(){
        var event=mock(PlayerInteractEvent.class);var held=mock(ItemStack.class);var listener=new Soup(main);when(event.getPlayer()).thenReturn(player);when(event.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);when(event.getHand()).thenReturn(EquipmentSlot.OFF_HAND);when(event.getItem()).thenReturn(held);when(held.getType()).thenReturn(Material.MUSHROOM_STEW);when(held.getAmount()).thenReturn(1);when(inv.getItem(EquipmentSlot.OFF_HAND)).thenReturn(held);when(player.getHealth()).thenReturn(16.0);when(player.getMaxHealth()).thenReturn(20.0);config.set("KeepBowl",true);
        listener.UsarSopa(event);verify(player,never()).setHealth(anyDouble());Join.game.add(player.getName());
        try(var items=mockConstruction(ItemStack.class);var sound=mockStatic(NewKitMenu.class)){
            listener.UsarSopa(event);verify(event).setCancelled(true);verify(player).setHealth(20.0);verify(player).setFoodLevel(20);verify(inv).setItem(EquipmentSlot.OFF_HAND,items.constructed().getFirst());verify(inv,never()).setItem(eq(EquipmentSlot.HAND),any());
            config.set("KeepBowl",false);when(event.getHand()).thenReturn(EquipmentSlot.HAND);when(inv.getItem(EquipmentSlot.HAND)).thenReturn(held);when(player.getMaxHealth()).thenReturn(12.0);when(player.getHealth()).thenReturn(8.0);listener.UsarSopa(event);verify(player).setHealth(12.0);verify(inv).setItem(EquipmentSlot.HAND,null);
        }
    }
    @Test void stackedSoupPreservesRemainderAndDropsOverflow(){
        Join.game.add(player.getName());var event=mock(PlayerInteractEvent.class);var held=mock(ItemStack.class);var clone=mock(ItemStack.class);var bowl=mock(ItemStack.class);var loc=new Location(world,1,2,3);when(player.getLocation()).thenReturn(loc);when(event.getPlayer()).thenReturn(player);when(event.getAction()).thenReturn(Action.RIGHT_CLICK_BLOCK);when(event.getHand()).thenReturn(EquipmentSlot.HAND);when(event.getItem()).thenReturn(held);when(inv.getItem(EquipmentSlot.HAND)).thenReturn(held);when(held.getType()).thenReturn(Material.MUSHROOM_STEW);when(held.getAmount()).thenReturn(3);when(held.clone()).thenReturn(clone);when(player.getHealth()).thenReturn(5.0);when(player.getMaxHealth()).thenReturn(20.0);when(inv.addItem(any(ItemStack[].class))).thenReturn(new HashMap<>(Map.of(0,bowl)));config.set("KeepBowl",true);
        try(var items=mockConstruction(ItemStack.class);var sound=mockStatic(NewKitMenu.class)) {new Soup(main).UsarSopa(event);verify(player).setHealth(12.0);verify(clone).setAmount(2);verify(inv).setItem(EquipmentSlot.HAND,clone);verify(world).dropItemNaturally(loc,bowl);}
    }
    @Test void soupIgnoresInvalidInteractions(){
        var event=mock(PlayerInteractEvent.class);var held=mock(ItemStack.class);when(event.getPlayer()).thenReturn(player);Join.game.add(player.getName());var listener=new Soup(main);
        when(event.getAction()).thenReturn(Action.LEFT_CLICK_AIR);listener.UsarSopa(event);when(event.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);listener.UsarSopa(event);when(event.getHand()).thenReturn(EquipmentSlot.HAND);listener.UsarSopa(event);when(event.getItem()).thenReturn(held);when(held.getType()).thenReturn(Material.STONE);listener.UsarSopa(event);when(held.getType()).thenReturn(Material.MUSHROOM_STEW);listener.UsarSopa(event);when(inv.getItem(EquipmentSlot.HAND)).thenReturn(held);listener.UsarSopa(event);when(held.getAmount()).thenReturn(1);when(player.getHealth()).thenReturn(20.0);when(player.getMaxHealth()).thenReturn(20.0);listener.UsarSopa(event);verify(event,never()).setCancelled(true);verify(player,never()).setHealth(anyDouble());
    }
    @Test void trainingBoundsPersistenceAndShutdownRestore() throws Exception {
        YamlConfiguration y=new YamlConfiguration();y.set("region.configured",true);y.set("region.world","arena");y.set("region.minX",-2);y.set("region.minY",10);y.set("region.minZ",-2);y.set("region.maxX",2);y.set("region.maxY",12);y.set("region.maxZ",2);y.set("blocks",List.of("0,10,0|minecraft:stone","bad-entry"));y.save(dir.resolve("treino.yml").toFile());
        var area=new TrainingArea();assertTrue(area.isInside(new Location(world,-2,10,2)));assertTrue(area.isInside(new Location(world,2,12,-2)));assertFalse(area.isInside(new Location(world,3,10,0)));assertFalse(area.isInside(new Location(world,0,13,0)));assertFalse(area.isInside(null));assertFalse(area.isInside(new Location(null,0,11,0)));
        var from=new Location(world,2,11,0);var outside=new Location(world,3,11,0,90,20);var move=mock(PlayerMoveEvent.class);when(move.getFrom()).thenReturn(from);when(move.getTo()).thenReturn(outside);area.onLeaveTrainingArea(move);verify(move).setTo(new Location(world,2,11,0,90,20));
        var block=mock(Block.class);var place=mock(BlockPlaceEvent.class);when(place.getPlayer()).thenReturn(player);when(place.getBlockPlaced()).thenReturn(block);when(block.getLocation()).thenReturn(outside);area.onBlockPlace(place);verify(place).setCancelled(true);when(block.getLocation()).thenReturn(from);var broken=mock(BlockBreakEvent.class);when(broken.getBlock()).thenReturn(block);when(broken.getPlayer()).thenReturn(player);area.onBlockBreak(broken);verify(broken).setDropItems(false);verify(broken).setExpToDrop(0);when(block.getLocation()).thenReturn(outside);area.onBlockBreak(broken);verify(broken).setCancelled(true);
        Server server=mock(Server.class);when(server.getName()).thenReturn("Paper");var data=mock(BlockData.class);when(world.getBlockAt(0,10,0)).thenReturn(block);try(var bukkit=mockStatic(Bukkit.class)){bukkit.when(()->Bukkit.getWorld("arena")).thenReturn(world);bukkit.when(Bukkit::getServer).thenReturn(server);bukkit.when(()->Bukkit.createBlockData("minecraft:stone")).thenReturn(data);area.restoreOnDisable();verify(block).setBlockData(data,false);}
    }
    @Test void buildProtectionAndEditOverride(){
        var listener=new NoBreakEvent(null);var location=new Location(world,0,0,0);var block=mock(Block.class);when(block.getLocation()).thenReturn(location);var place=mock(BlockPlaceEvent.class);when(place.getPlayer()).thenReturn(player);when(place.getBlockPlaced()).thenReturn(block);var broken=mock(BlockBreakEvent.class);when(broken.getPlayer()).thenReturn(player);when(broken.getBlock()).thenReturn(block);listener.onBlockPlace(place);verify(place,never()).setCancelled(true);Join.game.add(player.getName());listener.onBlockPlace(place);listener.onBlockBreak(broken);verify(place).setCancelled(true);verify(broken).setCancelled(true);NoBreakEvent.embuild.add(player);listener.onBlockPlace(place);listener.onBlockBreak(broken);verify(place,times(1)).setCancelled(true);verify(broken,times(1)).setCancelled(true);NoBreakEvent.embuild.remove(player);config.set("EnableBuildingOnKitPvP",true);listener.onBlockPlace(place);listener.onBlockBreak(broken);verify(place,times(1)).setCancelled(true);verify(broken,times(1)).setCancelled(true);
    }
    @Test void originalStateIsRestoredAndJournalCleared() throws Exception {
        var name=player.getName();ItemStack item=mock(ItemStack.class),copy=mock(ItemStack.class);when(item.clone()).thenReturn(copy);Join.saveinv.put(name,new ItemStack[]{item,null});Join.savearmor.put(name,new ItemStack[]{item});Join.savegamemode.put(name,GameMode.ADVENTURE);Join.savelevel.put(name,9);Join.savehunger.put(name,14);Join.saveair.put(name,100);Join.saveexp.put(name,0.5f);Join.savesaturation.put(name,3f);Join.saveexhaustion.put(name,2f);Scoreboard board=mock(Scoreboard.class);Join.savescore.put(name,board);Location origin=new Location(world,3,70,4,45,10);Join.saveworld.put(name,origin);Join.pendingReturnOnJoin.add(name);
        try(var api=mockStatic(API.class)){Join.restoreSavedState(player,name);verify(inv).setContents(new ItemStack[]{copy,null});verify(inv).setArmorContents(new ItemStack[]{copy});verify(player).setGameMode(GameMode.ADVENTURE);verify(player).setLevel(9);verify(player).setFoodLevel(14);verify(player).setRemainingAir(100);verify(player).setExp(0.5f);verify(player).setSaturation(3f);verify(player).setExhaustion(2f);verify(player).setScoreboard(board);verify(player).updateInventory();api.verify(()->API.tirarEfeitos(player));}
        Join.clearSavedState(name,true);assertFalse(Join.saveinv.containsKey(name));assertEquals(origin,Join.saveworld.get(name));assertTrue(Join.pendingReturnOnJoin.contains(name));Join.clearSavedState(name,false);assertFalse(Join.saveworld.containsKey(name));assertFalse(Join.pendingReturnOnJoin.contains(name));
        try(var bukkit=mockStatic(Bukkit.class)){UUID worldId=world.getUID();bukkit.when(()->Bukkit.getWorld(worldId)).thenReturn(world);ReturnLocations.save(id,origin);assertEquals(origin,ReturnLocations.load(id));ReturnLocations.delete(id);assertNull(ReturnLocations.load(id));}
    }
}
