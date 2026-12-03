import java.util.UUID;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import me.RafaelAulerDeMeloAraujo.Listeners.Protection;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.*;
import me.RafaelAulerDeMeloAraujo.X1.X1;
import me.RafaelAulerDeMeloAraujo.X1.Sumo;
import me.RafaelAulerDeMeloAraujo.main.Main;
import net.wavemc.core.util.WaveCooldownAPI;
import cooldown1.CooldownStartEvent;
import cooldown1.CooldownFinishEvent;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CombatProtectionTest {
    Player a,b;
    Main main;
    YamlConfiguration config;
    @BeforeEach void setup() {
        a=mock(Player.class); b=mock(Player.class);
        when(a.getName()).thenReturn("Alice"); when(b.getName()).thenReturn("Bob");
        when(a.getUniqueId()).thenReturn(UUID.randomUUID());
        when(b.getUniqueId()).thenReturn(UUID.randomUUID());
        main=mock(Main.class); config=new YamlConfiguration();
        when(main.getConfig()).thenReturn(config);
    }
    @AfterEach void reset() {
        Join.game.remove("Alice"); Join.game.remove("Bob");
        Habilidade.clearAll(); Cooldown.clearAll();
        X1.inx1.remove(a); Sumo.insumo.remove(a);
    }
    private EntityDamageByEntityEvent hit(Entity attacker,Entity victim) {
        var event=mock(EntityDamageByEntityEvent.class);
        when(event.getDamager()).thenReturn(attacker);
        when(event.getEntity()).thenReturn(victim);
        return event;
    }
    @Test void spawnProtectionAndProjectileShooter() {
        try(MockedStatic<Main> plugin=mockStatic(Main.class)) {
            plugin.when(Main::getInstance).thenReturn(main);
            Protection protection=new Protection();
            var outside=hit(a,b); protection.onEntityDamageByEntity(outside);
            verify(outside,never()).setCancelled(true);
            Join.game.add("Alice");
            var mixed=hit(a,b); protection.onEntityDamageByEntity(mixed);
            verify(mixed).setCancelled(true);
            Join.game.add("Bob");
            var noKit=hit(a,b); protection.onEntityDamageByEntity(noKit);
            verify(noKit).setCancelled(true);
            Habilidade.setAbility(a,"Thor"); Habilidade.setAbility(b,"Ninja");
            var both=hit(a,b); protection.onEntityDamageByEntity(both);
            verify(both,never()).setCancelled(true);
            Projectile arrow=mock(Projectile.class);
            when(arrow.getShooter()).thenReturn(a);
            Join.game.remove("Bob");
            var ranged=hit(arrow,b); protection.onEntityDamageByEntity(ranged);
            verify(ranged).setCancelled(true);
            config.set("DisableKPSpawnProtection",true);
            var disabled=hit(a,b); protection.onEntityDamageByEntity(disabled);
            verify(disabled,never()).setCancelled(true);
            when(a.hasMetadata("NPC")).thenReturn(true);
            var npc=hit(a,b); protection.onEntityDamageByEntity(npc);
            verify(npc,never()).setCancelled(true);
            var nonPlayer=hit(a,mock(Entity.class)); protection.onEntityDamageByEntity(nonPlayer);
            verify(nonPlayer,never()).setCancelled(true);
        }
    }
    @Test void duelIsolationOverridesSpawnSetting() {
        config.set("DisableKPSpawnProtection",true);
        try(MockedStatic<Main> plugin=mockStatic(Main.class)) {
            plugin.when(Main::getInstance).thenReturn(main);
            Protection protection=new Protection();
            X1.inx1.add(a);
            var countdown=hit(a,b); protection.onEntityDamageByEntity(countdown);
            verify(countdown).setCancelled(true);
            X1.inx1.remove(a);
            Sumo.insumo.add(a);
            var sumo=hit(b,a); protection.onEntityDamageByEntity(sumo);
            verify(sumo).setCancelled(true);
        }
    }
    @Test void cooldownLifecycleAndEventPayload() {
        Cooldown.add(a,30); assertTrue(Cooldown.add(a));
        assertFalse(Cooldown.add(b));
        assertTrue(Cooldown.cooldown(a)>0);
        Cooldown.pruneExpired(); Cooldown.remove(a);
        assertFalse(Cooldown.add(a));
        Cooldown.add(a,10); Cooldown.clearAll(); assertFalse(Cooldown.add(a));
        WaveCooldownAPI api=mock(WaveCooldownAPI.class);
        var start=new CooldownStartEvent(a,api);
        assertSame(a,start.getPlayer()); assertSame(api,start.getCooldown());
        assertFalse(start.isCancelled()); start.setCancelled(true); assertTrue(start.isCancelled());
        start.setCancelled(false); assertFalse(start.isCancelled());
        assertSame(CooldownStartEvent.getHandlerList(),start.getHandlers());
        var finish=new CooldownFinishEvent(b,api);
        assertSame(b,finish.getPlayer()); assertSame(api,finish.getCooldown());
        assertSame(CooldownFinishEvent.getHandlerList(),finish.getHandlers());
    }
}
