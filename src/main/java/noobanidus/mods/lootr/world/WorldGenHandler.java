package noobanidus.mods.lootr.world;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import noobanidus.mods.lootr.Lootr;
import noobanidus.mods.lootr.LootrConfig;
import noobanidus.mods.lootr.data.LootPool;
import noobanidus.mods.lootr.tile.TileLootrChest;

/**
 * Converts world-generated chests into Lootr chests. Conversion is deferred to the end of the server tick so we never
 * swap blocks in the middle of a structure being generated.
 */
public class WorldGenHandler {

    private static final List<Tagged> TAGGED = new ArrayList<>();
    private static final List<PendingChunk> CHUNKS = new ArrayList<>();
    /** Chests that appeared anywhere while a chunk was being populated (big structures spill into old chunks). */
    private static final List<PendingPos> WORLDGEN_CHESTS = new ArrayList<>();
    private static final Set<String> WORLDGEN_KEYS = new HashSet<>();
    /** Positions of blacklisted-category chests, so the untagged pass leaves them alone too. */
    private static final Set<String> SKIPPED = new HashSet<>();

    static void enqueueTagged(TileEntityChest chest, String category, LootPool pool) {
        World world = chest.getWorldObj();
        if (!LootrConfig.isDimensionAllowed(world.provider.dimensionId)) return;
        if (!LootrConfig.CONVERT_TAGGED_CHESTS || LootrConfig.CATEGORY_BLACKLIST.contains(category)) {
            SKIPPED.add(key(world, chest.xCoord, chest.yCoord, chest.zCoord));
            return;
        }
        TAGGED.add(new Tagged(chest, category, pool));
    }

