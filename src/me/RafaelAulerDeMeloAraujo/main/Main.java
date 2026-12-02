package me.RafaelAulerDeMeloAraujo.main;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;

import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.command.ConsoleCommandSender;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;


import cooldown1.UpdateScheduler;
import cooldown1.UpdateScheduler2;
import eu.decentsoftware.holograms.api.DHAPI;
import eu.decentsoftware.holograms.api.holograms.Hologram;
import me.RafaelAulerDeMeloAraujo.BStatsSystem.Metrics;
import me.RafaelAulerDeMeloAraujo.Coins.Coins;
import me.RafaelAulerDeMeloAraujo.Coins.CoinsCommand;
import me.RafaelAulerDeMeloAraujo.Coins.PayCoins;
import me.RafaelAulerDeMeloAraujo.Coins.RemoveCoins;
import me.RafaelAulerDeMeloAraujo.Discord.StatsCommand;
import me.RafaelAulerDeMeloAraujo.Listeners.AirmanFly;
import me.RafaelAulerDeMeloAraujo.Listeners.ArrowMessage;
import me.RafaelAulerDeMeloAraujo.Listeners.CombatLog;
import me.RafaelAulerDeMeloAraujo.Listeners.CommandsSounds;
import me.RafaelAulerDeMeloAraujo.Listeners.ConfigUtils;
import me.RafaelAulerDeMeloAraujo.Listeners.CrateInventory;
import me.RafaelAulerDeMeloAraujo.Listeners.Fisherman;
import me.RafaelAulerDeMeloAraujo.Listeners.JoinSign;
import me.RafaelAulerDeMeloAraujo.Listeners.LeaveSign;
import me.RafaelAulerDeMeloAraujo.Listeners.MilkMan;
import me.RafaelAulerDeMeloAraujo.Listeners.NoDrops;
import me.RafaelAulerDeMeloAraujo.Listeners.NoExplosion;
import me.RafaelAulerDeMeloAraujo.Listeners.PlaceEvent;
import me.RafaelAulerDeMeloAraujo.Listeners.Protection;
import me.RafaelAulerDeMeloAraujo.Listeners.Soup;
import me.RafaelAulerDeMeloAraujo.Listeners.SoupSign;
import me.RafaelAulerDeMeloAraujo.Listeners.StatusGUI;
import me.RafaelAulerDeMeloAraujo.Listeners.Switcher;
import me.RafaelAulerDeMeloAraujo.Listeners.ThrowTnt;
import me.RafaelAulerDeMeloAraujo.Listeners.TrainingArea;
import me.RafaelAulerDeMeloAraujo.Listeners.UpdateUtil;
import me.RafaelAulerDeMeloAraujo.Listeners.WallClamber;
import me.RafaelAulerDeMeloAraujo.PluginHooks.PlaceHolderAPIHook;


import me.RafaelAulerDeMeloAraujo.ScoreboardManager.Streak;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.API;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Anchor;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.AntiStomper;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Basic;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.BerserkerKit;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Camel;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.ConfuserHability;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Cooldown;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Creeper;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.CreeperK;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Critical;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Crusher;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Deshfire;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.DesifireCMD;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Dublejump;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Fireman;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.FiremanCMD;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Ghast;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.GhastKIT;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.GladCMD;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Gladiator;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Habilidade;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.HedgeHof;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.HedgeHog;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Join;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Kangaroo;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.MilkManCMD;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Monk;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.MonkCMD;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Naruto;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.NewKitMenu;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Ninja;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Phantom;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.PhantomCMD;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Poseidon;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Poseidonkit;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Resouper;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.ResouperCMD;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Ryu;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Shielder;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Snail;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Sonic;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Sponge;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Stomper;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.StomperKITCOMMAND;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Tamer;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Thor;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.ThorKITCOMMAND;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.TimeLord;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.TimelordCMD;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Vampire;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.Viper;
import me.RafaelAulerDeMeloAraujo.Warps.SettingsManager;
import me.RafaelAulerDeMeloAraujo.X1.SetSumo;
import me.RafaelAulerDeMeloAraujo.X1.SetX1;
import me.RafaelAulerDeMeloAraujo.X1.Sumo;
import me.RafaelAulerDeMeloAraujo.X1.X1;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData;
import net.folialib.FoliaLib;
import net.wavemc.core.bukkit.WaveBukkit;
import us.ajg0702.leaderboards.LeaderboardPlugin;


