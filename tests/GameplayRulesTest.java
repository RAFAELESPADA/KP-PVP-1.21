import java.util.List;
import java.util.Locale;
import me.RafaelAulerDeMeloAraujo.main.GameplayRules;

public final class GameplayRulesTest {
    private static int checks;
    private static final List<String> ALLOW = List.of("/spawn", "/msg", "kitpvp", "/tp");
    private static final List<String> BLOCK = List.of("/warp", "/home", "/tpa", "  ", "/");
    public static void main(String[] args) {
        for (boolean inGame : new boolean[]{false,true}) {
            for (boolean enabled : new boolean[]{false,true}) {
                check(GameplayRules.preventHunger(inGame,enabled)==(inGame && enabled),"hunger truth table");
                for (boolean bypass : new boolean[]{false,true}) {
                    check(GameplayRules.blockCommand(inGame,bypass,enabled,false,"/warp",BLOCK,ALLOW)
                        == (inGame && enabled && !bypass),"blacklist flags");
                    check(GameplayRules.blockCommand(inGame,bypass,false,enabled,"/unknown",BLOCK,ALLOW)
                        == (inGame && enabled && !bypass),"whitelist flags");
                }
            }
        }
        for (String input : List.of("/warp", "/WARP x", "/essentials:warp x", " /home ", "/tpa\tBob"))
            check(GameplayRules.blockCommand(true,false,true,false,input,BLOCK,ALLOW),"blocked "+input);
        for (String input : List.of("/msg Bob /warp", "/warps", "/homebase", "/tp Bob"))
            check(!GameplayRules.blockCommand(true,false,true,false,input,BLOCK,ALLOW),"not substring "+input);
        for (String input : List.of("/spawn", "/MSG Bob hello", "/kitpvp leave", "/tp\tBob"))
            check(!GameplayRules.blockCommand(true,false,false,true,input,BLOCK,ALLOW),"allowed "+input);
        for (String input : List.of("/evil /spawn", "/spawnmore", "/evil:spawn", "/", "", "/ spawn"))
            check(GameplayRules.blockCommand(true,false,false,true,input,BLOCK,ALLOW),"whitelist bypass denied "+input);
        check(GameplayRules.blockCommand(true,false,false,true,null,BLOCK,ALLOW),"missing label");
        check(!GameplayRules.blockCommand(true,false,true,false,null,BLOCK,ALLOW),"missing label blacklist");
        check(!GameplayRules.blockCommand(true,false,false,true,"/essentials:spawn",BLOCK,List.of("essentials:spawn")),"explicit namespace");
        check(GameplayRules.blockCommand(true,false,true,true,"/spawn",List.of("/spawn"),ALLOW),"blacklist wins");
        Locale saved = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            check(!GameplayRules.blockCommand(true,false,false,true,"/KITPVP",BLOCK,ALLOW),"locale independent");
        } finally { Locale.setDefault(saved); }
        eq(17,GameplayRules.soupHealth(10,20,7),"normal heal");
        eq(20,GameplayRules.soupHealth(19,20,7),"max clamp");
        eq(27,GameplayRules.soupHealth(20,40,7),"custom max health");
        eq(10,GameplayRules.soupHealth(10,10,7),"full health");
        eq(0,GameplayRules.soupHealth(0,20,7),"dead");
        eq(5,GameplayRules.soupHealth(5,20,0),"disabled healing");
        eq(5,GameplayRules.soupHealth(5,20,-7),"negative healing");
        eq(5,GameplayRules.soupHealth(5,Double.POSITIVE_INFINITY,7),"invalid max");
        eq(5,GameplayRules.soupHealth(5,Double.NaN,7),"NaN max");
        check(Double.isNaN(GameplayRules.soupHealth(Double.NaN,20,7)),"NaN health");
        for (int max : new int[]{10,20,40}) {
            for (int hp=1; hp<=max; hp++) {
                double next=GameplayRules.soupHealth(hp,max,7);
                check(next>=hp && next<=max && next-hp<=7,"bounded healing");
            }
        }
        System.out.println(checks+" gameplay policy assertions passed.");
    }
    private static void eq(double expected,double actual,String label) {check(expected==actual,label);}
    private static void check(boolean ok,String label) {
        if (!ok) throw new AssertionError(label);
        checks++;
    }
}
