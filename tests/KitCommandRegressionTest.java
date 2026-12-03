import java.util.*;
import java.util.stream.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.configuration.file.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.*;
import org.bukkit.potion.PotionEffect;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.*;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.potion.PotionEffectType;
import me.RafaelAulerDeMeloAraujo.main.*;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KitCommandRegressionTest {
    private static final String[] CASES={"kpvp:Kits:PvP","kviking:Kits:Viking","warper:Kits:Warper","switcher:Kits:Switcher","archer:Kits:Archer","pyro:Kits:Pyro","tank:Kits:Tank","jumper:Kits:Jumper","cactus:Kits:Cactus","bomber:Kits:Bomber","wasp:Kits:Wasp","spiderman:Kits:Spiderman","airman:Kits:Airman","fisherman:Kits:Fisherman","basic:Basic:Basic","khedgehog:HedgeHof:HedgeHog","kposeidon:Poseidonkit:Poseidon","kcamel:Camel:Camel","kthor:ThorKITCOMMAND:Thor","kvampire:Vampire:Vampire","kcreeper:CreeperK:Creeper","kberserker:BerserkerKit:Berserker","viper:Viper:Viper","kconfuser:ConfuserHability:Confuser","snail:Snail:Snail","kshielder:Shielder:Shielder","kcrusher:Crusher:Crusher","ktamer:Tamer:Tamer","stomper:StomperKITCOMMAND:Stomper","gladiator:GladCMD:Gladiator","deshfire:DesifireCMD:Deshfire","ninja:Ninja:Ninja","kmonk:MonkCMD:Monk","kanchor:Anchor:Anchor","kangaroo:Kangaroo:Kangaroo","timelord:TimelordCMD:TimeLord","doublejump:Dublejump:DoubleJump","kresouper:ResouperCMD:Resouper","critical:Critical:Critical","kryu:Ryu:Ryu","kfireman:FiremanCMD:Fireman","naruto:Naruto:Naruto","kphantom:PhantomCMD:Phantom","sonic:Sonic:Sonic","kghast:GhastKIT:Ghast","kmilkman:MilkManCMD:MilkMan","antistomper:AntiStomper:AntiStomper"};
    static Stream<Arguments> kits(){ return Arrays.stream(CASES).map(s->Arguments.of((Object[])s.split(":"))); }
    Main main; Player player; PlayerInventory inv; FileConfiguration oldKits,oldMessages; Main oldInstance; org.bukkit.plugin.Plugin oldPlugin; YamlConfiguration config;
    private static MockedStatic<RegistryAccess> registries;
    @BeforeAll static void registrySetup() {
        Map<Object,Registry<?>> cache=new HashMap<>();
        RegistryAccess access=mock(RegistryAccess.class, invocation -> {
            Object key=invocation.getArgument(0);
            Registry<?> existing=cache.get(key);
            if(existing!=null) return existing;
            Map<Object,Keyed> entries=new HashMap<>();
            Registry<?> created=mock(Registry.class, call -> {
                if((call.getMethod().getName().equals("get") || call.getMethod().getName().equals("getOrThrow")) && call.getArguments().length==1) {
                    Object id=call.getArgument(0);
                    if(key==RegistryKey.ENCHANTMENT) return entries.computeIfAbsent(id, x->mock(Enchantment.class));
                    if(key==RegistryKey.MOB_EFFECT) return entries.computeIfAbsent(id, x->mock(PotionEffectType.class));
                    if(key==RegistryKey.SOUND_EVENT) return entries.computeIfAbsent(id, x->mock(Sound.class));
                }
                return org.mockito.Answers.RETURNS_DEFAULTS.answer(call);
            });
            cache.put(key,created);return created;
        });
        registries=mockStatic(RegistryAccess.class,invocation->access);
    }
    @AfterAll static void registryCleanup(){if(registries!=null)registries.close();}
    @BeforeEach void setup(){
        oldInstance=Main.instance; oldPlugin=Main.plugin; oldKits=Main.kits; oldMessages=Main.messages;
        config=new YamlConfiguration(){ @Override public String getString(String path){String v=super.getString(path);return v!=null?v:path.startsWith("Sound.")?"UI_BUTTON_CLICK":"test";} }; config.set("Prefix","&7"); config.set("Permission","Denied"); config.set("Message.KitUse","Already chosen"); config.set("Message.Kit","Kit %kit%"); config.set("Title.KitTitle","Kit"); config.set("Title.KitSubTitle","%kit%"); config.set("NoKit-DefaultName","None");
        main=mock(Main.class); when(main.getConfig()).thenReturn(config); when(main.getLogger()).thenReturn(java.util.logging.Logger.getLogger("kit-test")); Main.instance=main; Main.plugin=main; Main.kits=new YamlConfiguration(); Main.messages=new YamlConfiguration(); Main.messages.set("KitCooldownEnd","Done");
        player=mock(Player.class); inv=mock(PlayerInventory.class); when(player.getName()).thenReturn("KitTester"); when(player.getUniqueId()).thenReturn(UUID.randomUUID()); when(player.getInventory()).thenReturn(inv); when(player.getEquipment()).thenReturn(mock(EntityEquipment.class)); when(player.hasPermission(anyString())).thenReturn(true); when(player.getActivePotionEffects()).thenReturn(List.of()); Join.game.remove(player.getName()); Habilidade.clearAll();
    }
    @AfterEach void cleanup(){Join.game.remove(player.getName()); Habilidade.clearAll(); Main.instance=oldInstance;Main.plugin=oldPlugin; Main.kits=oldKits;Main.messages=oldMessages;}
    private CommandExecutor executor(String type) throws Exception {Class<?> c=Class.forName("me.RafaelAulerDeMeloAraujo."+(type.equals("Kits")?"main.":"SpecialAbility.")+type); try{return (CommandExecutor)c.getConstructor(Main.class).newInstance(main);}catch(NoSuchMethodException ex){return (CommandExecutor)c.getConstructor().newInstance();}}
    private Command command(String name){Command c=mock(Command.class);when(c.getName()).thenReturn(name);return c;}
    @ParameterizedTest(name="outside session: {0}") @MethodSource("kits") void outsideSession(String label,String type,String name) throws Exception {
        var meta=mock(LeatherArmorMeta.class);
        try(var items=mockConstruction(ItemStack.class,(item,ctx)->when(item.getItemMeta()).thenReturn(meta))){
            executor(type).onCommand(player,command(label),label,new String[0]);
            verify(inv,never()).clear(); assertFalse(Habilidade.ContainsAbility(player));
        }
    }
    @ParameterizedTest(name="select: {0}") @MethodSource("kits") void select(String label,String type,String name) throws Exception {
        var meta=mock(LeatherArmorMeta.class); Join.game.add(player.getName());
        try(var items=mockConstruction(ItemStack.class,(item,ctx)->when(item.getItemMeta()).thenReturn(meta));
            var effects=mockConstruction(PotionEffect.class);var api=mockStatic(API.class);var rtp=mockStatic(me.RafaelAulerDeMeloAraujo.SpecialAbility.RTP.class);var rtpMain=mockStatic(me.RafaelAulerDeMeloAraujo.main.RTP.class);var bukkit=mockStatic(Bukkit.class);var title=mockStatic(me.RafaelAulerDeMeloAraujo.TitleAPI.TitleAPI.class)){
            bukkit.when(Bukkit::getUnsafe).thenReturn(mock(UnsafeValues.class));
            executor(type).onCommand(player,command(label),label,new String[0]);
            assertTrue(Habilidade.getAbility(player).equalsIgnoreCase(name),"selected "+label+" got "+Habilidade.getAbility(player));
            verify(inv,atLeastOnce()).clear();
        }
    }
    @ParameterizedTest(name="already selected: {0}") @MethodSource("kits") void alreadySelected(String label,String type,String name) throws Exception {
        var meta=mock(LeatherArmorMeta.class); Join.game.add(player.getName()); Habilidade.setAbility(player,"Existing");
        try(var items=mockConstruction(ItemStack.class,(item,ctx)->when(item.getItemMeta()).thenReturn(meta));var bukkit=mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getUnsafe).thenReturn(mock(UnsafeValues.class));
            executor(type).onCommand(player,command(label),label,new String[0]);
            assertEquals("Existing",Habilidade.getAbility(player)); verify(inv,never()).clear();
        }
    }
}
