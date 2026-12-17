package witcheryvillages.world;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureVillagePieces;

import com.emoniph.witchery.Witchery;
import com.emoniph.witchery.entity.EntityVillageGuard;

import witcheryvillages.WVConfig;

/**
 * A log cabin (9 x 7, gable roof) with a porch, bunks, a chest of werewolf and vampire hunting gear, weapons on the
 * wall, and Witchery village guards.
 */
public class HuntersLodge extends WVPiece {

    public HuntersLodge() {}

    public HuntersLodge(StructureVillagePieces.Start start, int type) {
        super(start, type);
    }

    @Override
    Size size() {
        return new Size(9, 9, 9);
    }

    @Override
    void build(World w, Random r, StructureBoundingBox box) {
        Block planks = Blocks.planks, log = Blocks.log, cobble = Blocks.cobblestone, stairs = Blocks.oak_stairs;

        air(w, box, 0, 1, 0, 8, 8, 8);
        for (int x = 0; x <= 8; x++) for (int z = 0; z <= 8; z++) func_151554_b(w, cobble, 0, x, -1, z, box);

        fill(w, box, 0, 0, 0, 8, 0, 8, cobble, 0);
        fill(w, box, 1, 0, 2, 7, 0, 6, planks, 0);

        // log walls: logs lie along each wall, upright at the corners
        fill(w, box, 0, 1, 1, 8, 3, 1, log, logX());
        fill(w, box, 0, 1, 7, 8, 3, 7, log, logX());
        fill(w, box, 0, 1, 1, 0, 3, 7, log, logZ());
        fill(w, box, 8, 1, 1, 8, 3, 7, log, logZ());
        for (int x : new int[] { 0, 8 }) for (int z : new int[] { 1, 7 }) fill(w, box, x, 1, z, x, 3, z, log, 0);
        air(w, box, 1, 1, 2, 7, 3, 6);

        set(w, box, Blocks.glass_pane, 0, 2, 2, 1);
        set(w, box, Blocks.glass_pane, 0, 6, 2, 1);
        set(w, box, Blocks.glass_pane, 0, 0, 2, 4);
        set(w, box, Blocks.glass_pane, 0, 8, 2, 4);
        door(w, box, r, 4, 1, 1);

        // roof
        for (int j = 0; j <= 3; j++) {
            for (int x = 0; x <= 8; x++) {
                set(w, box, stairs, stairs(stairs, 3), x, 4 + j, j);
                set(w, box, stairs, stairs(stairs, 2), x, 4 + j, 8 - j);
            }
            fill(w, box, 0, 4 + j, 1 + j, 0, 4 + j, 7 - j, planks, 0);
            fill(w, box, 8, 4 + j, 1 + j, 8, 4 + j, 7 - j, planks, 0);
        }
        fill(w, box, 0, 8, 4, 8, 8, 4, planks, 0);

        // porch posts with torches
        for (int x : new int[] { 1, 7 }) {
            set(w, box, Blocks.fence, 0, x, 1, 0);
            set(w, box, Blocks.torch, 5, x, 2, 0);
        }

        // inside
        bed(w, box, 6, 1, 5, 0, 1);
        bed(w, box, 7, 1, 5, 0, 1);
        set(w, box, Blocks.furnace, facing(1, 0), 1, 1, 4);
        set(w, box, Blocks.crafting_table, 0, 1, 1, 5);
        chest(w, box, r, 1, 1, 6, Loot.lodge(), 6);
        set(w, box, Blocks.fence, 0, 4, 1, 4);
        set(w, box, Blocks.torch, 5, 4, 2, 4);
        set(w, box, Witchery.Blocks.GARLIC_GARLAND, facing(0, 1), 4, 3, 2);
        set(w, box, Witchery.Blocks.CANDELABRA, 0, 7, 1, 2);
    }

    @Override
    void extras(World w, Random r, StructureBoundingBox box) {
        frame(w, box, 3, 2, 6, 0, -1, new ItemStack(Witchery.Items.SILVER_SWORD));
        frame(w, box, 5, 2, 6, 0, -1, Witchery.Items.GENERIC.itemWoodenStake.createStack());
        for (int i = 0; i < WVConfig.lodgeGuards; i++) spawn(w, box, new EntityVillageGuard(w), 3 + i % 3, 1, 3);
    }
}
