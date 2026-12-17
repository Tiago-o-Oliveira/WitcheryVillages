package noobanidus.mods.lootr.block;

import java.util.Random;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import noobanidus.mods.lootr.Lootr;
import noobanidus.mods.lootr.LootrConfig;
import noobanidus.mods.lootr.data.LootrStorage;
import noobanidus.mods.lootr.tile.TileLootrChest;

public class BlockLootrChest extends BlockContainer {

    public final boolean trapped;

    public BlockLootrChest(boolean trapped) {
        super(Material.wood);
        this.trapped = trapped;
        setHardness(2.5F);
        setStepSound(soundTypeWood);
        setCreativeTab(Lootr.TAB);
        setBlockBounds(0.0625F, 0.0F, 0.0625F, 0.9375F, 0.875F, 0.9375F);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    /** Same render type as the vanilla chest: drawn by the tile entity renderer, items via ChestItemRenderHelper. */
    @Override
    public int getRenderType() {
        return 22;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon("planks_oak");
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileLootrChest();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        int dir = MathHelper.floor_double((double) (placer.rotationYaw * 4.0F / 360.0F) + 0.5D) & 3;
        int meta = dir == 0 ? 2 : dir == 1 ? 5 : dir == 2 ? 3 : 4;
        world.setBlockMetadataWithNotify(x, y, z, meta, 3);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx, float hy,
        float hz) {
        if (world.isRemote) return true;
        TileEntity te = world.getTileEntity(x, y, z);
        if (!(te instanceof TileLootrChest)) return true;
        TileLootrChest chest = (TileLootrChest) te;

        if (player.isSneaking()) {
            // Sneak + right-click shows the chest as unopened again for this player (cosmetic only).
            chest.removeOpener(player.getUniqueID());
            return true;
        }
        if (world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN)) return true;

        player.displayGUIChest(LootrStorage.getInventory(chest, player));
        chest.markDirty(); // make sure a freshly generated chest id is saved with the chunk
        return true;
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return Item.getItemFromBlock(trapped ? Blocks.trapped_chest : Blocks.chest);
    }

    @Override
    public float getExplosionResistance(Entity exploder, World world, int x, int y, int z, double ex, double ey,
        double ez) {
        if (LootrConfig.BLAST_IMMUNE) return Float.MAX_VALUE;
        if (LootrConfig.BLAST_RESISTANT) return 16.0F;
        return super.getExplosionResistance(exploder, world, x, y, z, ex, ey, ez);
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return LootrConfig.ZERO_COMPARATOR ? 0 : 1;
    }

    @Override
    public boolean canProvidePower() {
        return trapped;
    }

    @Override
    public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
        if (!trapped) return 0;
        TileEntity te = world.getTileEntity(x, y, z);
        if (!(te instanceof TileLootrChest)) return 0;
        return MathHelper.clamp_int(((TileLootrChest) te).numPlayersUsing, 0, 15);
    }

    @Override
    public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int side) {
        return side == 1 ? isProvidingWeakPower(world, x, y, z, side) : 0;
    }
}