public class Main
  extends JavaPlugin
  implements Listener
{
  public static String pluginName = "KP-PVP";
  
  
  public static Main getInstance()
  {
    return instance;
  }
  
  public static Main getInstace()
  {
    return instance;
  }
private static Hologram topPlayersHd;
  private Server server = Bukkit.getServer();
  public static final String instance2 = null;
  public static Object instancs;
  public static Logger log;
  public static File customizationf = new File("plugins/KP-PVP", "settings.yml");
  public YamlConfiguration cf;
  public static File messagesf = new File("plugins/KP-PVP", "messages.yml");
            public static File kitsf = new File("plugins/KP-PVP", "kits.yml");
  public static Plugin plugin;
  public static Main instance;
  private static ConfigUtils cH;
private TrainingArea trainingArea;
private Shop shopService;
private static FoliaLib foliaLib;
private static volatile JDA jda;
  public static File file_x1 = new File("plugins/KP-PVP", "1v1.yml");
  SettingsManager settings = SettingsManager.getInstance();
  public static Main getPlugin()
  {
    return instance;
  }
  
    @Override
    public void onEnable()
  {

    instance = this;
    plugin = this;
foliaLib = new FoliaLib(this);
    saveDefaultConfig();
	ConsoleCommandSender cmd = Bukkit.getConsoleSender();
	if (!Coins.setupPermissions()) {
		cmd.sendMessage("KP-PVP - Disabled due to no Vault dependency found! KP-PVP VERSION" + getDescription().getVersion());
        cmd.sendMessage("Install vault to KP-PVP work!");
        getServer().getPluginManager().disablePlugin(this);
        return;
    }
	if (!Coins.setupEconomy()) {
		cmd.sendMessage("KP-PVP - Disabled due to no Vault dependency found! KP-PVP VERSION" + getDescription().getVersion());
        cmd.sendMessage("Install vault to KP-PVP work!");
        getServer().getPluginManager().disablePlugin(this);
        return;
    }
	if (Main.getFolia().isFolia()) {
		cmd.sendMessage("KP-PVP - ENABLED FOLIA SUPPORT. KP-PVP VERSION: " + getDescription().getVersion());
        cmd.sendMessage("FOLIA SUPPORT IS EXPERIMENTAL.");
	}
	if (!Bukkit.getPluginManager().isPluginEnabled("KPCore")) {
		 Bukkit.getConsoleSender().sendMessage("KPCORE is not installed! It is required for MYSQL SUPPORT (MANDATORY)");
		 Bukkit.getConsoleSender().sendMessage("Disabling KP-PVP");
		 getServer().getPluginManager().disablePlugin(this);
	        return;
	 }

	 
    getLogger().info("KP-PVP plugin is now enable [By zEnderX5_]");
    getLogger().info("Website: http://bit.ly/2kC345B");
int pluginId = 1955; // <-- Replace with the id of your plugin!
Metrics metrics = new Metrics(this, pluginId);
metrics.addCustomChart(new Metrics.DrilldownPie("serverAddress", () -> {
	Map<String, Map<String, Integer>> map = new HashMap<>();
	Map<String, Integer> entry = new HashMap<>();
	if (getConfig().getBoolean("SendIPAddressData")) entry.put(server.getIp(), 1);
	else entry.put("Hidden", 1);
	
	map.put("Port " + server.getPort(), entry);
	
	return map;
}));


if(Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null){
	/* 151 */       Bukkit.getConsoleSender().sendMessage("§e[KP-PVP] §aPlaceHolderAPI is found!");
	/* 151 */       Bukkit.getConsoleSender().sendMessage("§e[KP-PVP] §aHooking into it!");
    new PlaceHolderAPIHook(this).register();
	/* 151 */       Bukkit.getConsoleSender().sendMessage("§e[KP-PVP] §aPlaceHolderAPI has hooked sucefully!");
}
 


	

		

				
    this.pm = Bukkit.getPluginManager();
    
   

    
    cH = new ConfigUtils();
    
    File cf = new File(getDataFolder(), "config.yml");
    if (!cf.exists()) {
      saveResource("config.yml", false);
    }
    this.cf1 = new File(getDataFolder(), "config.yml");
    if (!file_x1.exists()) {
      saveResource("1v1.yml", false);
    }
    if (!customizationf.exists()) {
      saveResource("settings.yml", false);
    }
    if (!messagesf.exists()) {
      saveResource("messages.yml", false);
    }
    if (!kitsf.exists()) {
      saveResource("kits.yml", false);
    }
    try
    {
      cfg_x1.load(file_x1);
messages.load(messagesf);
kits.load(kitsf);

      customization.load(customizationf);
    }
    catch (IOException|InvalidConfigurationException e1)
    {
      System.out.println(e1.getMessage());
    }

ItemStack kits = new ItemStack(Material.BOOK);
ItemStack shop = new ItemStack(Material.EMERALD);
ItemStack ct = new ItemStack(Material.WOODEN_SWORD);
ItemStack V1 = new ItemStack(Material.BLAZE_ROD);
ItemStack warps = new ItemStack(Material.PAPER);
ItemStack nt = new ItemStack(Material.NAME_TAG);
ItemStack sair = new ItemStack(Material.RED_BED);
if (getConfig().get("KitsItem") == null) {
getConfig().set("KitsItem", kits);
getConfig().set("ShopItem", shop);
getConfig().set("ClickTestItem", ct);
getConfig().set("StatsItem", nt);
getConfig().set("1v1Item", V1);
getConfig().set("WarpItem", warps);
getConfig().set("LeaveItem", sair);
}


	
getFolia().getScheduler().runTimer(
	    task -> getServer().getPluginManager().callEvent(new ServerTimerEvent()),
	    1L,
	    1L
	);
	    
	    

    migrateLegacySounds();
    getConfig().options().copyDefaults(true);
    saveConfig();
    registerEvents();
Bukkit.getConsoleSender().sendMessage("§e[KP-PVP] §aSetupping warps");
settings.setup(this);
Bukkit.getConsoleSender().sendMessage("§e[KP-PVP] §aWarps Loaded");
registerCommands();
Bukkit.getConsoleSender().sendMessage("§e[KP-PVP] §aLoading top kills system");
loadTopPlayersHologram();
Bukkit.getConsoleSender().sendMessage("§e[KP-PVP] §aTopKills setupped sucessufully.");
Bukkit.getConsoleSender().sendMessage("§e[KP-PVP] §aStorage: " + WaveBukkit.storage.getName());
Bukkit.getConsoleSender().sendMessage("§e[KP-PVP] §chttps://www.spigotmc.org/resources/kp-pvp-the-ultimate-kitpvp-plugin.50969/");
Bukkit.getConsoleSender().sendMessage("§e[KP-PVP] §2Your version is: §e" + Main.getInstance().getDescription().getVersion());
getFolia().getScheduler().runTimer(task -> Cooldown.pruneExpired(), 1200L, 1200L);
startDiscordIntegration();
}

private void migrateLegacySounds() {
    migrateSound("Kit", "ITEM_PICKUP", "ENTITY_ITEM_PICKUP");
    migrateSound("ShopMenu", "CHEST_OPEN", "BLOCK_CHEST_OPEN");
    migrateSound("KitUse", "ENDERDRAGON_HIT", "ENTITY_ENDER_DRAGON_HURT");
    migrateSound("Soup", "EAT", "ENTITY_GENERIC_EAT");
    migrateSound("Fisherman", "ENDERMAN_TELEPORT", "ENTITY_ENDERMAN_TELEPORT");
    migrateSound("Spiderman", "SLIME_WALK", "ENTITY_SLIME_JUMP");
    migrateSound("Respawn", "LEVEL_UP", "ENTITY_PLAYER_LEVELUP");
    migrateSound("Join", "LEVEL_UP", "ENTITY_PLAYER_LEVELUP");
    migrateSound("KitMenu", "DOOR_CLOSE", "BLOCK_WOODEN_DOOR_CLOSE");
    migrateSound("SpongeUse", "ENDERMAN_TELEPORT", "ENTITY_ENDERMAN_TELEPORT");
    migrateSound("BowlDrop", "ITEM_PICKUP", "ENTITY_ITEM_PICKUP");
    migrateSound("ErrorMessage", "ARROW_HIT", "ENTITY_ARROW_HIT_PLAYER");
    migrateSound("ItemDespawn", "LAVA_POP", "BLOCK_LAVA_POP");
    migrateSound("SucefullMessage", "ORB_PICKUP", "ENTITY_EXPERIENCE_ORB_PICKUP");
    migrateSound("NoPermissionMessage", "WITHER_SHOOT", "ENTITY_WITHER_SHOOT");
    migrateSound("SwitcherShoot", "ENDERMAN_TELEPORT", "ENTITY_ENDERMAN_TELEPORT");
    migrateSound("Timelord", "WITHER_SPAWN", "ENTITY_WITHER_SPAWN");
    migrateSound("Stomper", "FIREWORK_BLAST", "ENTITY_FIREWORK_ROCKET_BLAST");
    migrateSound("NarutoAbility", "BLAZE_DEATH", "ENTITY_BLAZE_DEATH");
    migrateSound("CommandsSounds", "BURP", "UI_BUTTON_CLICK");
    migrateSound("ShopMenu-Click", "LEVEL_UP", "ENTITY_PLAYER_LEVELUP");
    migrateSound("Streak", "LEVEL_UP", "ENTITY_PLAYER_LEVELUP");
    migrateSound("Airman-Fly", "ENDERMAN_SCREAM", "ENTITY_ENDERMAN_SCREAM");
    migrateSound("DoubleJump-Ability", "FIREWORK_BLAST2", "ENTITY_FIREWORK_ROCKET_BLAST");
    migrateSound("StomperDamage", "ANVIL_LAND", "BLOCK_ANVIL_LAND");
    migrateSound("1v1", "CLICK", "UI_BUTTON_CLICK");
    migrateSound("ClickTest", "CLICK", "UI_BUTTON_CLICK");
    migrateSound("AnchorHit", "ANVIL_BREAK", "BLOCK_ANVIL_LAND");
    migrateSound("RyuAbility", "EXPLODE", "ENTITY_GENERIC_EXPLODE");
    migrateSound("Respawning", "CLICK", "UI_BUTTON_CLICK");
    migrateSound("RespawnSucess", "ORB_PICKUP", "ENTITY_EXPERIENCE_ORB_PICKUP");
}

private void migrateSound(String key, String legacy, String modern) {
    String path = "Sound." + key;
    String configured = getConfig().getString(path);
    if (configured == null || legacy.equalsIgnoreCase(configured)) {
        getConfig().set(path, modern);
    }
}
public static void handleTopPlayers(Location location) {
	Plugin lb = Bukkit.getPluginManager().getPlugin("ajLeaderboards");
	if (lb == null || !lb.isEnabled() || !(lb instanceof LeaderboardPlugin)) {
		Bukkit.getLogger().severe("AjLeaderBoards not found! TopKills will not work.");
		return;
	}
	Plugin dc = Bukkit.getPluginManager().getPlugin("DecentHolograms");
	if (dc == null || !dc.isEnabled()) {
		Bukkit.getLogger().severe("DecentHolograms not found! TopKills will not work.");
		return;
	}
	LeaderboardPlugin ajlb = (LeaderboardPlugin) lb;
	if (!ajlb.getCache().createBoard("kp-pvp_player_kills")) {
		Bukkit.getLogger().severe("[KP-PVP] TopKills Creation Failed. Aborting");
		return;
	}
		
		String header = "§e§lTop 15 players §a(KILLS)";	
			List<String> lines = Arrays.asList(header,
				"§61"  + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_1_alltime_name%" +
				" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_1_alltime_value%", "§62" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_2_alltime_name%" +
						" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_2_alltime_value%", "§63" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_3_alltime_name%" +
								" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_3_alltime_value%", "§64" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_4_alltime_name%" +
										" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_4_alltime_value%", "§65" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_5_alltime_name%" +
												" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_5_alltime_value%", "§66" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_6_alltime_name%" +
														" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_6_alltime_value%", "§67" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_7_alltime_name%" +
																" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_7_alltime_value%", "§68" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_8_alltime_name%" +
																		" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_8_alltime_value%", "§69" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_9_alltime_name%" +
																				" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_9_alltime_value%", "§610" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_10_alltime_name%" +
																						" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_10_alltime_value%", "§611" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_11_alltime_name%" +
																								" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_11_alltime_value%", "§612" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_12_alltime_name%" +
																										" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_12_alltime_value%", "§613" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_13_alltime_name%" +
																												" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_13_alltime_value%", "§614" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_14_alltime_name%" +
																														" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_14_alltime_value%", "§615" + "* " + "§e" + "%ajlb_lb_kp-pvp_player_kills_15_alltime_name%" +
																																" §fKills: §6" + "%ajlb_lb_kp-pvp_player_kills_15_alltime_value%");
		
		
			
		Hologram hologram = DHAPI.getHologram("topkills");
		if (hologram == null) {
			 Bukkit.getConsoleSender().sendMessage("[KP-PVP] Creating hologram...");
		 Hologram holo = DHAPI.createHologram("topkills", location, true, lines);
	 holo.updateAll();
		}
		for (Player p : Bukkit.getOnlinePlayers()) {
			if (p.hasPermission("ajleaderboards.dontupdate.kp-pvp_player_kills") && !Main.getInstance().getConfig().getBoolean("disable-negation-of-ajleaderboards-no-update-permission")) {
		        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + p.getName() + " permission set ajleaderboards.dontupdate.kp-pvp_player_kills false");
			}
		}
		
			DHAPI.updateHologram("topkills");
}

			

