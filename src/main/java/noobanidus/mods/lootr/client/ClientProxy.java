package noobanidus.mods.lootr.client;

import net.minecraft.client.renderer.tileentity.TileEntityRendererChestHelper;

import cpw.mods.fml.client.registry.ClientRegistry;
import noobanidus.mods.lootr.CommonProxy;
import noobanidus.mods.lootr.tile.TileLootrChest;

public class ClientProxy extends CommonProxy {

    @Override
    public void init() {
        ClientRegistry.bindTileEntitySpecialRenderer(TileLootrChest.class, new LootrChestRenderer());
    }

    @Override
    public void postInit() {
        // Chain onto whatever helper is installed (Iron Chests and others replace it too).
        TileEntityRendererChestHelper.instance = new LootrChestItemHelper(TileEntityRendererChestHelper.instance);
    }
}
