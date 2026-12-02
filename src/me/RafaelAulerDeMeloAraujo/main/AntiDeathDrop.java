package me.RafaelAulerDeMeloAraujo.main;


import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

import me.RafaelAulerDeMeloAraujo.SpecialAbility.Join;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.NewKitMenu;
import net.wavemc.core.bukkit.WaveBukkit;
import net.wavemc.core.bukkit.account.WavePlayer;



public class AntiDeathDrop
  implements Listener
{
  private Main main;
  
  public AntiDeathDrop(Main main)
  {
    this.main = main;
  }
  
  @EventHandler
  public void onDeath(PlayerRespawnEvent e)
  {
    if (((e.getPlayer() instanceof Player)) && ((e.getPlayer().getKiller() instanceof Player)))
    {
      Player p = e.getPlayer();
      if (Join.game.contains(p.getName()))
      {
     
      if ((this.main.getConfig().getString("RespawnSound").equalsIgnoreCase("true")) && (Join.game.contains(p.getName()))) {
	        NewKitMenu.playSound(e.getPlayer(), this.main.getConfig().getString("Sound.Respawn"), 1.0F, 1.0F);
      }
      }}
    }
  
  @EventHandler
  public void onDeatht(PlayerDeathEvent event)
  {
	  Player p = event.getEntity();
	  if (Join.game.contains(p.getName()))
      {
		  List<ItemStack> drops = event.getDrops();
		  
		  





      ListIterator<ItemStack> litr = drops.listIterator();

      while(litr.hasNext()){

          ItemStack stack = litr.next();


          if (!stack.equals(new ItemStack(Material.MUSHROOM_STEW))) {

              litr.remove();

          }
      }
      }
			  }

  
	@EventHandler
	public void Drop(ItemDespawnEvent e) {
		
		Main.getFolia().getScheduler().runAtEntityLater(
			    e.getEntity(),
			    () -> {

			        World w = Bukkit.getServer().getWorld(
			            Main.plugin.getConfig().getString("Spawn.World")
			        );

			        if (e.getEntity().getWorld().equals(w)
			                && Main.getInstace().getConfig()
			                .getString("ClearItemsOnGround")
			                .equalsIgnoreCase("true")) {

			            e.getEntity().remove();

			            e.getEntity().getWorld().playEffect(
			                e.getEntity().getLocation(),
			                Effect.SMOKE,
			                2
			            );
			        }

			    },
			    20L * this.main.getConfig().getInt("ClearInterval")
			);
	}
		          
	


	private static net.wavemc.core.bukkit.account.provider.PlayerPvP stats(Player player) {
        if (player == null) return null;
        WavePlayer account = WaveBukkit.getPlayerManager().getPlayer(player.getName());
        return account == null ? null : account.getPvp();
    }

    private static net.wavemc.core.bukkit.account.provider.PlayerPvP stats(UUID uuid) {
        if (uuid == null) return null;
        WavePlayer account = WaveBukkit.getPlayerManager().getPlayers().stream()
            .filter(java.util.Objects::nonNull)
            .filter(p -> uuid.equals(p.getUuid())).findFirst().orElse(null);
        return account == null ? null : account.getPvp();
    }

    public static int GetKills(UUID uuid) {
        var data = stats(uuid);
        return data == null ? 0 : data.getKills();
    }

    public static int GetDeaths(UUID uuid) {
        var data = stats(uuid);
        return data == null ? 0 : data.getDeaths();
    }

    public static int GetSumoK(Player player) {
        var data = stats(player);
        return data == null ? 0 : data.getWinssumo();
    }

    public static int GetSumoD(Player player) {
        var data = stats(player);
        return data == null ? 0 : data.getDeathssumo();
    }

    public static int GetSumoWin(Player player) {
        var data = stats(player);
        return data == null ? 0 : data.getWinstreaksumo();
    }

    public static int GetX1K(Player player) {
        var data = stats(player);
        return data == null ? 0 : data.getWinsx1();
    }

    public static int GetX1D(Player player) {
        var data = stats(player);
        return data == null ? 0 : data.getDeathsx1();
    }

    public static int GetX1W(Player player) {
        var data = stats(player);
        return data == null ? 0 : data.getWinstreakx1();
    }
}