public TrainingArea getTrainingArea() {
    return trainingArea;
}	

public static void loadTopPlayersHologram() {
	Main.getFolia().getScheduler().runTimer(task -> {

	    if (Main.plugin.getConfig().getString("TOP.World") == null) {
	        return;
	    }

	    World w = Bukkit.getWorld(
	            Main.plugin.getConfig().getString("TOP.World"));

	    if (w == null) {
                return;
            }
            Location location = new Location(
	            w,
	            Main.plugin.getConfig().getDouble("TOP.X"),
	            Main.plugin.getConfig().getDouble("TOP.Y"),
	            Main.plugin.getConfig().getDouble("TOP.Z")
	    );

	    handleTopPlayers(location);

	}, 200L, 2400L);
}


  public ConfigUtils getConfigHandler()
  {
    return cH;
  }

  
  private void registerCommands()
  {
	trainingArea = new TrainingArea();
	getCommand("kpsoups").setExecutor(new KPSoup(this));
	getCommand("antistomper").setExecutor(new AntiStomper(this));
	getCommand("kmilkman").setExecutor(new MilkManCMD(this));
    getCommand("kitreload").setExecutor(new Reload(this));
    getCommand("givecoins").setExecutor(new 
		 me.RafaelAulerDeMeloAraujo.Coins.Commands());
getCommand("settopkills").setExecutor(new SetTopKills());
              getCommand("removecoins").setExecutor(new RemoveCoins());
              getCommand("coins").setExecutor(new CoinsCommand());
    getCommand("kitcredits").setExecutor(new KitCredits(this));
    getCommand("dev").setExecutor(new Dev(this));
    getCommand("ksc").setExecutor(new BSC());
         
    getCommand("kpstats").setExecutor(new Stats());
    getCommand("kphelp").setExecutor(new KITPVP());
    getCommand("adminmode").setExecutor(new AdminMode(this));
    getCommand("kpeditmode").setExecutor(new NoBreakEvent(trainingArea)); 

    this.pm.registerEvents(new NoBreakEvent(trainingArea), this);
    getCommand("kpvp").setExecutor(new Kits(this));
getCommand("khedgehog").setExecutor(new HedgeHof(this));
getCommand("updatetopkill").setExecutor(new UpdateTopKill());
    getCommand("freezer").setExecutor(new Kits(this));
    getCommand("basic").setExecutor(new Basic(this));
getCommand("kposeidon").setExecutor(new Poseidonkit(this));
getCommand("kcamel").setExecutor(new Camel(this));


Bukkit.getPluginManager().registerEvents(
        trainingArea, this
);

getCommand("training").setExecutor(trainingArea);

trainingArea.startAutomaticRestore();
getCommand("paycoins").setExecutor(new PayCoins());
    getCommand("airman").setExecutor(new Kits(this));
    getCommand("fisherman").setExecutor(new Kits(this));
    getCommand("archer").setExecutor(new Kits(this));
getCommand("kptpall").setExecutor(new KPTPALL());
    getCommand("tank").setExecutor(new Kits(this));
    getCommand("pyro").setExecutor(new Kits(this));
getCommand("kviking").setExecutor(new Kits(this));
getCommand("kp").setExecutor(new Join(this));
startUpdating();
    getCommand("kthor").setExecutor(new ThorKITCOMMAND(this));
getCommand("kvampire").setExecutor(new Vampire(this));
getCommand("kcreeper").setExecutor(new CreeperK(this));
getCommand("kberserker").setExecutor(new BerserkerKit(this));
getCommand("kpsetdeathspawn").setExecutor(new kpsetdeathspawn());
    getCommand("switcher").setExecutor(new Kits(this));
    getCommand("viper").setExecutor(new Viper(this));
getCommand("kconfuser").setExecutor(new ConfuserHability(this));
    getCommand("snail").setExecutor(new Snail(this));
getCommand("kpsetlevel").setExecutor(new KPSETLEVEL());
    getCommand("warper").setExecutor(new Kits(this));
getCommand("setsumo").setExecutor(new SetSumo());
    getCommand("jumper").setExecutor(new Kits(this));
    getCommand("wasp").setExecutor(new Kits(this));
    getCommand("cactus").setExecutor(new Kits(this));
getCommand("kshielder").setExecutor(new Shielder(this));
    getCommand("bomber").setExecutor(new Kits(this));

    getCommand("kcrusher").setExecutor(new Crusher(this));
    getCommand("spiderman").setExecutor(new Kits(this));
    getCommand("stats").setExecutor(new Stats());
    getCommand("kpstats").setExecutor(new KPStats());
    getCommand("kitmenu").setExecutor(new Menu(this));
    getCommand("kitpvp").setExecutor(new Join());
        getCommand("ktamer").setExecutor(new Tamer(this));
  getCommand("setarena").setExecutor(new SetArena());
    getCommand("kpkits").setExecutor(new Menu(this));
              getCommand("kpkickall").setExecutor(new KPKICK());
    getCommand("kpshop").setExecutor(shopService);
    getCommand("kploja").setExecutor(shopService);
    getCommand("shopmenu").setExecutor(shopService);
    getCommand("kpkitmenu").setExecutor(new NewKitMenu(this));
    getCommand("kitsc").setExecutor(new StaffChat(this));
    getCommand("kpkit").setExecutor(new Menu(this));
    getCommand("kpsetspawn").setExecutor(new kpsetspawn());
    getCommand("stomper").setExecutor(new StomperKITCOMMAND(this));
    getCommand("gladiator").setExecutor(new GladCMD(this));
    getCommand("deshfire").setExecutor(new DesifireCMD(this));
    getCommand("ninja").setExecutor(new Ninja(this));
getCommand("kmonk").setExecutor(new MonkCMD(this));
  getCommand("kanchor").setExecutor(new Anchor(this));

  getCommand("givekitunlocker").setExecutor(new GiveKitUnlocker());
    getCommand("kangaroo").setExecutor(new Kangaroo(this));
    getCommand("timelord").setExecutor(new TimelordCMD(this));
    getCommand("doublejump").setExecutor(new Dublejump(this));
getCommand("kresouper").setExecutor(new ResouperCMD(this));
    getCommand("kitclear").setExecutor(new Kits(this));
    getCommand("skit").setExecutor(new Skit());
              getCommand("kpkills").setExecutor(new Kills());
    getCommand("critical").setExecutor(new Critical(this));
getCommand("kryu").setExecutor(new Ryu(this));
    getCommand("kitpvp").setExecutor(new Join(this));
getCommand("kresouper").setExecutor(new ResouperCMD(this));
getCommand("kfireman").setExecutor(new FiremanCMD(this));
    getCommand("naruto").setExecutor(new Naruto(this));
getCommand("kphantom").setExecutor(new PhantomCMD(this));
getCommand("sonic").setExecutor(new Sonic());
getCommand("kpwarp").setExecutor(new Warp());

getCommand("kghast").setExecutor(new GhastKIT(this));
getCommand("kpsetwarp").setExecutor(new Warp());
this.pm.registerEvents(new ClickTest(), this);
    
    getCommand("set1v1").setExecutor(new SetX1());
UpdateUtil updateChecker = new UpdateUtil(this, getConfig().getBoolean("CheckUpdates", true));
getFolia().getScheduler().runAsync(task -> {
    switch (updateChecker.check()) {
        case OUT_OF_DATE -> getLogger().info("KP-PVP update available: BUILD-" + (int) updateChecker.getNewVersion());
        case UP_TO_DATE -> getLogger().info("KP-PVP is up to date.");
        default -> { }
    }
});
  }
  
