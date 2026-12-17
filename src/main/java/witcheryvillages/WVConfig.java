package witcheryvillages;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

public final class WVConfig {

    private WVConfig() {}

    public static boolean restyle = true;

    public static final class Building {

        public final String name;
        public boolean enabled = true;
        public int weight, min, max;

        Building(String name, int weight, int min, int max) {
            this.name = name;
            this.weight = weight;
            this.min = min;
            this.max = max;
        }

        void load(Configuration c, String comment) {
            c.setCategoryComment(name, comment);
            enabled = c.getBoolean("enabled", name, enabled, "Generate this building in villages.");
            weight = c.getInt("weight", name, weight, 0, 1000,
                "How likely this building is to be picked, against other village buildings (vanilla houses use 3 to 20).");
            min = c.getInt("min", name, min, 0, 16, "Fewest of this building per village.");
            max = c.getInt("max", name, max, 0, 16,
                "Most of this building per village. Larger villages (village size above 0) may get one more per size step.");
            if (max < min) max = min;
        }
    }

    public static final Building HERBALIST = new Building("herbalist", 15, 0, 1);
    public static final Building LODGE = new Building("hunters_lodge", 10, 0, 1);
    public static final Building SHRINE = new Building("wayside_shrine", 10, 0, 2);

    public static boolean herbalistApothecary = true;
    public static int lodgeGuards = 1;

    public static void load(File file) {
        Configuration c = new Configuration(file);
        c.load();
        restyle = c.getBoolean("restyleVillageBuildings", "general", restyle,
            "With Village Names installed: rebuild village buildings made the vanilla way (Witchery's apothecary, book shop, witch hut, keep, watchtower and walls, this mod's buildings, vanilla legacy houses and other mods' buildings) in the local biome's materials, using Village Names' own block choices. Off: they stay oak and cobblestone.");
        HERBALIST.load(c,
            "Herbalist's cottage: a timber cottage with a kettle, witch's oven and distillery, a chest of ingredients, a garden of Witchery crops, and Witchery's apothecary living there.");
        herbalistApothecary = c.getBoolean("apothecary", HERBALIST.name, herbalistApothecary,
            "An apothecary villager (Witchery's profession) lives in the cottage. Off: a vanilla priest does.");
        LODGE.load(c,
            "Hunter's lodge: a log cabin for hunting werewolves and vampires, with silver, garlic, wolfsbane and stakes, and a Witchery village guard.");
        lodgeGuards = c.getInt("guards", LODGE.name, lodgeGuards, 0, 4, "Witchery village guards spawned at the lodge.");
        SHRINE.load(c, "Wayside shrine: a small roofed shrine with a chalice, candelabras and wild Witchery plants.");
        if (c.hasChanged()) c.save();
    }
}
