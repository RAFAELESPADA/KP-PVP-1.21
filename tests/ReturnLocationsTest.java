import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import me.RafaelAulerDeMeloAraujo.main.Main;
import me.RafaelAulerDeMeloAraujo.session.ReturnLocations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReturnLocationsTest {
    @TempDir Path directory;
    @Test void localRoundTripAndMissingWorld() throws Exception {
        UUID player=UUID.randomUUID(), worldId=UUID.randomUUID();
        Main main=mock(Main.class);
        World world=mock(World.class);
        when(world.getUID()).thenReturn(worldId);
        when(main.getDataFolder()).thenReturn(directory.toFile());
        try(MockedStatic<Main> plugin=mockStatic(Main.class); MockedStatic<Bukkit> server=mockStatic(Bukkit.class)) {
            plugin.when(Main::getInstance).thenReturn(main);
            assertNull(ReturnLocations.load(player));
            assertThrows(IOException.class,()->ReturnLocations.save(player,null));
            assertThrows(IOException.class,()->ReturnLocations.save(player,new Location(null,1,2,3)));
            ReturnLocations.save(player,new Location(world,-2.5,64,1.75,123.0f,-23.0f));
            assertThrows(IOException.class,()->ReturnLocations.load(player));
            server.when(()->Bukkit.getWorld(worldId)).thenReturn(world);
            Location restored=ReturnLocations.load(player);
            assertSame(world,restored.getWorld());
            assertEquals(-2.5,restored.getX());
            assertEquals(64,restored.getY());
            assertEquals(1.75,restored.getZ());
            assertEquals(123.0f,restored.getYaw());
            assertEquals(-23.0f,restored.getPitch());
            ReturnLocations.delete(player);
            assertNull(ReturnLocations.load(player));
            ReturnLocations.delete(player);
        }
    }
}
