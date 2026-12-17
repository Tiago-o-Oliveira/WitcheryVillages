package noobanidus.mods.lootr.world;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraftforge.common.ChestGenHooks;

import noobanidus.mods.lootr.Lootr;
import noobanidus.mods.lootr.LootrConfig;
import noobanidus.mods.lootr.data.LootPool;

/** Called from the mixins. Runs on the server thread during world generation. */
public final class LootrHooks {

    private static WeightedRandomChestContent[] lastItems;
    private static String lastCategory;
    private static LootPool lastPool;

    /** How deep we are inside ChunkProviderServer.populate (it can recurse into neighbouring chunks). */
    private static int populateDepth;

    private static Map<String, ChestGenHooks> registry;
    private static boolean registryLookupFailed;

    private LootrHooks() {}

    public static void recordItems(ChestGenHooks hooks, WeightedRandomChestContent[] items, String category,
        Collection<WeightedRandomChestContent> contents) {
        if (LootPool.INLINE_CATEGORY.equals(category)) return; // Lootr rolling its own copy for a player
        lastItems = items;
        lastCategory = category;
        // A ChestGenHooks the mod built itself (not in Forge's registry) can't be looked up again later, so keep a
        // copy of its pool on the chest.
        lastPool = isRegisteredInstance(category, hooks) ? null : LootPool.of(contents, hooks.getMin(), hooks.getMax());
    }

    public static void onGenerateChestContents(WeightedRandomChestContent[] items, IInventory inventory) {
        String category = null;
        LootPool pool = null;
        if (items != null && items == lastItems) {
            category = lastCategory;
            pool = lastPool;
        }
        lastItems = null;
        lastCategory = null;
        lastPool = null;

        if (category == null || !(inventory instanceof TileEntityChest)) return;
        TileEntityChest chest = (TileEntityChest) inventory;
        if (chest.getClass() != TileEntityChest.class) return; // modded chest subclasses (iron chests etc.) stay as-is
        if (chest.getWorldObj() == null || chest.getWorldObj().isRemote) return;
        if (chest.getBlockType() != Blocks.chest && chest.getBlockType() != Blocks.trapped_chest) return;
        WorldGenHandler.enqueueTagged(chest, category, pool);
    }

    public static void enterPopulate() {
        populateDepth++;
    }

    public static void exitPopulate() {
        if (populateDepth > 0) populateDepth--;
    }

    /** Safety net in case a populate call threw and never reached RETURN. */
    static void resetPopulate() {
        populateDepth = 0;
    }

    public static void onSetTileEntity(World world, int x, int y, int z, TileEntity tile) {
        if (populateDepth <= 0 || tile == null || world == null || world.isRemote) return;
        if (tile.getClass() != TileEntityChest.class) return;
        if (!LootrConfig.CONVERT_UNTAGGED_CHESTS) return;
        WorldGenHandler.trackWorldGenChest(world, x, y, z);
    }

    /** True if Forge's registry knows this category, i.e. ChestGenHooks.getItems(category) gives a real pool. */
    public static boolean isRegistered(String category) {
        Map<String, ChestGenHooks> map = registry();
        return map == null || map.containsKey(category); // if we can't tell, assume the old behaviour
    }

    private static boolean isRegisteredInstance(String category, ChestGenHooks hooks) {
        Map<String, ChestGenHooks> map = registry();
        if (map == null) return true;
        return category != null && map.get(category) == hooks;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, ChestGenHooks> registry() {
        if (registry == null && !registryLookupFailed) {
            try {
                Field f = ChestGenHooks.class.getDeclaredField("chestInfo");
                f.setAccessible(true);
                registry = (Map<String, ChestGenHooks>) f.get(null);
            } catch (ReflectiveOperationException | RuntimeException e) {
                registryLookupFailed = true;
                Lootr.LOG.warn("Couldn't read ChestGenHooks registry; custom loot pools won't be copied", e);
            }
        }
        return registry;
    }
}
