package noobanidus.mods.lootr.tile;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.Constants;

import noobanidus.mods.lootr.data.LootPool;
import noobanidus.mods.lootr.data.LootrInventory;

/**
 * A Lootr chest. Deliberately NOT an IInventory: the real contents live per player in {@link
 * noobanidus.mods.lootr.data.ChestData}, so hoppers, pipes and storage networks can't touch it.
 */
public class TileLootrChest extends TileEntity {

    private UUID tileId;
    /** ChestGenHooks category to roll for each player, or null. */
    private String category;
    /** Loot pool copied from a mod's private ChestGenHooks, rolled for each player instead of the category. */
    private LootPool pool;
    /** Fixed contents copied to each player when the chest wasn't filled through ChestGenHooks, or null. */
    private ItemStack[] reference;
    private final Set<UUID> openers = new HashSet<>();

    public float lidAngle;
    public float prevLidAngle;
    public int numPlayersUsing;
    private int ticksSinceSync;

    public UUID getTileId() {
        if (tileId == null) tileId = UUID.randomUUID();
        return tileId;
    }

    public String getCategory() {
        return category;
    }

    public LootPool getPool() {
        return pool;
    }

    public ItemStack[] getReference() {
        return reference;
    }

    public void setSource(String category, LootPool pool, ItemStack[] reference) {
        this.category = category;
        this.pool = pool;
        this.reference = reference;
        getTileId();
        markDirty();
    }

    public Set<UUID> getOpeners() {
        return openers;
    }

    public boolean isOpenedBy(UUID player) {
        return player != null && openers.contains(player);
    }

    public void removeOpener(UUID player) {
        if (openers.remove(player)) sync();
    }

    // ---- opening / closing, called from LootrInventory ----

    public void onOpen() {
        if (numPlayersUsing < 0) numPlayersUsing = 0;
        ++numPlayersUsing;
        signalOpenCount();
    }

    public void onClose(UUID player) {
        --numPlayersUsing;
        signalOpenCount();
        if (player != null && openers.add(player)) sync();
    }

    private void signalOpenCount() {
        if (worldObj == null) return;
        worldObj.addBlockEvent(xCoord, yCoord, zCoord, getBlockType(), 1, numPlayersUsing);
        worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
        worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord - 1, zCoord, getBlockType());
    }

    private void sync() {
        markDirty();
        if (worldObj != null && !worldObj.isRemote) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public void updateEntity() {
        super.updateEntity();
        ++ticksSinceSync;
        if (!worldObj.isRemote && numPlayersUsing != 0 && (ticksSinceSync + xCoord + yCoord + zCoord) % 200 == 0) {
            numPlayersUsing = countPlayersUsing();
        }

        prevLidAngle = lidAngle;
        if (numPlayersUsing > 0 && lidAngle == 0.0F) {
            worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.chestopen", 0.5F,
                worldObj.rand.nextFloat() * 0.1F + 0.9F);
        }
        if (numPlayersUsing == 0 && lidAngle > 0.0F || numPlayersUsing > 0 && lidAngle < 1.0F) {
            float before = lidAngle;
            lidAngle += numPlayersUsing > 0 ? 0.1F : -0.1F;
            if (lidAngle > 1.0F) lidAngle = 1.0F;
            if (lidAngle < 0.5F && before >= 0.5F) {
                worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, "random.chestclosed", 0.5F,
                    worldObj.rand.nextFloat() * 0.1F + 0.9F);
            }
            if (lidAngle < 0.0F) lidAngle = 0.0F;
        }
    }

    @SuppressWarnings("unchecked")
    private int countPlayersUsing() {
        float r = 5.0F;
        List<EntityPlayer> players = worldObj.getEntitiesWithinAABB(
            EntityPlayer.class,
            AxisAlignedBB
                .getBoundingBox(xCoord - r, yCoord - r, zCoord - r, xCoord + 1 + r, yCoord + 1 + r, zCoord + 1 + r));
        int n = 0;
        for (EntityPlayer p : players) {
            if (p.openContainer instanceof ContainerChest) {
                IInventory inv = ((ContainerChest) p.openContainer).getLowerChestInventory();
                if (inv instanceof LootrInventory && ((LootrInventory) inv).isFor(this)) n++;
            }
        }
        return n;
    }

    @Override
    public boolean receiveClientEvent(int id, int type) {
        if (id == 1) {
            numPlayersUsing = type;
            return true;
        }
        return super.receiveClientEvent(id, type);
    }

    // ---- NBT ----

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (tag.hasKey("LootrIdMost")) tileId = new UUID(tag.getLong("LootrIdMost"), tag.getLong("LootrIdLeast"));
        category = tag.hasKey("LootrCategory", Constants.NBT.TAG_STRING) ? tag.getString("LootrCategory") : null;
        pool = tag.hasKey("LootrPool", Constants.NBT.TAG_COMPOUND) ? LootPool.read(tag.getCompoundTag("LootrPool"))
            : null;
        if (tag.hasKey("LootrReference", Constants.NBT.TAG_LIST)) {
            reference = readItems(tag.getTagList("LootrReference", Constants.NBT.TAG_COMPOUND), tag.getInteger("LootrReferenceSize"));
        } else {
            reference = null;
        }
        readOpeners(tag);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        UUID id = getTileId();
        tag.setLong("LootrIdMost", id.getMostSignificantBits());
        tag.setLong("LootrIdLeast", id.getLeastSignificantBits());
        if (category != null) tag.setString("LootrCategory", category);
        if (pool != null) tag.setTag("LootrPool", pool.write());
        if (reference != null) {
            tag.setTag("LootrReference", writeItems(reference));
            tag.setInteger("LootrReferenceSize", reference.length);
        }
        writeOpeners(tag);
    }

    private void readOpeners(NBTTagCompound tag) {
        openers.clear();
        NBTTagList list = tag.getTagList("LootrOpeners", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound t = list.getCompoundTagAt(i);
            openers.add(new UUID(t.getLong("M"), t.getLong("L")));
        }
    }

    private void writeOpeners(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (UUID u : openers) {
            NBTTagCompound t = new NBTTagCompound();
            t.setLong("M", u.getMostSignificantBits());
            t.setLong("L", u.getLeastSignificantBits());
            list.appendTag(t);
        }
        tag.setTag("LootrOpeners", list);
    }

    /** Clients only need the opener list (for the opened/unopened texture). */
    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeOpeners(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        readOpeners(pkt.func_148857_g());
    }

    public static NBTTagList writeItems(ItemStack[] items) {
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < items.length; i++) {
            if (items[i] != null) {
                NBTTagCompound t = new NBTTagCompound();
                t.setShort("Slot", (short) i);
                items[i].writeToNBT(t);
                list.appendTag(t);
            }
        }
        return list;
    }

    public static ItemStack[] readItems(NBTTagList list, int size) {
        ItemStack[] items = new ItemStack[Math.max(size, 27)];
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound t = list.getCompoundTagAt(i);
            int slot = t.getShort("Slot");
            if (slot >= 0 && slot < items.length) items[slot] = ItemStack.loadItemStackFromNBT(t);
        }
        return items;
    }
}
