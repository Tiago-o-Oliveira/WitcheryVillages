package noobanidus.mods.lootr.data;

import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import noobanidus.mods.lootr.tile.TileLootrChest;

/** One player's view of a Lootr chest. Wraps the array stored in {@link ChestData}, so edits are saved directly. */
public class LootrInventory implements IInventory {

    private final ChestData data;
    private final UUID owner;
    private final ItemStack[] items;
    private final World world;
    private final int x, y, z;
    private final UUID chestId;

    public LootrInventory(ChestData data, UUID owner, ItemStack[] items, TileLootrChest tile) {
        this.data = data;
        this.owner = owner;
        this.items = items;
        this.world = tile.getWorldObj();
        this.x = tile.xCoord;
        this.y = tile.yCoord;
        this.z = tile.zCoord;
        this.chestId = tile.getTileId();
    }

    public boolean isFor(TileLootrChest tile) {
        return tile.getWorldObj() == world && tile.xCoord == x && tile.yCoord == y && tile.zCoord == z;
    }

    private TileLootrChest getTile() {
        if (world == null) return null;
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileLootrChest && chestId.equals(((TileLootrChest) te).getTileId())) {
            return (TileLootrChest) te;
        }
        return null;
    }

    @Override
    public int getSizeInventory() {
        return ChestData.SIZE;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return items[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        if (items[slot] == null) return null;
        ItemStack result;
        if (items[slot].stackSize <= count) {
            result = items[slot];
            items[slot] = null;
        } else {
            result = items[slot].splitStack(count);
            if (items[slot].stackSize == 0) items[slot] = null;
        }
        markDirty();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        // Items stay in the chest when the GUI closes.
        return null;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        items[slot] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) stack.stackSize = getInventoryStackLimit();
        markDirty();
    }

    @Override
    public String getInventoryName() {
        return "container.lootr.chest";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public void markDirty() {
        data.markDirty();
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return getTile() != null && player.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D) <= 64.0D;
    }

    @Override
    public void openInventory() {
        TileLootrChest tile = getTile();
        if (tile != null) tile.onOpen();
    }

    @Override
    public void closeInventory() {
        markDirty();
        TileLootrChest tile = getTile();
        if (tile != null) tile.onClose(owner);
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return true;
    }

    /** Throwaway inventory used only as the target when rolling ChestGenHooks loot. */
    static final class Fill implements IInventory {

        private final ItemStack[] items;

        Fill(ItemStack[] items) {
            this.items = items;
        }

        @Override
        public int getSizeInventory() {
            return items.length;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return items[slot];
        }

        @Override
        public ItemStack decrStackSize(int slot, int count) {
            ItemStack s = items[slot];
            items[slot] = null;
            return s;
        }

        @Override
        public ItemStack getStackInSlotOnClosing(int slot) {
            return null;
        }

        @Override
        public void setInventorySlotContents(int slot, ItemStack stack) {
            items[slot] = stack;
        }

        @Override
        public String getInventoryName() {
            return "lootr_fill";
        }

        @Override
        public boolean hasCustomInventoryName() {
            return false;
        }

        @Override
        public int getInventoryStackLimit() {
            return 64;
        }

        @Override
        public void markDirty() {}

        @Override
        public boolean isUseableByPlayer(EntityPlayer player) {
            return false;
        }

        @Override
        public void openInventory() {}

        @Override
        public void closeInventory() {}

        @Override
        public boolean isItemValidForSlot(int slot, ItemStack stack) {
            return true;
        }
    }
}