private void startUpdating() {

	Main.getFolia().getScheduler().runTimer(
		    task -> new UpdateScheduler().run(),
		    20L,
		    20L
		);

		Main.getFolia().getScheduler().runTimer(
		    task -> new UpdateScheduler2().run(),
		    20L,
		    20L
		);
}
  private void registerEvents()
  {
	          this.pm.registerEvents(new ArrowMessage(), this);
	          this.pm.registerEvents(new Respawn(), this);
    this.pm.registerEvents(new ThrowTnt(this), this);
    this.pm.registerEvents(new Dublejump(this), this);
              this.pm.registerEvents(new Phantom(), this);
              this.pm.registerEvents(new Ryu(this), this);
              this.pm.registerEvents(new Camel(this), this);
              this.pm.registerEvents(new HedgeHog(), this);
              this.pm.registerEvents(new Poseidon(), this);
              this.pm.registerEvents(new WarpMenu(), this);
              this.pm.registerEvents(new Sumo(this), this);
              this.pm.registerEvents(new Ghast(), this);
              this.pm.registerEvents(new Tamer(this), this);
              this.pm.registerEvents(new Recraft(), this);
              this.pm.registerEvents(new Creeper(), this);
              this.pm.registerEvents(new CrateInventory(), this);
              this.pm.registerEvents(new Anchor(this), this);
              this.pm.registerEvents(new ConfuserHability(this), this);
    this.pm.registerEvents(new NewKitMenu(this), this);
    this.pm.registerEvents(new Sponge(this), this);
this.pm.registerEvents(new StatusGUI(), this);
    this.pm.registerEvents(new Naruto(this), this);
    this.pm.registerEvents(new Critical(this), this);
this.pm.registerEvents(new Resouper(), this);
this.pm.registerEvents(new Fireman(), this);
this.pm.registerEvents(new Monk(), this);
if (Main.getInstace().!getConfig().getBoolean("DisableCombatLog", false)) {
	this.pm.registerEvents(new CombatLog(), this);	
}
this.pm.registerEvents(new PlaceEvent(), this);
    this.pm.registerEvents(new BlockCommands(this), this);
    this.pm.registerEvents(new Menu(this), this);
    this.pm.registerEvents(new Fisherman(this), this);
    this.pm.registerEvents(new Switcher(), this);
              this.pm.registerEvents(new Vampire(this), this);
    this.pm.registerEvents(new Viper(this), this);
    this.pm.registerEvents(new SoupSign(), this);
this.pm.registerEvents(new Compass(), this);
    this.pm.registerEvents(new Deshfire(), this);
    this.pm.registerEvents(new Thor(this), this);
    this.pm.registerEvents(new Ninja(this), this);
    this.pm.registerEvents(new JoinSign(this), this);
    this.pm.registerEvents(new LeaveSign(this), this);
    this.pm.registerEvents(new Kangaroo(this), this);
    this.pm.registerEvents(new AdminMode(this), this);
this.pm.registerEvents(new Sonic(), this);
    this.pm.registerEvents(new TimeLord(this), this);
    this.pm.registerEvents(new Soup(this), this);
    this.pm.registerEvents(new NoDrops(this), this);
    this.pm.registerEvents(new NoHunger(), this);
    this.pm.registerEvents(new Gladiator(), this);
    this.pm.registerEvents(new Join(this), this);
    shopService = new Shop(this);
    this.pm.registerEvents(shopService, this);
    this.pm.registerEvents(new Stomper(this), this);
    this.pm.registerEvents(new Snail(this), this);
    this.pm.registerEvents(new X1(this), this);
    this.pm.registerEvents(new Streak(), this);
    this.pm.registerEvents(new NoExplosion(), this);
    this.pm.registerEvents(new MilkMan(), this);
    this.pm.registerEvents(new AntiDeathDrop(this), this);
    this.pm.registerEvents(new WallClamber(this), this);

this.pm.registerEvents(new Protection(), this);
    this.pm.registerEvents(new CommandsSounds(this), this);
    this.pm.registerEvents(new AirmanFly(this), this);

}
    
  @EventHandler
  public void playerKill(EntityDeathEvent evt)
  {
    File f = new File("plugins/KP-PVP/Stats/stats.yml");
    YamlConfiguration yamlFile = YamlConfiguration.loadConfiguration(f);
    if ((evt instanceof PlayerDeathEvent))
    {
      getLogger().info("Recognised player death");
      PlayerDeathEvent event = (PlayerDeathEvent)evt;
      Player dead = event.getEntity();
      Player killer = dead.getKiller();
      getLogger().info("Dead: " + dead.getDisplayName());
      if ((killer instanceof Player))
      {
        getLogger().info("Killer recognised as a player.");
        Player murderer = killer;
        getLogger().info("Killer: " + murderer.getName());
        
        int streak = yamlFile.getInt("players." + murderer.getName() + ".streak");
        
        int newStreak = streak + 1;
        yamlFile.set("players." + murderer.getName() + ".streak", Integer.valueOf(newStreak));
      }
      try
      {
        yamlFile.save(f);
      }
      catch (IOException e)
      {
        e.printStackTrace();
      }
      getLogger().info("Set and saved stats.");
    }
  }
  
  public static void Funcionou(Player p) {}
  
  public static void darEfeito(Player p, PotionEffectType tipo, int duracao, int level)
  {
    p.addPotionEffect(new PotionEffect(tipo, 20 * duracao, level));
  }
  
  public void save()
  {
    try
    {
      this.cf.save(this.cf1);
    }
    catch (IOException e)
    {
      e.printStackTrace();
    }
  }
  
  public static FileConfiguration cfg_x1 = YamlConfiguration.loadConfiguration(file_x1);
