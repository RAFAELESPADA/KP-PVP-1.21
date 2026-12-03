package me.RafaelAulerDeMeloAraujo.Listeners;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;

public final class UpdateUtil {
    public enum UpdateState { DISABLED, OUT_OF_DATE, UP_TO_DATE, UNAVAILABLE }

    private final JavaPlugin plugin;
    private final boolean enabled;
    private final ConnectionFactory connections;

    @FunctionalInterface
    public interface ConnectionFactory {
        URLConnection open() throws java.io.IOException;
    }
    private volatile double newVersion;

    public UpdateUtil(JavaPlugin plugin, boolean enabled) {
        this(plugin, enabled, () -> URI.create(
            "https://api.spigotmc.org/legacy/update.php?resource=50969").toURL().openConnection());
    }

    public UpdateUtil(JavaPlugin plugin, boolean enabled, ConnectionFactory connections) {
        this.plugin = java.util.Objects.requireNonNull(plugin);
        this.enabled = enabled;
        this.connections = java.util.Objects.requireNonNull(connections);
    }

    public UpdateState check() {
        if (!enabled) {
            return UpdateState.DISABLED;
        }
        try {
            URLConnection connection = connections.open();
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                int remote = BuildVersion.parse(reader.readLine());
                int installed = BuildVersion.parse(plugin.getDescription().getVersion());
                newVersion = remote;
                return installed < remote ? UpdateState.OUT_OF_DATE : UpdateState.UP_TO_DATE;
            }
        } catch (Exception ex) {
            plugin.getLogger().log(Level.FINE, "Update check unavailable", ex);
            return UpdateState.UNAVAILABLE;
        }
    }

    public double getNewVersion() {
        return newVersion;
    }
}
