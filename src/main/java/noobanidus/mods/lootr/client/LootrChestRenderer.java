package noobanidus.mods.lootr.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import noobanidus.mods.lootr.tile.TileLootrChest;

public class LootrChestRenderer extends TileEntitySpecialRenderer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("lootr", "textures/entity/chest.png");
    private static final ResourceLocation OPENED = new ResourceLocation("lootr", "textures/entity/chest_opened.png");
    private final ModelChest model = new ModelChest();

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        TileLootrChest chest = (TileLootrChest) te;
        int meta = chest.hasWorldObj() ? chest.getBlockMetadata() : 0;

        Minecraft mc = Minecraft.getMinecraft();
        boolean opened = chest.hasWorldObj() && mc.thePlayer != null && chest.isOpenedBy(mc.thePlayer.getUniqueID());
        bindTexture(opened ? OPENED : TEXTURE);

        GL11.glPushMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glTranslatef((float) x, (float) y + 1.0F, (float) z + 1.0F);
        GL11.glScalef(1.0F, -1.0F, -1.0F);
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        int angle = meta == 2 ? 180 : meta == 4 ? 90 : meta == 5 ? -90 : 0;
        GL11.glRotatef((float) angle, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);

        float lid = chest.prevLidAngle + (chest.lidAngle - chest.prevLidAngle) * partial;
        lid = 1.0F - lid;
        lid = 1.0F - lid * lid * lid;
        model.chestLid.rotateAngleX = -(lid * (float) Math.PI / 2.0F);
        model.renderAll();

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
