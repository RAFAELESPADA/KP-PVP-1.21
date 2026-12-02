package me.RafaelAulerDeMeloAraujo.Listeners;

import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.*;
import me.RafaelAulerDeMeloAraujo.X1.X1;
import me.RafaelAulerDeMeloAraujo.X1.Sumo;
import me.RafaelAulerDeMeloAraujo.main.Main;

public final class Protection implements Listener {
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player victim)) return;
        Player attacker = event.getDamager() instanceof Player direct ? direct
            : event.getDamager() instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter ? shooter : null;
        if (attacker == null || attacker.hasMetadata("NPC") || victim.hasMetadata("NPC")) return;
        if (X1.participating(victim) || X1.participating(attacker)) {
            if (!X1.canFight(attacker,victim)) event.setCancelled(true);
            return;
        }
        if (Sumo.participating(victim) || Sumo.participating(attacker)) {
            if (!Sumo.canFight(attacker,victim)) event.setCancelled(true);
            else event.setDamage(0);
            return;
        }
        if (Gladiator.fighting(victim) || Gladiator.fighting(attacker)) {
            if (!Gladiator.opponents(attacker,victim)) event.setCancelled(true);
            return;
        }
        if (Main.getInstance().getConfig().getBoolean("DisableKPSpawnProtection")) return;
        boolean insideA = Join.game.contains(attacker.getName());
        boolean insideB = Join.game.contains(victim.getName());
        if (insideA != insideB || (insideA && (!Habilidade.ContainsAbility(attacker) || !Habilidade.ContainsAbility(victim)))) {
            event.setCancelled(true);
        }
    }
}
