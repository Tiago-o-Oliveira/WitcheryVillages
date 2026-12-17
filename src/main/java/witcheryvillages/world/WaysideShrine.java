package witcheryvillages.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureVillagePieces;

import com.emoniph.witchery.Witchery;

/**
 * A small roofed shrine on a stone-brick platform: a chalice on a chiselled pedestal, two candelabras and an offering
 * chest, with wild Witchery plants growing around it.
 */
public class WaysideShrine extends WVPiece {

    public WaysideShrine() {}

    public WaysideShrine(StructureVillagePieces.Start start, int type) {
        super(start, type);
    }

    @Override
    Size size() {
        return new Size(7, 6, 7);
    }

    @Override
    void build(World w, Random r, StructureBoundingBox box) {
        air(w, box, 0, 1, 0, 6, 5, 6);
        for (int x = 0; x <= 6; x++) for (int z = 0; z <= 6; z++) func_151554_b(w, Blocks.dirt, 0, x, -1, z, box);
        fill(w, box, 0, 0, 0, 6, 0, 6, Blocks.grass, 0);

        fill(w, box, 1, 0, 1, 5, 0, 5, Blocks.stonebrick, 0);
        for (int x : new int[] { 1, 5 }) for (int z : new int[] { 1, 5 }) fill(w, box, x, 1, z, x, 2, z, Blocks.fence, 0);
        fill(w, box, 1, 3, 1, 5, 3, 5, Blocks.wooden_slab, 0);
        fill(w, box, 2, 3, 2, 4, 3, 4, Blocks.planks, 0);
        fill(w, box, 2, 4, 2, 4, 4, 4, Blocks.wooden_slab, 0);

        set(w, box, Blocks.stonebrick, 3, 3, 1, 3);
        set(w, box, Witchery.Blocks.CHALICE, 0, 3, 2, 3);
        set(w, box, Witchery.Blocks.CANDELABRA, 0, 2, 1, 4);
        set(w, box, Witchery.Blocks.CANDELABRA, 0, 4, 1, 4);
        chest(w, box, r, 3, 1, 4, Loot.shrine(), 3);

        // wild plants on the grass ring (decided by position, so each chunk pass agrees)
        Random p = new Random(boundingBox.minX * 341873128712L + boundingBox.minZ * 132897987541L);
        for (int x = 0; x <= 6; x++) for (int z = 0; z <= 6; z++) {
            boolean ring = x == 0 || x == 6 || z == 0 || z == 6;
            int roll = p.nextInt(100);
            if (!ring || z == 0 && x >= 2 && x <= 4 || roll >= 45) continue;
            Object[] plant = plant(p);
            set(w, box, (Block) plant[0], (Integer) plant[1], x, 1, z);
        }
    }

    private static Object[] plant(Random r) {
        switch (r.nextInt(7)) {
            case 0:
                return new Object[] { Witchery.Blocks.CROP_BELLADONNA, 4 };
            case 1:
                return new Object[] { Witchery.Blocks.CROP_MANDRAKE, 4 };
            case 2:
                return new Object[] { Witchery.Blocks.CROP_WORMWOOD, 4 };
            case 3:
                return new Object[] { Witchery.Blocks.CROP_WOLFSBANE, 7 };
            case 4:
                return new Object[] { Witchery.Blocks.CROP_GARLIC, 5 };
            case 5:
                return new Object[] { Witchery.Blocks.GLINT_WEED, 0 };
            default:
                return new Object[] { Blocks.tallgrass, 1 };
        }
    }

    @Override
    void extras(World w, Random r, StructureBoundingBox box) {}
}
