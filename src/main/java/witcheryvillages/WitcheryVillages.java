package witcheryvillages;

import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraftforge.common.MinecraftForge;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.VillagerRegistry;
import witcheryvillages.world.Handler;
import witcheryvillages.world.HerbalistCottage;
import witcheryvillages.world.HuntersLodge;
import witcheryvillages.world.VillageNamesStyle;
import witcheryvillages.world.WaysideShrine;

@Mod(modid = WitcheryVillages.MOD_ID, name = "Witchery Villages", version = Tags.VERSION,
    acceptedMinecraftVersions = "[1.7.10]", acceptableRemoteVersions = "*",
    dependencies = "required-after:witchery;after:VillageNames")
public class WitcheryVillages {

    public static final String MOD_ID = "witcheryvillages";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        WVConfig.load(event.getSuggestedConfigurationFile());
        // Piece names are saved in the world, so they are registered even when a building is turned off.
        MapGenStructureIO.func_143031_a(HerbalistCottage.class, "WVHerbalist");
        MapGenStructureIO.func_143031_a(HuntersLodge.class, "WVHuntersLodge");
        MapGenStructureIO.func_143031_a(WaysideShrine.class, "WVShrine");
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        VillagerRegistry reg = VillagerRegistry.instance();
        if (WVConfig.HERBALIST.enabled) reg.registerVillageCreationHandler(new Handler(HerbalistCottage.class, WVConfig.HERBALIST));
        if (WVConfig.LODGE.enabled) reg.registerVillageCreationHandler(new Handler(HuntersLodge.class, WVConfig.LODGE));
        if (WVConfig.SHRINE.enabled) reg.registerVillageCreationHandler(new Handler(WaysideShrine.class, WVConfig.SHRINE));

        if (WVConfig.restyle && Loader.isModLoaded("VillageNames")) {
            MinecraftForge.TERRAIN_GEN_BUS.register(new VillageNamesStyle());
            LOGGER.info("Village Names found: village buildings will use each biome's materials");
        }
    }
}
