package noobanidus.mods.lootr.data;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.common.util.Constants;

import noobanidus.mods.lootr.tile.TileLootrChest;

/** Every player's private inventory for one Lootr chest. Saved as data/lootr/x/xy/&lt;chest-uuid&gt;.dat */
public class ChestData extends WorldSavedData {

    public static final int SIZE = 27;
    private final Map<UUID, ItemStack[]> inventories = new HashMap<>();

    public ChestData(String name) {
        super(name);
    }

    public static String key(UUID chestId) {
        String s = chestId.toString();
        return "lootr/" + s.charAt(0) + "/" + s.substring(0, 2) + "/" + s;
    }

    public ItemStack[] get(UUID player) {
        return inventories.get(player);
    }

    public void put(UUID player, ItemStack[] items) {
        inventories.put(player, items);
        markDirty();
    }

    public boolean remove(UUID player) {
        if (inventories.remove(player) != null) {
            markDirty();
            return true;
        }
        return false;
    }

    public void clearAll() {
        inventories.clear();
        markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        inventories.clear();
        NBTTagList list = tag.getTagList("inventories", Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound t = list.getCompoundTagAt(i);
            UUID id = new UUID(t.getLong("M"), t.getLong("L"));
            inventories.put(
                id,
                TileLootrChest.readItems(t.getTagList("items", Constants.NBT.TAG_COMPOUND), t.getInteger("size")));
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<UUID, ItemStack[]> e : inventories.entrySet()) {
            NBTTagCompound t = new NBTTagCompound();
            t.setLong("M", e.getKey().getMostSignificantBits());
            t.setLong("L", e.getKey().getLeastSignificantBits());
            t.setInteger("size", e.getValue().length);
            t.setTag("items", TileLootrChest.writeItems(e.getValue()));
            list.appendTag(t);
        }
        tag.setTag("inventories", list);
    }
}
