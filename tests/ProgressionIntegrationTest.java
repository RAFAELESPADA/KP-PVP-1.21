import java.util.List;
import java.util.UUID;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import me.RafaelAulerDeMeloAraujo.Coins.XP;
import me.RafaelAulerDeMeloAraujo.ScoreboardManager.Level;
import me.RafaelAulerDeMeloAraujo.main.Main;
import net.wavemc.core.bukkit.WaveBukkit;
import net.wavemc.core.bukkit.account.WavePlayer;
import net.wavemc.core.bukkit.account.WavePlayerManager;
import net.wavemc.core.bukkit.account.provider.PlayerPvP;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProgressionIntegrationTest {
    @Test void xpBoundariesAndLevelPrefix() {
        UUID id=UUID.randomUUID();
        Player p=mock(Player.class);
        when(p.getName()).thenReturn("Alice"); when(p.getUniqueId()).thenReturn(id);
        WavePlayerManager manager=mock(WavePlayerManager.class);
        WavePlayer account=mock(WavePlayer.class);
        PlayerPvP data=mock(PlayerPvP.class);
        when(manager.getPlayer("Alice")).thenReturn(account);
        when(manager.getPlayers()).thenReturn(List.of(account));
        when(account.getUuid()).thenReturn(id);
        when(account.getPvp()).thenReturn(data);
        var old=Main.customization;
        var config=new YamlConfiguration();
        config.set("XP-Required-To-LevelUP",600);
        config.set("MinimiumAmountOfXP",5);
        config.set("Levels.Levels.2.Prefix","&a[%level%]");
        Main.customization=config;
        try(MockedStatic<WaveBukkit> core=mockStatic(WaveBukkit.class)) {
            core.when(WaveBukkit::getPlayerManager).thenReturn(manager);
            assertEquals(0,XP.getXP(null));
            assertEquals(0,XP.getXP(UUID.randomUUID()));
            when(data.getXp()).thenReturn(1200);
            assertEquals(1200,XP.getXP(id));
            assertEquals(2,Level.getLevel(id).intValue());
            assertEquals(600,Level.getXPToLevelUp(id));
            assertEquals("§a[2]",Level.getPlayerLevelPrefix(p));
            XP.addXP(p,10); verify(data).setXp(1210);
            XP.removeXP(p,200); verify(data).setXp(1000);
            XP.removeXP(p,1200); verify(data).setXp(5);
            XP.setXP(p,-3); verify(data).setXp(0);
            XP.addXP(p,-1); XP.removeXP(p,0);
            XP.addXP(null,1); XP.setXP(null,1); XP.removeXP(null,1);
            when(data.getXp()).thenReturn(Integer.MAX_VALUE);
            XP.addXP(p,1); verify(data).setXp(Integer.MAX_VALUE);
            when(data.getXp()).thenReturn(-1);
            assertEquals(0,XP.getXP(id));
            assertEquals("§7[0]",Level.getPlayerLevelPrefix(p));
            when(account.getPvp()).thenReturn(null);
            assertEquals(0,XP.getXP(id));
            XP.addXP(p,1); XP.removeXP(p,1); XP.setXP(p,1);
        } finally { Main.customization=old; }
    }
}
