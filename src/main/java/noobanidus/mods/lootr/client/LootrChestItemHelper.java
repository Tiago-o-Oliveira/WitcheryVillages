package noobanidus.mods.lootr.client;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntityRendererChestHelper;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;

import noobanidus.mods.lootr.block.BlockLootrChest;
import noobanidus.mods.lootr.tile.TileLootrChest;

/** Renders Lootr chests as items; anything else goes to the previously installed helper. */
public class LootrChestItemHelper extends TileEntityRendererChestHelper {

    private final TileEntityRendererChestHelper parent;
    private final TileLootrChest dummy = new TileLootrChest();

    public LootrChestItemHelper(TileEntityRendererChestHelper parent) {
        this.parent = parent;
    }

    @Override
    public void renderChest(Block block, int meta, float partial) {
        if (block instanceof BlockLootrChest) {
            TileEntityRendererDispatcher.instance.renderTileEntityAt(dummy, 0.0D, 0.0D, 0.0D, 0.0F);
        } else {
            parent.renderChest(block, meta, partial);
        }
    }
}
