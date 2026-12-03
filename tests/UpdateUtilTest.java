import java.io.*;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;
import me.RafaelAulerDeMeloAraujo.Listeners.UpdateUtil;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UpdateUtilTest {
    private JavaPlugin plugin(String version) {
        JavaPlugin plugin=mock(JavaPlugin.class);
        when(plugin.getDescription()).thenReturn(new PluginDescriptionFile("KP-PVP",version,"example.Main"));
        when(plugin.getLogger()).thenReturn(Logger.getLogger("update-test"));
        return plugin;
    }
    private URLConnection reply(String text) throws IOException {
        URLConnection connection=mock(URLConnection.class);
        when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)));
        return connection;
    }
    @Test void disabledDoesNotOpenConnection() {
        UpdateUtil updater=new UpdateUtil(plugin("BUILD-207"),false,()->{throw new AssertionError("network");});
        assertEquals(UpdateUtil.UpdateState.DISABLED,updater.check());
        assertEquals(0,updater.getNewVersion());
        assertEquals(UpdateUtil.UpdateState.DISABLED,new UpdateUtil(plugin("207"),false).check());
    }
    @Test void validVersions() throws IOException {
        for(String remote:new String[]{"206","207","208","BUILD-209"}) {
            URLConnection connection=reply(remote);
            UpdateUtil updater=new UpdateUtil(plugin("BUILD-207"),true,()->connection);
            int version= Integer.parseInt(remote.replace("BUILD-",""));
            assertEquals(version>207?UpdateUtil.UpdateState.OUT_OF_DATE:UpdateUtil.UpdateState.UP_TO_DATE,updater.check());
            assertEquals(version,updater.getNewVersion());
            verify(connection).setConnectTimeout(3000);
            verify(connection).setReadTimeout(3000);
        }
    }
    @Test void failuresAreUnavailable() throws IOException {
        for(String remote:new String[]{"","invalid","2147483648"}) {
            URLConnection connection=reply(remote);
            assertEquals(UpdateUtil.UpdateState.UNAVAILABLE,new UpdateUtil(plugin("207"),true,()->connection).check());
        }
        URLConnection connection=reply("208");
        assertEquals(UpdateUtil.UpdateState.UNAVAILABLE,new UpdateUtil(plugin("invalid"),true,()->connection).check());
        assertEquals(UpdateUtil.UpdateState.UNAVAILABLE,new UpdateUtil(plugin("207"),true,()->{throw new IOException("timeout");}).check());
    }
}
