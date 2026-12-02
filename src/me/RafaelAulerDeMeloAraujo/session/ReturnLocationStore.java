package me.RafaelAulerDeMeloAraujo.session;

import java.io.IOException;
import java.nio.file.*;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;

/** Local, per-player return-location journal. Contains no inventory data. */
public final class ReturnLocationStore {
    public record Destination(UUID world, double x, double y, double z, float yaw, float pitch) {
        public Destination {
            if (world == null || !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
                    || !Float.isFinite(yaw) || !Float.isFinite(pitch)) {
                throw new IllegalArgumentException("Invalid return location");
            }
        }
    }

    private final Path directory;
    public ReturnLocationStore(Path directory) { this.directory = directory; }
    private Path path(UUID player) { return directory.resolve(player + ".properties"); }

    public synchronized void save(UUID player, Destination d) throws IOException {
        Files.createDirectories(directory);
        Path temp = Files.createTempFile(directory, player.toString(), ".tmp");
        try {
            Properties p = new Properties();
            p.setProperty("world", d.world().toString());
            p.setProperty("x", Double.toString(d.x()));
            p.setProperty("y", Double.toString(d.y()));
            p.setProperty("z", Double.toString(d.z()));
            p.setProperty("yaw", Float.toString(d.yaw()));
            p.setProperty("pitch", Float.toString(d.pitch()));
            try (var out = Files.newOutputStream(temp)) { p.store(out, "KP-PVP pending return"); }
            try {
                Files.move(temp, path(player), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, path(player), StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { Files.deleteIfExists(temp); }
    }

    public synchronized Optional<Destination> load(UUID player) throws IOException {
        Path file = path(player);
        Properties p = new Properties();
        try (var in = Files.newInputStream(file)) { p.load(in); }
        catch (NoSuchFileException ex) { return Optional.empty(); }
        catch (IllegalArgumentException ex) { throw new IOException("Invalid return journal", ex); }
        try {
            return Optional.of(new Destination(UUID.fromString(p.getProperty("world")),
                Double.parseDouble(p.getProperty("x")), Double.parseDouble(p.getProperty("y")),
                Double.parseDouble(p.getProperty("z")), Float.parseFloat(p.getProperty("yaw")),
                Float.parseFloat(p.getProperty("pitch"))));
        } catch (RuntimeException ex) { throw new IOException("Invalid return journal", ex); }
    }

    public synchronized void delete(UUID player) throws IOException { Files.deleteIfExists(path(player)); }
}
