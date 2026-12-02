package me.RafaelAulerDeMeloAraujo.session;

import java.io.IOException;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import me.RafaelAulerDeMeloAraujo.main.Main;

public final class ReturnLocations {
    private ReturnLocations() {}
    private static ReturnLocationStore store() {
        return new ReturnLocationStore(Main.getInstance().getDataFolder().toPath().resolve("pending-returns"));
    }

    public static void save(UUID player, Location location) throws IOException {
        if (location == null || location.getWorld() == null) throw new IOException("Return world unavailable");
        store().save(player, new ReturnLocationStore.Destination(location.getWorld().getUID(),
            location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch()));
    }

    public static Location load(UUID player) throws IOException {
        var destination = store().load(player);
        if (destination.isEmpty()) return null;
        var d = destination.get();
        var world = Bukkit.getWorld(d.world());
        if (world == null) throw new IOException("Return world is not loaded: " + d.world());
        return new Location(world, d.x(), d.y(), d.z(), d.yaw(), d.pitch());
    }

    public static void delete(UUID player) throws IOException { store().delete(player); }
}