    static void trackWorldGenChest(World world, int x, int y, int z) {
        if (!LootrConfig.isDimensionAllowed(world.provider.dimensionId)) return;
        if (WORLDGEN_KEYS.add(key(world, x, y, z))) WORLDGEN_CHESTS.add(new PendingPos(world, x, y, z));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPopulate(PopulateChunkEvent.Post event) {
        if (event.world.isRemote || !LootrConfig.CONVERT_UNTAGGED_CHESTS) return;
        if (!LootrConfig.isDimensionAllowed(event.world.provider.dimensionId)) return;
        CHUNKS.add(new PendingChunk(event.world, event.chunkX, event.chunkZ));
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        LootrHooks.resetPopulate();
        if (TAGGED.isEmpty() && CHUNKS.isEmpty() && WORLDGEN_CHESTS.isEmpty()) {
            SKIPPED.clear();
            return;
        }

        List<Tagged> tagged = new ArrayList<>(TAGGED);
        TAGGED.clear();
        for (Tagged t : tagged) {
            TileEntityChest chest = t.chest.get();
            if (chest == null) continue;
            World world = chest.getWorldObj();
            if (world == null || chest.isInvalid()) continue;
            if (world.getTileEntity(chest.xCoord, chest.yCoord, chest.zCoord) != chest) continue;
            ItemStack[] snapshot = copyContents(chest);
            // A category Forge doesn't know would roll an empty pool later, so drop it and rely on the copies.
            String category = t.pool == null && !LootrHooks.isRegistered(t.category) ? null : t.category;
            if (category == null && t.pool == null && snapshot == null) continue;
            convert(world, chest, category, t.pool, snapshot);
        }

        List<PendingPos> positions = new ArrayList<>(WORLDGEN_CHESTS);
        WORLDGEN_CHESTS.clear();
        WORLDGEN_KEYS.clear();
        for (PendingPos p : positions) {
            World world = p.world.get();
            if (world == null) continue;
            if (!world.getChunkProvider()
                .chunkExists(p.x >> 4, p.z >> 4)) continue;
            convertUntagged(world, world.getTileEntity(p.x, p.y, p.z));
        }

        List<PendingChunk> chunks = new ArrayList<>(CHUNKS);
        CHUNKS.clear();
        for (PendingChunk p : chunks) {
            World world = p.world.get();
            if (world == null) continue;
            if (!world.getChunkProvider()
                .chunkExists(p.x, p.z)) continue;
            scanChunk(world, world.getChunkFromChunkCoords(p.x, p.z));
        }
        SKIPPED.clear();
    }

    @SuppressWarnings("unchecked")
    private static void scanChunk(World world, Chunk chunk) {
        List<TileEntity> tiles = new ArrayList<>(
            ((java.util.Map<ChunkPosition, TileEntity>) chunk.chunkTileEntityMap).values());
        for (TileEntity te : tiles) convertUntagged(world, te);
    }

    /** Converts a plain, non-empty vanilla chest into a Lootr chest that hands every player a copy of its contents. */
    private static void convertUntagged(World world, TileEntity te) {
        if (te == null || te.isInvalid() || te.getClass() != TileEntityChest.class) return;
        Block block = world.getBlock(te.xCoord, te.yCoord, te.zCoord);
        if (block != Blocks.chest && block != Blocks.trapped_chest) return;
        if (SKIPPED.contains(key(world, te.xCoord, te.yCoord, te.zCoord))) return;
        TileEntityChest chest = (TileEntityChest) te;
        ItemStack[] copy = copyContents(chest);
        if (copy != null) convert(world, chest, null, null, copy);
    }

    /** A copy of the chest's items, or null if it's empty. */
    private static ItemStack[] copyContents(TileEntityChest chest) {
        ItemStack[] copy = new ItemStack[chest.getSizeInventory()];
        boolean any = false;
        for (int i = 0; i < copy.length; i++) {
            ItemStack s = chest.getStackInSlot(i);
            if (s != null) {
                copy[i] = s.copy();
                any = true;
            }
        }
        return any ? copy : null;
    }

    private static void convert(World world, TileEntityChest chest, String category, LootPool pool,
        ItemStack[] reference) {
        int x = chest.xCoord, y = chest.yCoord, z = chest.zCoord;
        try {
            Block old = world.getBlock(x, y, z);
            int meta = world.getBlockMetadata(x, y, z);
            Block replacement = old == Blocks.trapped_chest ? Lootr.TRAPPED_CHEST : Lootr.CHEST;
            // Empty the vanilla chest first so breakBlock() doesn't spill its contents.
            for (int i = 0; i < chest.getSizeInventory(); i++) chest.setInventorySlotContents(i, null);
            world.setBlock(x, y, z, replacement, meta < 2 || meta > 5 ? 3 : meta, 2);
            TileEntity te = world.getTileEntity(x, y, z);
            if (te instanceof TileLootrChest) {
                ((TileLootrChest) te).setSource(category, pool, reference);
                Lootr.LOG.debug(
                    "Converted chest at {} {} {} in dim {} (category={}, copiedPool={}, fixedCopy={})",
                    x,
                    y,
                    z,
                    world.provider.dimensionId,
                    category,
                    pool != null,
                    reference != null);
            } else {
                Lootr.LOG.error("Replacement at {} {} {} in dim {} is not a Lootr chest: {}", x, y, z,
                    world.provider.dimensionId, te);
            }
        } catch (RuntimeException e) {
            Lootr.LOG.error("Couldn't convert chest at {} {} {}", x, y, z, e);
        }
    }

    private static String key(World world, int x, int y, int z) {
        return world.provider.dimensionId + ":" + x + ":" + y + ":" + z;
    }

    private static final class Tagged {

        final WeakReference<TileEntityChest> chest;
        final String category;
        final LootPool pool;

        Tagged(TileEntityChest chest, String category, LootPool pool) {
            this.chest = new WeakReference<>(chest);
            this.category = category;
            this.pool = pool;
        }
    }

    private static final class PendingPos {

        final WeakReference<World> world;
        final int x, y, z;

        PendingPos(World world, int x, int y, int z) {
            this.world = new WeakReference<>(world);
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static final class PendingChunk {

        final WeakReference<World> world;
        final int x, z;

        PendingChunk(World world, int x, int z) {
            this.world = new WeakReference<>(world);
            this.x = x;
            this.z = z;
        }
    }
}