public static FileConfiguration messages = YamlConfiguration.loadConfiguration(messagesf);
public static FileConfiguration kits = YamlConfiguration.loadConfiguration(kitsf);
  public static FileConfiguration customization = YamlConfiguration.loadConfiguration(customizationf);
  private File cf1;
  FileConfiguration config;
  private PluginManager pm;
  
  public boolean IsOnKitPvP(String name)
  {
    return Join.game.contains(name);
  }

@Override
public void onDisable() {
    if (foliaLib != null && !foliaLib.isFolia()) {
        Gladiator.shutdown();
        X1.shutdown();
        Sumo.shutdown();
    }
    stopDiscordIntegration();
    Cooldown.clearAll();
    Habilidade.clearAll();
    TimeLord.clearAll();
    cooldown1.WaveCooldown2.map.clear();

    if (trainingArea != null) {
        try {
            trainingArea.restoreOnDisable();
        } catch (RuntimeException ex) {
            getLogger().log(java.util.logging.Level.WARNING, "Could not restore training area during shutdown", ex);
        }
    }

    if (foliaLib != null) {
        try {
            foliaLib.getScheduler().cancelAllTasks();
        } catch (RuntimeException ex) {
            getLogger().log(java.util.logging.Level.WARNING, "Could not cancel scheduled tasks", ex);
        }
    }

    if (getConfig().getBoolean("bungeemode")) {
        return;
    }

    // Paper supports synchronous player restoration during plugin disable.
    // Folia is experimental: do not mutate entities from the wrong region.
    if (foliaLib != null && foliaLib.isFolia()) {
        getLogger().warning("Folia: player restoration on disable is not supported; stop with no active KitPvP sessions.");
        return;
    }

    for (Player player : Bukkit.getOnlinePlayers()) {
        String name = player.getName();
        if (!Join.game.contains(name)) {
            continue;
        }
        try {
            Location destination = Join.saveworld.get(name);
            Join.clearKitPvPState(player);
            boolean returned = destination != null && destination.getWorld() != null && player.teleport(destination);
            Join.restoreSavedState(player, name);
            if (!returned && destination != null && destination.getWorld() != null) {
                try {
                    me.RafaelAulerDeMeloAraujo.session.ReturnLocations.save(player.getUniqueId(), destination);
                } catch (IOException ex) {
                    getLogger().log(java.util.logging.Level.WARNING, "Could not persist pending return for " + player.getUniqueId(), ex);
                }
            }
            Join.clearSavedState(name, false);
            player.sendMessage(ChatColor.RED + "KitPvP has been disabled.");
        } catch (RuntimeException ex) {
            getLogger().log(java.util.logging.Level.WARNING, "Could not restore player " + name, ex);
        }
    }
}

