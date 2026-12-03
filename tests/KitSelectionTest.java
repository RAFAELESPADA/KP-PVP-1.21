import java.util.*;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.*;
import me.RafaelAulerDeMeloAraujo.main.*;
import me.RafaelAulerDeMeloAraujo.SpecialAbility.*;
import me.RafaelAulerDeMeloAraujo.TitleAPI.TitleAPI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KitSelectionTest {
    private static final class TestRegistry implements Registry<Keyed> {
        private final Map<NamespacedKey,Keyed> values=new HashMap<>();
        private final java.util.function.Function<NamespacedKey,Keyed> factory;
        TestRegistry(java.util.function.Function<NamespacedKey,Keyed> factory) { this.factory=factory; }
        public Keyed get(NamespacedKey key) { return values.computeIfAbsent(key,factory); }
        public NamespacedKey getKey(Keyed value) { return values.entrySet().stream().filter(e->e.getValue()==value).map(Map.Entry::getKey).findFirst().orElse(null); }
        public boolean hasTag(io.papermc.paper.registry.tag.TagKey<Keyed> key) { return false; }
        public io.papermc.paper.registry.tag.Tag<Keyed> getTag(io.papermc.paper.registry.tag.TagKey<Keyed> key) { throw new UnsupportedOperationException(); }
        public Collection<io.papermc.paper.registry.tag.Tag<Keyed>> getTags() { return List.of(); }
        public java.util.stream.Stream<Keyed> stream() { return values.values().stream(); }
        public java.util.stream.Stream<NamespacedKey> keyStream() { return values.keySet().stream(); }
        public Iterator<Keyed> iterator() { return values.values().iterator(); }
        public int size() { return values.size(); }
    }
    @BeforeAll static void initializePaperRegistries() throws Exception {
        var registries=new HashMap<Object,TestRegistry>();
        var access=mock(io.papermc.paper.registry.RegistryAccess.class, inv -> {
            if (!inv.getMethod().getName().equals("getRegistry")) return RETURNS_DEFAULTS.answer(inv);
            Object key=inv.getArgument(0);
            return registries.computeIfAbsent(key, k -> new TestRegistry(name -> {
                String type=k.toString().toLowerCase(Locale.ROOT);
                if (type.contains("enchant")) return mock(org.bukkit.enchantments.Enchantment.class);
                if (type.contains("mob_effect") || type.contains("potioneffect")) return mock(org.bukkit.potion.PotionEffectType.class);
                if (type.contains("sound")) return mock(Sound.class);
                return null;
            }));
        });
        try(var provider=mockStatic(io.papermc.paper.registry.RegistryAccess.class)) {
            provider.when(io.papermc.paper.registry.RegistryAccess::registryAccess).thenReturn(access);
            Class.forName("org.bukkit.Registry");
            Class.forName("org.bukkit.potion.PotionEffectType");
            Class.forName("org.bukkit.enchantments.Enchantment");
            Class.forName("org.bukkit.Sound");
        }
    }
    @ParameterizedTest
    @CsvSource({"kpvp,PvP","kviking,Viking","warper,Warper","switcher,Switcher","archer,Archer","pyro,Pyro","tank,Tank","jumper,Jumper","cactus,Cactus","bomber,Bomber","wasp,Wasp","spiderman,Spiderman","airman,Airman","fisherman,Fisherman"})
    void legacyKitsRespectSessionAndEquip(String commandName,String kit) throws Exception {
        exercise(Kits.class, commandName,kit);
    }
    @ParameterizedTest
    @CsvSource({"ThorKITCOMMAND,kthor,Thor","GladCMD,gladiator,Gladiator","MonkCMD,kmonk,Monk","Sonic,sonic,Sonic","FiremanCMD,kfireman,Fireman","PhantomCMD,kphantom,Phantom","ResouperCMD,kresouper,Resouper","StomperKITCOMMAND,stomper,Stomper","TimelordCMD,timelord,Timelord","DesifireCMD,deshfire,Deshfire","MilkManCMD,kmilkman,MilkMan","GhastKIT,kghast,Ghast","HedgeHof,khedgehog,HedgeHog","Basic,basic,Basic","Anchor,kanchor,Anchor","Critical,critical,Critical","Tamer,ktamer,Tamer","Crusher,kcrusher,Crusher","Shielder,kshielder,Shielder","Poseidonkit,kposeidon,Poseidon"})
    void individualKitCommand(String className,String commandName,String kit) throws Exception {
        exercise(Class.forName("me.RafaelAulerDeMeloAraujo.SpecialAbility."+className),commandName,kit);
    }
    private void exercise(Class<?> type,String commandName,String kit) throws Exception {
        Main main=mock(Main.class); Player player=mock(Player.class); PlayerInventory inv=mock(PlayerInventory.class);
        Command cmd=mock(Command.class); when(cmd.getName()).thenReturn(commandName);
        when(player.getName()).thenReturn("KitTest"); when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getInventory()).thenReturn(inv); when(player.getEquipment()).thenReturn(mock(EntityEquipment.class));
        when(player.getActivePotionEffects()).thenReturn(List.of()); when(player.hasPermission(anyString())).thenReturn(true);
        var config=YamlConfiguration.loadConfiguration(new java.io.File("config.yml")); config.set("Prefix", ""); config.set("NoKit-DefaultName","None");
        config.set("Permission","Denied"); config.set("Message.KitUse","Already selected"); config.set("Message.Kit","Selected %kit%");
        config.set("Title.KitTitle","Kit"); config.set("Title.KitSubTitle","%kit%"); config.set("Sound.KitUse","UI_BUTTON_CLICK");
        when(main.getConfig()).thenReturn(config);
        var oldKits=Main.kits; var oldMessages=Main.messages; var oldInstance=Main.instance; var oldPlugin=Main.plugin;
        Main.kits=YamlConfiguration.loadConfiguration(new java.io.File("kits.yml")); Main.messages=YamlConfiguration.loadConfiguration(new java.io.File("messages.yml")); Main.messages.set("KitCooldownEnd","Ready"); Main.instance=main; Main.plugin=main;
        try(MockedStatic<API> api=mockStatic(API.class);
            MockedStatic<me.RafaelAulerDeMeloAraujo.SpecialAbility.RTP> rtp=mockStatic(me.RafaelAulerDeMeloAraujo.SpecialAbility.RTP.class);
            MockedStatic<Sound> soundApi=mockStatic(Sound.class); MockedStatic<TitleAPI> titles=mockStatic(TitleAPI.class); MockedStatic<NewKitMenu> sounds=mockStatic(NewKitMenu.class);
            MockedConstruction<ItemStack> items=mockConstruction(ItemStack.class,(item,ctx)->{
                when(item.getItemMeta()).thenReturn(mock(LeatherArmorMeta.class));
                if(ctx.arguments().get(0) instanceof Material m) when(item.getType()).thenReturn(m);
            })) {

            soundApi.when(()->Sound.valueOf(anyString())).thenReturn(Sound.UI_BUTTON_CLICK);
            CommandExecutor executor;
            try { executor=(CommandExecutor)type.getConstructor(Main.class).newInstance(main); }
            catch(NoSuchMethodException ex) { executor=(CommandExecutor)type.getConstructor().newInstance(); }
            Habilidade.clearAll(); Join.game.remove("KitTest");
            executor.onCommand(player,cmd,commandName,new String[0]);
            verify(inv,never()).clear(); assertFalse(Habilidade.ContainsAbility(player));
            Join.game.add("KitTest");
            executor.onCommand(player,cmd,commandName,new String[0]);
            verify(inv,atLeastOnce()).clear(); assertTrue(Habilidade.is(player,kit),"selected kit "+Habilidade.getAbility(player));
            assertTrue(items.constructed().stream().anyMatch(i->i.getType()==Material.MUSHROOM_STEW),"soup created");
            assertTrue(mockingDetails(inv).getInvocations().stream().anyMatch(i->i.getMethod().getName().equals("addItem")),"items delivered");
        } finally { Habilidade.clearAll(); Join.game.remove("KitTest"); Main.kits=oldKits; Main.messages=oldMessages; Main.instance=oldInstance; Main.plugin=oldPlugin; }
    }
}
