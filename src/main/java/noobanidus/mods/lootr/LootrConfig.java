package noobanidus.mods.lootr;

import java.io.File;
import java.util.HashSet;
import java.util.Set;

import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.config.Configuration;

public class LootrConfig {

    public static boolean CONVERT_TAGGED_CHESTS = true;
    public static boolean CONVERT_UNTAGGED_CHESTS = true;
    public static Set<String> CATEGORY_BLACKLIST = new HashSet<>();
    public static Set<Integer> DIMENSION_BLACKLIST = new HashSet<>();
    public static Set<Integer> DIMENSION_WHITELIST = new HashSet<>();

    public static boolean DISABLE_BREAK = false;
    public static boolean ENABLE_FAKE_PLAYER_BREAK = false;
    public static boolean BLAST_RESISTANT = false;
    public static boolean BLAST_IMMUNE = false;
    public static boolean ZERO_COMPARATOR = false;

    public static void load(File file) {
        Configuration c = new Configuration(file);
        c.load();

        String gen = "worldgen";
        c.addCustomCategoryComment(
            gen,
            "How world-generated chests become Lootr chests.\n"
                + "In 1.7.10 world-gen chests are filled immediately, so Lootr watches Forge's ChestGenHooks to learn\n"
                + "which loot category filled each chest, then rolls that category separately for every player.");
        CONVERT_TAGGED_CHESTS = c.getBoolean(
            "convertTaggedChests",
            gen,
            true,
            "Convert chests filled through ChestGenHooks (vanilla dungeons, temples, strongholds, villages and most mods). "
                + "Each player gets an independent random roll of the same category.");
        CONVERT_UNTAGGED_CHESTS = c.getBoolean(
            "convertUntaggedChests",
            gen,
            true,
            "Also convert other non-empty chests placed during world generation (mods that fill chests by hand, like "
                + "Roguelike Dungeons), including chests a big structure places in neighbouring chunks. "
                + "These can't be re-rolled, so every player gets their own copy of the original contents.");
        CATEGORY_BLACKLIST = toSet(
            c.getStringList(
                "categoryBlacklist",
                gen,
                new String[] { ChestGenHooks.BONUS_CHEST },
                "ChestGenHooks categories that should stay as normal chests. Use /lootr categories to list them."));
        DIMENSION_BLACKLIST = toIntSet(
            c.get(gen, "dimensionBlacklist", new int[0], "Dimension IDs where chests are never converted.")
                .getIntList());
        DIMENSION_WHITELIST = toIntSet(
            c.get(gen, "dimensionWhitelist", new int[0], "If not empty, only these dimension IDs convert chests.")
                .getIntList());

        String brk = "breaking";
        DISABLE_BREAK = c.getBoolean(
            "disableBreak",
            brk,
            false,
            "Prevent Lootr chests from being broken (creative players can still break them while sneaking).");
        ENABLE_FAKE_PLAYER_BREAK = c.getBoolean(
            "enableFakePlayerBreak",
            brk,
            false,
            "Allow fake players (machines, turtles, quarries) to break Lootr chests.");
        BLAST_RESISTANT = c.getBoolean("blastResistant", brk, false, "Lootr chests resist explosions like obsidian.");
        BLAST_IMMUNE = c.getBoolean("blastImmune", brk, false, "Lootr chests are completely immune to explosions.");
        ZERO_COMPARATOR = c.getBoolean(
            "zeroComparator",
            "misc",
            false,
            "Comparators read 0 from Lootr chests instead of 1.");

        if (c.hasChanged()) c.save();
    }

    public static boolean isDimensionAllowed(int dim) {
        if (DIMENSION_BLACKLIST.contains(dim)) return false;
        return DIMENSION_WHITELIST.isEmpty() || DIMENSION_WHITELIST.contains(dim);
    }

    private static Set<String> toSet(String[] arr) {
        Set<String> s = new HashSet<>();
        for (String a : arr) if (a != null && !a.trim()
            .isEmpty()) s.add(a.trim());
        return s;
    }

    private static Set<Integer> toIntSet(int[] arr) {
        Set<Integer> s = new HashSet<>();
        for (int a : arr) s.add(a);
        return s;
    }
}
