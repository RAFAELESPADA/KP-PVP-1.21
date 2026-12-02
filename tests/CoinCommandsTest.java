import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import me.RafaelAulerDeMeloAraujo.Coins.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CoinCommandsTest {
    private final CommandSender console=mock(CommandSender.class);
    private final Player a=mock(Player.class), b=mock(Player.class);
    @BeforeEach void setup() {
        when(a.getName()).thenReturn("Alice"); when(b.getName()).thenReturn("Bob");
        when(a.getUniqueId()).thenReturn(UUID.randomUUID());
        when(b.getUniqueId()).thenReturn(UUID.randomUUID());
    }
    @Test void numericBoundaryChecks() {
        for(String valid:new String[]{"1","0","-1","2147483647","-2147483648","+5"}) {
            assertTrue(Commands.isNumeric(valid));
            assertTrue(RemoveCoins.isNumeric(valid));
            assertTrue(PayCoins.isNumeric(valid));
        }
        for(String invalid:new String[]{null,""," 5","5.0","NaN","2147483648","-2147483649"}) {
            assertFalse(Commands.isNumeric(invalid));
            assertFalse(RemoveCoins.isNumeric(invalid));
            assertFalse(PayCoins.isNumeric(invalid));
        }
    }
    @Test void adminPermissionAndArguments() {
        Commands give=new Commands(); RemoveCoins take=new RemoveCoins();
        assertTrue(give.onCommand(console,null,"givecoins",new String[]{"Bob","10"}));
        assertTrue(take.onCommand(console,null,"removecoins",new String[]{"Bob","10"}));
        verify(console,times(2)).sendMessage("§cYou do not have permission.");
        when(console.hasPermission("kitpvp.coins")).thenReturn(true);
        for(String[] invalid:new String[][]{{},{"Bob"},{"Bob","no"},{"Bob","0"},{"Bob","-1"},{"Bob","2147483648"}}) {
            assertTrue(give.onCommand(console,null,"givecoins",invalid));
            assertTrue(take.onCommand(console,null,"removecoins",invalid));
        }
    }
    @Test void adminOfflineFailureAndSuccess() {
        when(console.hasPermission("kitpvp.coins")).thenReturn(true);
        var give=new Commands(); var take=new RemoveCoins(); String[] args={"Bob","10"};
        try(MockedStatic<Bukkit> server=mockStatic(Bukkit.class); MockedStatic<Coins> coins=mockStatic(Coins.class)) {
            give.onCommand(console,null,"givecoins",args);
            take.onCommand(console,null,"removecoins",args);
            verify(console,times(2)).sendMessage("§cThis player is offline.");
            server.when(()->Bukkit.getPlayerExact("Bob")).thenReturn(b);
            give.onCommand(console,null,"givecoins",args);
            take.onCommand(console,null,"removecoins",args);
            verify(console,times(2)).sendMessage("§cBalance update failed.");
            coins.when(()->Coins.tryAddCoins(b,10)).thenReturn(true);
            coins.when(()->Coins.tryRemoveCoins(b,10)).thenReturn(true);
            coins.when(()->Coins.saveAccount(b)).thenReturn(true,false);
            give.onCommand(console,null,"givecoins",args);
            take.onCommand(console,null,"removecoins",args);
            verify(b).sendMessage("§aYou received 10 coins.");
            verify(b).sendMessage("§aAn administrator removed 10 coins.");
            verify(console).sendMessage("§cCould not confirm persistence; check the server log.");
        }
    }
    @Test void payRejectsConsoleAndMalformedArguments() {
        var pay=new PayCoins();
        pay.onCommand(console,null,"paycoins",new String[]{"Bob","10"});
        verify(console).sendMessage("§cOnly players can transfer coins.");
        for(String[] args:new String[][]{{},{"Bob"},{"Bob","bad"},{"Bob","0"},{"Bob","-5"}})
            pay.onCommand(a,null,"paycoins",args);
        verify(a,times(5)).sendMessage("§cUse: /paycoins <player> <positive amount>");
    }
    @Test void payHandlesEveryTransferOutcome() {
        var pay=new PayCoins(); String[] args={"Bob","10"};
        try(MockedStatic<Bukkit> server=mockStatic(Bukkit.class); MockedStatic<Coins> coins=mockStatic(Coins.class)) {
            pay.onCommand(a,null,"paycoins",args);
            verify(a).sendMessage("§cThis player is offline.");
            server.when(()->Bukkit.getPlayerExact("Bob")).thenReturn(b);
            coins.when(()->Coins.transfer(a,b,10)).thenReturn(Coins.TransferResult.INVALID,
                Coins.TransferResult.DEBIT_FAILED,Coins.TransferResult.CREDIT_FAILED,
                Coins.TransferResult.REFUND_FAILED,Coins.TransferResult.SUCCESS,Coins.TransferResult.SUCCESS);
            coins.when(()->Coins.saveAccount(a)).thenReturn(true,false);
            coins.when(()->Coins.saveAccount(b)).thenReturn(true);
            for(int i=0;i<6;i++) assertTrue(pay.onCommand(a,null,"paycoins",args));
            verify(a).sendMessage("§cYou cannot transfer coins to yourself.");
            verify(a).sendMessage("§cInsufficient balance or payment unavailable.");
            verify(a).sendMessage("§cTransfer failed. Your coins were refunded.");
            verify(a).sendMessage("§cTransfer failed. Contact an administrator.");
            verify(a,times(2)).sendMessage("§aYou sent 10 coins to Bob.");
            verify(b,times(2)).sendMessage("§aYou received 10 coins from Alice.");
            verify(a).sendMessage("§cCould not confirm persistence. Contact an administrator.");
        }
    }
}
