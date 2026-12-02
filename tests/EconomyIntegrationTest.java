import java.io.IOException;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.wavemc.core.bukkit.WaveBukkit;
import net.wavemc.core.bukkit.account.WavePlayer;
import net.wavemc.core.bukkit.account.WavePlayerManager;
import net.wavemc.core.bukkit.account.WavePlayerController;
import net.wavemc.core.bukkit.account.provider.PlayerPvP;
import me.RafaelAulerDeMeloAraujo.Coins.Coins;
import me.RafaelAulerDeMeloAraujo.main.Main;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EconomyIntegrationTest {
    Player a,b;
    Economy provider;
    private EconomyResponse response(boolean success) {
        return new EconomyResponse(10,50,success ? EconomyResponse.ResponseType.SUCCESS
            : EconomyResponse.ResponseType.FAILURE, success ? null : "rejected");
    }
    @BeforeEach void setup() {
        a=mock(Player.class); b=mock(Player.class);
        when(a.getUniqueId()).thenReturn(UUID.randomUUID());
        when(b.getUniqueId()).thenReturn(UUID.randomUUID());
        when(a.getName()).thenReturn("Alice"); when(b.getName()).thenReturn("Bob");
        provider=mock(Economy.class); Coins.econ=provider; Coins.VAULTON=true;
    }
    @AfterEach void reset() { Coins.econ=null; Coins.perms=null; Coins.VAULTON=false; }
    @Test void vaultBalanceBounds() {
        when(provider.getBalance(a)).thenReturn(21.99,-1.0,Double.NaN,Double.POSITIVE_INFINITY,1e20);
        assertEquals(21,Coins.getCoins(a));
        assertEquals(0,Coins.getCoins(a));
        assertEquals(0,Coins.getCoins(a));
        assertEquals(0,Coins.getCoins(a));
        assertEquals(Integer.MAX_VALUE,Coins.getCoins(a));
        Coins.econ=null;
        assertEquals(0,Coins.getCoins(a));
        assertFalse(Coins.tryAddCoins(a,1));
        assertFalse(Coins.tryRemoveCoins(a,1));
    }
    @Test void rejectsInvalidAmountsWithoutProviderCalls() {
        assertFalse(Coins.tryAddCoins(a,0)); assertFalse(Coins.tryAddCoins(a,-1));
        assertFalse(Coins.tryRemoveCoins(a,0)); assertFalse(Coins.tryRemoveCoins(a,-1));
        assertEquals(Coins.TransferResult.INVALID,Coins.transfer(a,a,5));
        assertEquals(Coins.TransferResult.INVALID,Coins.transfer(a,b,0));
        Coins.removeCoins(a,0); Coins.addCoins(a,-1);
        verifyNoInteractions(provider);
    }
    @Test void checksProviderResponses() {
        when(provider.depositPlayer(a,10d)).thenReturn(response(false),response(true));
        assertFalse(Coins.tryAddCoins(a,10));
        assertTrue(Coins.tryAddCoins(a,10));
        when(provider.has(a,10d)).thenReturn(false,true,true);
        when(provider.withdrawPlayer(a,10d)).thenReturn(response(false),response(true));
        assertFalse(Coins.tryRemoveCoins(a,10));
        assertFalse(Coins.tryRemoveCoins(a,10));
        assertTrue(Coins.tryRemoveCoins(a,10));
        assertTrue(Coins.saveAccount(a));
    }
    @Test void transferSuccessAndDebitFailure() {
        when(provider.has(a,10d)).thenReturn(false,true);
        when(provider.withdrawPlayer(a,10d)).thenReturn(response(true));
        when(provider.depositPlayer(b,10d)).thenReturn(response(true));
        assertEquals(Coins.TransferResult.DEBIT_FAILED,Coins.transfer(a,b,10));
        assertEquals(Coins.TransferResult.SUCCESS,Coins.transfer(a,b,10));
        verify(provider,times(1)).depositPlayer(b,10d);
    }
    @Test void creditFailureCompensatesOriginalDebit() {
        when(provider.has(a,10d)).thenReturn(true);
        when(provider.withdrawPlayer(a,10d)).thenReturn(response(true));
        when(provider.depositPlayer(b,10d)).thenReturn(response(false));
        when(provider.depositPlayer(a,10d)).thenReturn(response(true));
        assertEquals(Coins.TransferResult.CREDIT_FAILED,Coins.transfer(a,b,10));
        verify(provider).depositPlayer(a,10d);
    }
    @Test void refundFailureIsNotReportedAsSuccess() {
        Main main=mock(Main.class);
        when(main.getLogger()).thenReturn(Logger.getLogger("economy-test"));
        try(MockedStatic<Main> plugin=mockStatic(Main.class)) {
            plugin.when(Main::getInstance).thenReturn(main);
            when(provider.has(a,10d)).thenReturn(true);
            when(provider.withdrawPlayer(a,10d)).thenReturn(response(true));
            when(provider.depositPlayer(b,10d)).thenReturn(response(false));
            when(provider.depositPlayer(a,10d)).thenReturn(response(false));
            assertEquals(Coins.TransferResult.REFUND_FAILED,Coins.transfer(a,b,10));
        }
    }
    @Test void internalBalanceAndPersistence() throws IOException {
        Coins.VAULTON=false;
        WavePlayerManager manager=mock(WavePlayerManager.class);
        WavePlayer account=mock(WavePlayer.class);
        PlayerPvP data=mock(PlayerPvP.class);
        WavePlayerController controller=mock(WavePlayerController.class);
        Main main=mock(Main.class);
        when(main.getLogger()).thenReturn(Logger.getLogger("economy-test"));
        when(manager.getController()).thenReturn(controller);
        when(manager.getPlayer("Alice")).thenReturn(account);
        when(account.getPvp()).thenReturn(data);
        try(MockedStatic<WaveBukkit> core=mockStatic(WaveBukkit.class);
            MockedStatic<Main> plugin=mockStatic(Main.class)) {
            core.when(WaveBukkit::getPlayerManager).thenReturn(manager);
            plugin.when(Main::getInstance).thenReturn(main);
            when(data.getCoins()).thenReturn(100);
            assertEquals(100,Coins.getCoins(a));
            assertTrue(Coins.tryAddCoins(a,20)); verify(data).setCoins(120);
            assertTrue(Coins.tryRemoveCoins(a,30)); verify(data).setCoins(70);
            assertFalse(Coins.tryRemoveCoins(a,101));
            Coins.removeCoins(a,200); verify(data).setCoins(0);
            when(data.getCoins()).thenReturn(Integer.MAX_VALUE);
            assertFalse(Coins.tryAddCoins(a,1));
            when(data.getCoins()).thenReturn(-1);
            assertFalse(Coins.tryAddCoins(a,1)); assertEquals(0,Coins.getCoins(a));
            assertEquals(0,Coins.getCoins(b));
            assertFalse(Coins.tryAddCoins(b,1)); assertFalse(Coins.tryRemoveCoins(b,1));
            assertFalse(Coins.saveAccount(b));
            assertTrue(Coins.saveAccount(a));
            doThrow(new IOException("test failure")).when(controller).save(account);
            assertFalse(Coins.saveAccount(a));
        }
    }
}
