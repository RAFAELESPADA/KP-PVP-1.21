package me.RafaelAulerDeMeloAraujo.main;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Single source of truth for displayed prices, slots and permission identifiers. */
public final class ShopCatalog {
    public record Kit(int slot, String material, String name, String permission, String disabledKey, int price) {
        public Kit {
            if (slot < 0 || slot >= 53 || price <= 0 || material.isBlank()
                    || name.isBlank() || permission.isBlank() || disabledKey.isBlank()) {
                throw new IllegalArgumentException("Invalid shop kit");
            }
        }
    }

    public static final List<Kit> KITS = List.of(
        new Kit(0, "DIAMOND_SWORD", "PvP", "kitpvp.kit.pvp", "PvPDisabled", 4500),
        new Kit(1, "BOW", "Archer", "kitpvp.kit.archer", "ArcherDisabled", 3000),
        new Kit(2, "FLINT_AND_STEEL", "Pyro", "kitpvp.kit.pyro", "PyroDisabled", 6000),
        new Kit(3, "DIAMOND_CHESTPLATE", "Tank", "kitpvp.kit.tank", "TankDisabled", 7000),
        new Kit(4, "SNOWBALL", "Switcher", "kitpvp.kit.switcher", "SwitcherDisabled", 6500),
        new Kit(5, "MAGMA_CREAM", "Jumper", "kitpvp.kit.jumper", "JumperDisabled", 8000),
        new Kit(6, "CACTUS", "Cactus", "kitpvp.kit.cactus", "CactusDisabled", 4000),
        new Kit(7, "TNT", "Bomber", "kitpvp.kit.bomber", "BomberDisabled", 9000),
        new Kit(8, "ENDER_PEARL", "Warper", "kitpvp.kit.warper", "WarperDisabled", 4000),
        new Kit(9, "FISHING_ROD", "Fisherman", "kitpvp.kit.fisherman", "FishermanDisabled", 5000),
        new Kit(10, "IRON_BOOTS", "Stomper", "kitpvp.kit.stomper", "StomperDisabled", 17500),
        new Kit(11, "REDSTONE_BLOCK", "Deshfire", "kitpvp.kit.deshfire", "DeshfireDisabled", 8500),
        new Kit(12, "SPIDER_EYE", "Viper", "kitpvp.kit.viper", "ViperDisabled", 7000),
        new Kit(13, "STRING", "Spiderman", "kitpvp.kit.spiderman", "SpidermanDisabled", 6000),
        new Kit(14, "IRON_BARS", "Gladiator", "kitpvp.kit.gladiator", "GladiatorDisabled", 16000),
        new Kit(15, "FIREWORK_ROCKET", "Kangaroo", "kitpvp.kit.kangaroo", "KangarooDisabled", 5000),
        new Kit(16, "COAL", "Ninja", "kitpvp.kit.ninja", "NinjaDisabled", 6500),
        new Kit(17, "CLOCK", "Timelord", "kitpvp.kit.timelord", "TimelordDisabled", 7000),
        new Kit(18, "GOLDEN_APPLE", "Critical", "kitpvp.kit.critical", "CriticalDisabled", 8000),
        new Kit(19, "CHAINMAIL_BOOTS", "DoubleJump", "kitpvp.kit.doublejump", "DoubleJumpDisabled", 9500),
        new Kit(20, "GOLDEN_AXE", "Thor", "kitpvp.kit.thor", "ThorDisabled", 7000),
        new Kit(21, "FERMENTED_SPIDER_EYE", "Snail", "kitpvp.kit.snail", "SnailDisabled", 6000),
        new Kit(22, "BLAZE_ROD", "Wasp", "kitpvp.kit.wasp", "WaspDisabled", 6000),
        new Kit(23, "NETHER_STAR", "Naruto", "kitpvp.kit.naruto", "NarutoDisabled", 12500),
        new Kit(24, "FEATHER", "Airman", "kitpvp.kit.airman", "AirmanDisabled", 9000),
        new Kit(25, "GOLD_NUGGET", "Vampire", "kitpvp.kit.vampire", "VampireDisabled", 10000),
        new Kit(26, "LAPIS_BLOCK", "Sonic", "kitpvp.kit.sonic", "SonicDisabled", 11000),
        new Kit(27, "BOOK", "Phantom", "kitpvp.kit.phantom", "PhantomDisabled", 10000),
        new Kit(28, "SAND", "Camel", "kitpvp.kit.camel", "CamelDisabled", 5000),
        new Kit(29, "POTION", "Confuser", "kitpvp.kit.confuser", "ConfuserDisabled", 5500),
        new Kit(30, "IRON_AXE", "Viking", "kitpvp.kit.viking", "VikingDisabled", 5500),
        new Kit(31, "WATER_BUCKET", "Poseidon", "kitpvp.kit.poseidon", "PoseidonDisabled", 6000),
        new Kit(32, "MUSHROOM_STEW", "Resouper", "kitpvp.kit.resouper", "ResouperDisabled", 3000),
        new Kit(33, "ANVIL", "Anchor", "kitpvp.kit.anchor", "AnchorDisabled", 8000),
        new Kit(34, "BEACON", "Ryu", "kitpvp.kit.ryu", "RyuDisabled", 5000),
        new Kit(35, "BLAZE_ROD", "Monk", "kitpvp.kit.monk", "MonkDisabled", 6000),
        new Kit(36, "LAVA_BUCKET", "Fireman", "kitpvp.kit.fireman", "FiremanDisabled", 6000),
        new Kit(37, "SHIELD", "Shielder", "kitpvp.kit.shielder", "ShielderDisabled", 8000),
        new Kit(38, "MILK_BUCKET", "MilkMan", "kitpvp.kit.milkman", "MilkmanDisabled", 8000),
        new Kit(39, "NETHERITE_HELMET", "AntiStomper", "kitpvp.kit.antistomper", "AntiStomperDisabled", 8000),
        new Kit(40, "GHAST_TEAR", "Ghast", "kitpvp.kit.ghast", "GhastDisabled", 18000),
        new Kit(41, "ARROW", "HedgeHog", "kitpvp.kit.hedgehog", "HedgehogDisabled", 18000)
    );
    private static final Map<Integer, Kit> BY_SLOT = KITS.stream()
            .collect(Collectors.toUnmodifiableMap(Kit::slot, Function.identity()));

    private ShopCatalog() {}

    public static Kit at(int slot) {
        return BY_SLOT.get(slot);
    }
}
