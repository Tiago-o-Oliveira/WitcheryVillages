package witcheryvillages.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureVillagePieces;

import com.emoniph.witchery.Witchery;
import com.emoniph.witchery.util.Config;

import witcheryvillages.WVConfig;

/**
 * A timber cottage (9 x 7, gable roof) with a kettle, a witch's oven and a distillery, and a fenced garden of Witchery
 * crops behind it around a water channel of artichokes. Witchery's apothecary lives here.
 */
public class HerbalistCottage extends WVPiece {

    public HerbalistCottage() {}

    public HerbalistCottage(StructureVillagePieces.Start start, int type) {
        super(start, type);
    }

    @Override
    Size size() {
        return new Size(9, 10, 14);
    }

    @Override
    void build(World w, Random r, StructureBoundingBox box) {
        Block planks = Blocks.planks, log = Blocks.log, cobble = Blocks.cobblestone, stairs = Blocks.oak_stairs;

        air(w, box, 0, 1, 0, 8, 9, 13);
        for (int x = 0; x <= 8; x++) {
            for (int z = 0; z <= 7; z++) func_151554_b(w, cobble, 0, x, -1, z, box);
            for (int z = 8; z <= 13; z++) func_151554_b(w, Blocks.dirt, 0, x, -1, z, box);
        }

        // floor and porch
        fill(w, box, 0, 0, 0, 8, 0, 7, cobble, 0);
        fill(w, box, 1, 0, 2, 7, 0, 6, planks, 0);

        // walls
        fill(w, box, 0, 1, 1, 8, 3, 1, planks, 0);
        fill(w, box, 0, 1, 7, 8, 3, 7, planks, 0);
        fill(w, box, 0, 1, 1, 0, 3, 7, planks, 0);
        fill(w, box, 8, 1, 1, 8, 3, 7, planks, 0);
        for (int x : new int[] { 0, 8 }) for (int z : new int[] { 1, 7 }) fill(w, box, x, 1, z, x, 3, z, log, 0);
        fill(w, box, 0, 3, 1, 8, 3, 1, log, logX());
        fill(w, box, 0, 3, 7, 8, 3, 7, log, logX());
        air(w, box, 1, 1, 2, 7, 3, 6);

        // windows and doors
        for (int[] p : new int[][] { { 2, 1 }, { 6, 1 }, { 2, 7 }, { 6, 7 } }) set(w, box, Blocks.glass_pane, 0, p[0], 2, p[1]);
        set(w, box, Blocks.glass_pane, 0, 0, 2, 4);
        set(w, box, Blocks.glass_pane, 0, 8, 2, 4);
        door(w, box, r, 4, 1, 1);
        door(w, box, r, 4, 1, 7);

        // gable roof, ridge along x
        for (int j = 0; j <= 3; j++) {
            for (int x = 0; x <= 8; x++) {
                set(w, box, stairs, stairs(stairs, 3), x, 4 + j, j);
                set(w, box, stairs, stairs(stairs, 2), x, 4 + j, 8 - j);
            }
            fill(w, box, 0, 4 + j, 1 + j, 0, 4 + j, 7 - j, planks, 0);
            fill(w, box, 8, 4 + j, 1 + j, 8, 4 + j, 7 - j, planks, 0);
        }
        fill(w, box, 0, 8, 4, 8, 8, 4, planks, 0);
        set(w, box, Blocks.glass_pane, 0, 0, 5, 4);
        set(w, box, Blocks.glass_pane, 0, 8, 5, 4);

        // workshop (left wall)
        set(w, box, Blocks.crafting_table, 0, 1, 1, 2);
        set(w, box, Witchery.Blocks.CANDELABRA, 0, 1, 2, 2);
        set(w, box, Witchery.Blocks.DISTILLERY_IDLE, facing(1, 0), 1, 1, 3);
        set(w, box, Witchery.Blocks.KETTLE, facing(1, 0), 1, 1, 5);
        set(w, box, Witchery.Blocks.OVEN_IDLE, facing(1, 0), 1, 1, 6);

        // living side (right wall)
        chest(w, box, r, 7, 1, 2, Loot.herbalist(), 6);
        fill(w, box, 7, 1, 3, 7, 2, 3, Blocks.bookshelf, 0);
        set(w, box, Witchery.Blocks.CANDELABRA, 0, 7, 3, 3);
        bed(w, box, 7, 1, 5, 0, 1);
        set(w, box, Blocks.fence, 0, 5, 1, 4);
        set(w, box, Blocks.wooden_pressure_plate, 0, 5, 2, 4);

        // garden
        fill(w, box, 0, 0, 8, 8, 0, 13, Blocks.grass, 0);
        set(w, box, cobble, 0, 4, 0, 8);
        fill(w, box, 0, 1, 9, 8, 1, 9, Blocks.fence, 0);
        fill(w, box, 0, 1, 13, 8, 1, 13, Blocks.fence, 0);
        fill(w, box, 0, 1, 9, 0, 1, 13, Blocks.fence, 0);
        fill(w, box, 8, 1, 9, 8, 1, 13, Blocks.fence, 0);
        set(w, box, Blocks.fence_gate, gateAlongX(), 4, 1, 9);
        fill(w, box, 1, 0, 10, 3, 0, 12, Blocks.farmland, 7);
        fill(w, box, 5, 0, 10, 7, 0, 12, Blocks.farmland, 7);
        fill(w, box, 4, 0, 10, 4, 0, 12, Blocks.water, 0);
        fill(w, box, 4, 1, 10, 4, 1, 12, Witchery.Blocks.CROP_ARTICHOKE, 4);
        fill(w, box, 1, 1, 10, 3, 1, 10, Witchery.Blocks.CROP_BELLADONNA, 4);
        fill(w, box, 5, 1, 10, 7, 1, 10, Witchery.Blocks.CROP_MANDRAKE, 4);
        fill(w, box, 1, 1, 11, 3, 1, 11, Witchery.Blocks.CROP_WOLFSBANE, 7);
        fill(w, box, 5, 1, 11, 7, 1, 11, Witchery.Blocks.CROP_WORMWOOD, 4);
        fill(w, box, 1, 1, 12, 3, 1, 12, Witchery.Blocks.CROP_GARLIC, 5);
        fill(w, box, 5, 1, 12, 7, 1, 12, Witchery.Blocks.CROP_GARLIC, 5);

        spawnVillagers(w, box, 4, 1, 4, 1);
    }

    @Override
    void extras(World w, Random r, StructureBoundingBox box) {}

    @Override
    protected int getVillagerType(int i) {
        return WVConfig.herbalistApothecary ? Config.instance().apothecaryID : 2;
    }
}
