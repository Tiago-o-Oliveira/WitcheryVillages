package witcheryvillages.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureVillagePieces;

/**
 * Base for this mod's village buildings. Everything is placed through the vanilla village helpers, so other mods'
 * biome swaps (and Village Names' through {@link VillageNamesStyle}) apply to them. Local coordinates: the front
 * (door side, facing the road) is z = 0.
 */
public abstract class WVPiece extends StructureVillagePieces.Village {

    public static final class Size {

        final int width, height, depth;

        Size(int width, int height, int depth) {
            this.width = width;
            this.height = height;
            this.depth = depth;
        }
    }

    static Size sizeOf(Class<? extends WVPiece> clazz) {
        try {
            return clazz.newInstance().size();
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean extrasDone;

    public WVPiece() {}

    public WVPiece(StructureVillagePieces.Start start, int type) {
        super(start, type);
    }

    abstract Size size();

    /** Builds the piece; called with the box already resting on the ground. */
    abstract void build(World world, Random rand, StructureBoundingBox box);

    /** Chests, entities and other things placed once. Called after build, only while the piece's centre is loaded. */
    abstract void extras(World world, Random rand, StructureBoundingBox box);

    void init(StructureBoundingBox box, int mode) {
        this.boundingBox = box;
        this.coordBaseMode = mode;
    }

    @Override
    protected void func_143012_a(NBTTagCompound tag) {
        super.func_143012_a(tag);
        tag.setBoolean("WVExtras", extrasDone);
    }

    @Override
    protected void func_143011_b(NBTTagCompound tag) {
        super.func_143011_b(tag);
        extrasDone = tag.getBoolean("WVExtras");
    }

    @Override
    public boolean addComponentParts(World world, Random rand, StructureBoundingBox box) {
        if (field_143015_k < 0) {
            field_143015_k = getAverageGroundLevel(world, box);
            if (field_143015_k < 0) return true;
            boundingBox.offset(0, field_143015_k - boundingBox.minY - 1, 0);
        }
        build(world, rand, box);
        if (!extrasDone) {
            int cx = getXWithOffset(size().width / 2, size().depth / 2);
            int cz = getZWithOffset(size().width / 2, size().depth / 2);
            if (box.isVecInside(cx, getYWithOffset(1), cz)) {
                extrasDone = true;
                extras(world, rand, box);
            }
        }
        return true;
    }

    // ---- placement helpers (all local coordinates) ----

    void set(World w, StructureBoundingBox box, Block b, int meta, int x, int y, int z) {
        if (b != null) placeBlockAtCurrentPosition(w, b, meta, x, y, z, box);
    }

    void fill(World w, StructureBoundingBox box, int x1, int y1, int z1, int x2, int y2, int z2, Block b, int meta) {
        fillWithMetadataBlocks(w, box, x1, y1, z1, x2, y2, z2, b, meta, b, meta, false);
    }

    void air(World w, StructureBoundingBox box, int x1, int y1, int z1, int x2, int y2, int z2) {
        fillWithBlocks(w, box, x1, y1, z1, x2, y2, z2, Blocks.air, Blocks.air, false);
    }

    /** Fills from the floor down to the ground, and clears the space above the piece. */
    void foundation(World w, StructureBoundingBox box, Block b, int meta) {
        Size s = size();
        for (int x = 0; x < s.width; x++) for (int z = 0; z < s.depth; z++) {
            clearCurrentPositionBlocksUpwards(w, x, s.height, z, box);
            func_151554_b(w, b, meta, x, -1, z, box);
        }
    }

    /** Stair meta for stairs that rise towards local +z (dir 3), -z (2), +x (0) or -x (1), like vanilla's houses. */
    int stairs(Block b, int dir) {
        return getMetadataWithOffset(b, dir);
    }

    /** Log meta for a log lying along local x / local z. */
    int logX() {
        return coordBaseMode == 1 || coordBaseMode == 3 ? 8 : 4;
    }

    int logZ() {
        return coordBaseMode == 1 || coordBaseMode == 3 ? 4 : 8;
    }

    /** Fence gate meta for a gate in a fence that runs along local x. */
    int gateAlongX() {
        return coordBaseMode == 1 || coordBaseMode == 3 ? 1 : 0;
    }

    /** World facing (2 north, 3 south, 4 west, 5 east) of a local direction. */
    int facing(int dx, int dz) {
        int wx, wz;
        switch (coordBaseMode) {
            case 1:
                wx = -dz;
                wz = dx;
                break;
            case 2:
                wx = dx;
                wz = -dz;
                break;
            case 3:
                wx = dz;
                wz = dx;
                break;
            default:
                wx = dx;
                wz = dz;
        }
        if (wz < 0) return 2;
        if (wz > 0) return 3;
        return wx < 0 ? 4 : 5;
    }

    /** Bed direction (0 south, 1 west, 2 north, 3 east) of a local direction, foot to head. */
    int bedDir(int dx, int dz) {
        switch (facing(dx, dz)) {
            case 2:
                return 2;
            case 3:
                return 0;
            case 4:
                return 1;
            default:
                return 3;
        }
    }

    /** A bed whose foot is at (x, y, z) and head one step along (dx, dz). */
    void bed(World w, StructureBoundingBox box, int x, int y, int z, int dx, int dz) {
        int d = bedDir(dx, dz);
        set(w, box, Blocks.bed, d, x, y, z);
        set(w, box, Blocks.bed, d | 8, x + dx, y, z + dz);
    }

    void door(World w, StructureBoundingBox box, Random rand, int x, int y, int z) {
        placeDoorAtCurrentPosition(w, box, rand, x, y, z, getMetadataWithOffset(Blocks.wooden_door, 1));
    }

    /** A step in front of a door at (x, 1, 0), if there is ground for it. */
    void frontStep(World w, StructureBoundingBox box, int x) {
        if (getBlockAtCurrentPosition(w, x, 0, -1, box).getMaterial() == Material.air
            && getBlockAtCurrentPosition(w, x, -1, -1, box).getMaterial() != Material.air) {
            set(w, box, Blocks.stone_stairs, stairs(Blocks.stone_stairs, 3), x, 0, -1);
        }
    }

    void chest(World w, StructureBoundingBox box, Random rand, int x, int y, int z, WeightedRandomChestContent[] loot,
        int rolls) {
        generateStructureChestContents(w, box, rand, x, y, z, loot, rolls);
    }

    int wx(int x, int z) {
        return getXWithOffset(x, z);
    }

    int wy(int y) {
        return getYWithOffset(y);
    }

    int wz(int x, int z) {
        return getZWithOffset(x, z);
    }

    boolean inside(StructureBoundingBox box, int x, int y, int z) {
        return box.isVecInside(wx(x, z), wy(y), wz(x, z));
    }

    /** Spawns a creature that won't despawn, standing on local (x, y, z). */
    void spawn(World w, StructureBoundingBox box, EntityLiving e, int x, int y, int z) {
        if (e == null || !inside(box, x, y, z)) return;
        e.setLocationAndAngles(wx(x, z) + 0.5, wy(y), wz(x, z) + 0.5, w.rand.nextFloat() * 360F, 0);
        e.onSpawnWithEgg(null);
        e.func_110163_bv();
        w.spawnEntityInWorld(e);
    }

    /**
     * An item frame hanging on the wall at local (x, y, z), on the face that points along local (dx, dz) (the frame
     * sits in the air block in front of the wall).
     */
    void frame(World w, StructureBoundingBox box, int x, int y, int z, int dx, int dz, ItemStack item) {
        if (item == null || !inside(box, x, y, z)) return;
        int dir;
        switch (facing(dx, dz)) {
            case 2:
                dir = 2;
                break;
            case 3:
                dir = 0;
                break;
            case 4:
                dir = 1;
                break;
            default:
                dir = 3;
        }
        EntityItemFrame frame = new EntityItemFrame(w, wx(x, z), wy(y), wz(x, z), dir);
        frame.setDisplayedItem(item);
        if (frame.onValidSurface()) w.spawnEntityInWorld(frame);
    }
}
