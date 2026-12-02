import java.util.HashSet;
import java.util.Locale;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.KitMenuCatalog;
import me.RafaelAulerDeMeloAraujo.ScoreboardManager.LevelMath;

public final class PresentationLogicTest {
    private static int checks;
    public static void main(String[] args) {
        check(KitMenuCatalog.ENTRIES.size()==47,"complete menu");
        var names=new HashSet<String>();
        var commands=new HashSet<String>();
        for (var entry:KitMenuCatalog.ENTRIES) {
            check(names.add(entry.name().toLowerCase(Locale.ROOT)),"unique kit");
            check(commands.add(entry.command()),"unique command");
            check(!entry.material().isBlank() && !entry.lore().isBlank(),"rendering metadata");
            check(entry.name().equals("Basic") ? entry.permission().isEmpty() : entry.permission().equals("kitpvp.kit."+entry.name().toLowerCase(Locale.ROOT)),"permission");
        }
        check(names.contains("crusher") && names.contains("switcher") && names.contains("ghast"),"previously inconsistent entries");
        check(KitMenuCatalog.ENTRIES.stream().filter(k->k.name().equals("Monk")).findFirst().orElseThrow().command().equals("kmonk"),"Monk single dispatch");
        check(LevelMath.level(0,600)==0,"initial");
        check(LevelMath.level(599,600)==0,"before boundary");
        check(LevelMath.level(600,600)==1,"boundary");
        check(LevelMath.level(1200,600)==2,"multiple");
        check(LevelMath.remaining(599,600)==1,"remaining");
        check(LevelMath.remaining(600,600)==600,"next full level");
        check(LevelMath.level(-10,600)==0,"negative XP");
        check(LevelMath.level(5,0)==5,"zero requirement");
        check(LevelMath.remaining(5,-2)==1,"invalid requirement");
        check(LevelMath.add(Integer.MAX_VALUE,1)==Integer.MAX_VALUE,"overflow");
        check(LevelMath.add(20,-21)==0,"underflow");
        check(LevelMath.add(20,3)==23,"normal addition");
        for(int step:new int[]{1,5,600,10000,Integer.MAX_VALUE}) {
            for(int xp:new int[]{0,1,599,600,1200,Integer.MAX_VALUE}) {
                int remaining=LevelMath.remaining(xp,step);
                check(remaining>=1 && remaining<=step,"remaining bounded");
                check(LevelMath.level(xp,step)==xp/step,"level arithmetic");
            }
        }
        System.out.println(checks+" presentation logic assertions passed.");
    }
    private static void check(boolean condition,String label) {
        if(!condition) throw new AssertionError(label);
        checks++;
    }
}
