package witcheryvillages.world;

import net.minecraft.block.Block;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.terraingen.BiomeEvent;

import astrotibs.villagenames.utility.FunctionsVN;
import astrotibs.villagenames.village.StructureVillageVN;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import witcheryvillages.WitcheryVillages;

/**
 * Village buildings made the vanilla way (Witchery's, this mod's, vanilla's legacy houses, other mods') ask Forge which
 * block to use for each block they place. This answers with Village Names' own choice for the village's biome, so they
 * match the Village Names buildings around them. Registered only when Village Names is installed.
 *
 * <p>
 * Village Names also asks the same question after its own choice, with the block it already picked; its choices map a
 * picked block to itself, so answering again changes nothing. Modded substitutes (Et Futurum blocks and the like) are
 * never chosen here, so a village that Village Names keeps vanilla stays vanilla.
 */
public class VillageNamesStyle {

    /** Set while Village Names is being asked, so its own question is not answered again (it would loop). */
    private static final ThreadLocal<Boolean> BUSY = new ThreadLocal<>();
    private boolean failed;

    private Object[] lookup(Block block, int meta, BiomeGenBase biome) {
        if (failed || biome == null || block == null || BUSY.get() != null) return null;
        BUSY.set(Boolean.TRUE);
        try {
            FunctionsVN.MaterialType material = FunctionsVN.MaterialType.getMaterialTemplateForBiome(biome);
            if (material == null) return null;
            Object[] r = StructureVillageVN.getBiomeSpecificBlockObject(block, meta, material, biome, true);
            if (r == null || r.length < 2 || !(r[0] instanceof Block) || !(r[1] instanceof Integer)) return null;
            return r;
        } catch (Throwable t) {
            failed = true;
            WitcheryVillages.LOGGER.error("Village Names block lookup failed; village buildings keep their own blocks", t);
            return null;
        } finally {
            BUSY.remove();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onBlock(BiomeEvent.GetVillageBlockID event) {
        if (event.getResult() == Event.Result.DENY) return;
        Object[] r = lookup(event.original, event.type, event.biome);
        if (r == null || (r[0] == event.original && (Integer) r[1] == event.type)) return;
        event.replacement = (Block) r[0];
        event.setResult(Event.Result.DENY);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onMeta(BiomeEvent.GetVillageBlockMeta event) {
        if (event.getResult() == Event.Result.DENY) return;
        Object[] r = lookup(event.original, event.type, event.biome);
        if (r == null || (r[0] == event.original && (Integer) r[1] == event.type)) return;
        event.replacement = (Integer) r[1];
        event.setResult(Event.Result.DENY);
    }
}
