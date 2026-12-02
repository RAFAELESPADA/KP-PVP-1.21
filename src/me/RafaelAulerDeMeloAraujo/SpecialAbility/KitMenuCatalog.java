package me.RafaelAulerDeMeloAraujo.SpecialAbility;

import java.util.List;

public final class KitMenuCatalog {
    public record Entry(String name, String material, String lore, String permission, String command, String disabledKey) {}
    public static final List<Entry> ENTRIES = List.of(
        new Entry("Basic", "WOODEN_SWORD", "BasicLore", "", "basic", "BasicDisabled"),
        new Entry("PvP", "DIAMOND_SWORD", "PvPLore", "kitpvp.kit.pvp", "kpvp", "PvPDisabled"),
        new Entry("Berserker", "GOLDEN_CARROT", "BerserkerLore", "kitpvp.kit.berserker", "kberserker", "BerserkerDisabled"),
        new Entry("Kangaroo", "FIREWORK_ROCKET", "KangarooLore", "kitpvp.kit.kangaroo", "kangaroo", "KangarooDisabled"),
        new Entry("Archer", "BOW", "ArcherLore", "kitpvp.kit.archer", "archer", "ArcherDisabled"),
        new Entry("Tank", "DIAMOND_CHESTPLATE", "TankLore", "kitpvp.kit.tank", "tank", "TankDisabled"),
        new Entry("HedgeHog", "ARROW", "HedgeHogLore", "kitpvp.kit.hedgehog", "khedgehog", "HedgehogDisabled"),
        new Entry("Snail", "FERMENTED_SPIDER_EYE", "SnailLore", "kitpvp.kit.snail", "snail", "SnailDisabled"),
        new Entry("Viper", "SPIDER_EYE", "ViperLore", "kitpvp.kit.viper", "viper", "ViperDisabled"),
        new Entry("Stomper", "IRON_BOOTS", "StomperLore", "kitpvp.kit.stomper", "stomper", "StomperDisabled"),
        new Entry("Deshfire", "REDSTONE_BLOCK", "DeshfireLore", "kitpvp.kit.deshfire", "deshfire", "DeshfireDisabled"),
        new Entry("Critical", "GOLDEN_APPLE", "CriticalLore", "kitpvp.kit.critical", "critical", "CriticalDisabled"),
        new Entry("Gladiator", "IRON_BARS", "GladiatorLore", "kitpvp.kit.gladiator", "gladiator", "GladiatorDisabled"),
        new Entry("Thor", "GOLDEN_AXE", "ThorLore", "kitpvp.kit.thor", "kthor", "ThorDisabled"),
        new Entry("Tamer", "BONE", "TamerLore", "kitpvp.kit.tamer", "ktamer", "TamerDisabled"),
        new Entry("DoubleJump", "CHAINMAIL_BOOTS", "DoubleJumpLore", "kitpvp.kit.doublejump", "doublejump", "DoubleJumpDisabled"),
        new Entry("Bomber", "TNT", "BomberLore", "kitpvp.kit.bomber", "bomber", "BomberDisabled"),
        new Entry("Wasp", "BLAZE_ROD", "WaspLore", "kitpvp.kit.wasp", "wasp", "WaspDisabled"),
        new Entry("Crusher", "MACE", "CrusherLore", "kitpvp.kit.crusher", "kcrusher", "CrusherDisabled"),
        new Entry("Confuser", "POTION", "ConfuserLore", "kitpvp.kit.confuser", "kconfuser", "ConfuserDisabled"),
        new Entry("Airman", "FEATHER", "AirmanLore", "kitpvp.kit.airman", "airman", "AirmanDisabled"),
        new Entry("Switcher", "SNOWBALL", "SwitcherLore", "kitpvp.kit.switcher", "switcher", "SwitcherDisabled"),
        new Entry("Ninja", "COAL", "NinjaLore", "kitpvp.kit.ninja", "ninja", "NinjaDisabled"),
        new Entry("Cactus", "CACTUS", "CactusLore", "kitpvp.kit.cactus", "cactus", "CactusDisabled"),
        new Entry("AntiStomper", "NETHERITE_HELMET", "AntiStomperLore", "kitpvp.kit.antistomper", "antistomper", "AntiStomperDisabled"),
        new Entry("Pyro", "FLINT_AND_STEEL", "PyroLore", "kitpvp.kit.pyro", "pyro", "PyroDisabled"),
        new Entry("Creeper", "COMPARATOR", "CreeperLore", "kitpvp.kit.creeper", "kcreeper", "CreeperDisabled"),
        new Entry("Jumper", "LEATHER_BOOTS", "JumperLore", "kitpvp.kit.jumper", "jumper", "JumperDisabled"),
        new Entry("TimeLord", "CLOCK", "TimelordLore", "kitpvp.kit.timelord", "timelord", "TimelordDisabled"),
        new Entry("Fisherman", "FISHING_ROD", "FishermanLore", "kitpvp.kit.fisherman", "fisherman", "FishermanDisabled"),
        new Entry("Spiderman", "COBWEB", "SpidermanLore", "kitpvp.kit.spiderman", "spiderman", "SpidermanDisabled"),
        new Entry("Warper", "ENDER_PEARL", "WarperLore", "kitpvp.kit.warper", "warper", "WarperDisabled"),
        new Entry("Vampire", "GOLD_NUGGET", "VampireLore", "kitpvp.kit.vampire", "kvampire", "VampireDisabled"),
        new Entry("Naruto", "NETHER_STAR", "NarutoLore", "kitpvp.kit.naruto", "naruto", "NarutoDisabled"),
        new Entry("Sonic", "LAPIS_BLOCK", "SonicLore", "kitpvp.kit.sonic", "sonic", "SonicDisabled"),
        new Entry("Phantom", "BOOK", "PhantomLore", "kitpvp.kit.phantom", "kphantom", "PhantomDisabled"),
        new Entry("Camel", "SAND", "CamelLore", "kitpvp.kit.camel", "kcamel", "CamelDisabled"),
        new Entry("Viking", "IRON_AXE", "VikingLore", "kitpvp.kit.viking", "kviking", "VikingDisabled"),
        new Entry("Poseidon", "WATER_BUCKET", "PoseidonLore", "kitpvp.kit.poseidon", "kposeidon", "PoseidonDisabled"),
        new Entry("MilkMan", "MILK_BUCKET", "MilkmanLore", "kitpvp.kit.milkman", "kmilkman", "MilkmanDisabled"),
        new Entry("Anchor", "ANVIL", "AnchorLore", "kitpvp.kit.anchor", "kanchor", "AnchorDisabled"),
        new Entry("Resouper", "MUSHROOM_STEW", "ResouperLore", "kitpvp.kit.resouper", "kresouper", "ResouperDisabled"),
        new Entry("Monk", "BLAZE_ROD", "MonkLore", "kitpvp.kit.monk", "kmonk", "MonkDisabled"),
        new Entry("Fireman", "LAVA_BUCKET", "FiremanLore", "kitpvp.kit.fireman", "kfireman", "FiremanDisabled"),
        new Entry("Ryu", "BEACON", "RyuLore", "kitpvp.kit.ryu", "kryu", "RyuDisabled"),
        new Entry("Shielder", "SHIELD", "ShielderLore", "kitpvp.kit.shielder", "kshielder", "ShielderDisabled"),
        new Entry("Ghast", "GHAST_TEAR", "GhastLore", "kitpvp.kit.ghast", "kghast", "GhastDisabled")
    );
    private KitMenuCatalog() {}
}