private void startDiscordIntegration() {
    if (!getConfig().getBoolean("DiscordIntegrationEnabled")) {
        return;
    }
    String token = System.getenv("KPPVP_DISCORD_TOKEN");
    if (token == null || token.isBlank()) {
        token = getConfig().getString("BOT-TOKEN");
    }
    if (token == null || token.isBlank() || "YOURTOKEN".equalsIgnoreCase(token.strip())) {
        getLogger().warning("Discord integration skipped: no bot token configured.");
        return;
    }
    try {
        jda = JDABuilder.createDefault(token.strip())
                .addEventListeners(new StatsCommand(), new net.dv8tion.jda.api.hooks.ListenerAdapter() {
                    @Override
                    public void onReady(net.dv8tion.jda.api.events.session.ReadyEvent event) {
                        if (!Main.this.isEnabled()) {
                            return;
                        }
                        event.getJDA().updateCommands().addCommands(
                            Commands.slash("kitpvp", "KP-PVP Discord Commands")
                                .addSubcommands(
                                    new SubcommandData("leaderboard", "Show best players by kills"),
                                    new SubcommandData("stats", "Show a player's KP-PVP stats")
                                        .addOption(OptionType.STRING, "jogador", "Player name", true),
                                    new SubcommandData("online", "Players online on the server")
                                )
                        ).queue(
                            success -> getLogger().info("Discord commands registered."),
                            failure -> getLogger().warning("Discord command registration failed: " + failure.getClass().getSimpleName())
                        );
                    }
                }).build();
    } catch (RuntimeException ex) {
        getLogger().warning("Discord integration skipped: " + ex.getClass().getSimpleName());
    }
}

private void stopDiscordIntegration() {
    JDA client = jda;
    jda = null;
    if (client != null) {
        try {
            client.shutdownNow();
        } catch (RuntimeException ex) {
            getLogger().warning("Discord shutdown failed: " + ex.getClass().getSimpleName());
        }
    }
}

public static FoliaLib getFolia() {
   return foliaLib;
}
public static JDA getJDA() {
	   return jda;
	}
public static String TAC(String s)
{
  return ChatColor.translateAlternateColorCodes('&', s);
}

}
	


