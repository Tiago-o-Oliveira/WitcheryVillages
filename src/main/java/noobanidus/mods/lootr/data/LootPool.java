package noobanidus.mods.lootr.data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.util.Constants;

/**
 * A loot pool copied from a {@link ChestGenHooks} instance that was never registered with Forge.
 *
 * <p>
 * Some mods (Runic Dungeons, for example) build their own {@code new ChestGenHooks(name, items, min, max)} and roll it
 * directly. Looking that category up later with {@link ChestGenHooks#getInfo} would only give an empty pool, so Lootr
 * keeps a copy of the entries on the chest and rolls that copy for each player instead.
 */
public final class LootPool {

    public static final String INLINE_CATEGORY = "lootr:inline";

    private final WeightedRandomChestContent[] entries;
    private final int min;
    private final int max;

    private LootPool(WeightedRandomChestContent[] entries, int min, int max) {
        this.entries = entries;
        this.min = min;
        this.max = max;
    }

    /**
     * Copies the pool, or returns null if it can't be copied faithfully: subclasses of WeightedRandomChestContent
     * (enchanted books, mod-specific generators) generate their items in code, which a plain copy would lose.
     */
    public static LootPool of(Collection<WeightedRandomChestContent> contents, int min, int max) {
        if (contents == null || contents.isEmpty()) return null;
        List<WeightedRandomChestContent> copy = new ArrayList<>(contents.size());
        for (WeightedRandomChestContent c : contents) {
            if (c == null || c.theItemId == null) continue;
            if (c.getClass() != WeightedRandomChestContent.class) return null;
            copy.add(
                new WeightedRandomChestContent(
                    c.theItemId.copy(),
                    c.theMinimumChanceToGenerateItem,
                    c.theMaximumChanceToGenerateItem,
                    c.itemWeight));
        }
        if (copy.isEmpty()) return null;
        return new LootPool(copy.toArray(new WeightedRandomChestContent[0]), min, max);
    }

    public int size() {
        return entries.length;
    }

    /** Rolls the pool into the inventory, the same way the original mod filled its chest. */
    public void fill(Random rand, IInventory target) {
        ChestGenHooks hooks = new ChestGenHooks(INLINE_CATEGORY, entries, min, max);
        WeightedRandomChestContent.generateChestContents(rand, hooks.getItems(rand), target, hooks.getCount(rand));
    }

    public NBTTagCompound write() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("Min", min);
        tag.setInteger("Max", max);
        NBTTagList list = new NBTTagList();
        for (WeightedRandomChestContent c : entries) {
            NBTTagCompound t = new NBTTagCompound();
            c.theItemId.writeToNBT(t);
            t.setInteger("LMin", c.theMinimumChanceToGenerateItem);
            t.setInteger("LMax", c.theMaximumChanceToGenerateItem);
            t.setInteger("LWeight", c.itemWeight);
            list.appendTag(t);
        }
        tag.setTag("Entries", list);
        return tag;
    }

    public static LootPool read(NBTTagCompound tag) {
        NBTTagList list = tag.getTagList("Entries", Constants.NBT.TAG_COMPOUND);
        List<WeightedRandomChestContent> entries = new ArrayList<>();
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound t = list.getCompoundTagAt(i);
            ItemStack stack = ItemStack.loadItemStackFromNBT(t);
            if (stack == null) continue; // item no longer exists (mod removed)
            entries.add(
                new WeightedRandomChestContent(stack, t.getInteger("LMin"), t.getInteger("LMax"), t.getInteger("LWeight")));
        }
        if (entries.isEmpty()) return null;
        return new LootPool(entries.toArray(new WeightedRandomChestContent[0]), tag.getInteger("Min"), tag.getInteger("Max"));
    }
}
