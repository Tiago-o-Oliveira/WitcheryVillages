package noobanidus.mods.lootr.data;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapStorage;
import net.minecraftforge.common.ChestGenHooks;

import noobanidus.mods.lootr.Lootr;
import noobanidus.mods.lootr.tile.TileLootrChest;
import noobanidus.mods.lootr.world.LootrHooks;

public final class LootrStorage {

    private static final Random RANDOM = new Random();

    private LootrStorage() {}

    private static World overworld() {
        return MinecraftServer.getServer()
            .worldServerForDimension(0);
    }

    public static ChestData getData(UUID chestId, boolean create) {
        World world = overworld();
        MapStorage storage = world.mapStorage;
        String key = ChestData.key(chestId);
        ChestData data = (ChestData) storage.loadData(ChestData.class, key);
        if (data == null && create) {
            // MapStorage doesn't create sub-folders itself, so make sure data/lootr/x/xy/ exists before it saves.
            File file = world.getSaveHandler()
                .getMapFileFromName(key);
            if (file != null && file.getParentFile() != null) file.getParentFile()
                .mkdirs();
            data = new ChestData(key);
            storage.setData(key, data);
        }
        return data;
    }

    /** Returns this player's inventory for the chest, rolling fresh loot the first time they open it. */
    public static LootrInventory getInventory(TileLootrChest tile, EntityPlayer player) {
        UUID playerId = player.getUniqueID();
        ChestData data = getData(tile.getTileId(), true);
        ItemStack[] items = data.get(playerId);
        if (items == null) {
            items = new ItemStack[ChestData.SIZE];
            fill(tile, items);
            data.put(playerId, items);
        }
        return new LootrInventory(data, playerId, items, tile);
    }

    private static void fill(TileLootrChest tile, ItemStack[] items) {
        String category = tile.getCategory();
        LootPool pool = tile.getPool();
        ItemStack[] reference = tile.getReference();
        LootrInventory.Fill target = new LootrInventory.Fill(items);
        boolean rolled = false;
        try {
            if (pool != null) {
                // The mod used its own, unregistered loot pool: roll our copy of it.
                pool.fill(RANDOM, target);
                rolled = true;
            } else if (category != null && LootrHooks.isRegistered(category)) {
                WeightedRandomChestContent[] items0 = ChestGenHooks.getItems(category, RANDOM);
                if (items0 != null && items0.length > 0) {
                    int count = ChestGenHooks.getCount(category, RANDOM);
                    WeightedRandomChestContent.generateChestContents(RANDOM, items0, target, count);
                    rolled = true;
                }
            }
        } catch (RuntimeException e) {
            Lootr.LOG.error("Failed to roll loot (category '{}') for chest {}", category, tile.getTileId(), e);
            java.util.Arrays.fill(items, null);
            rolled = false;
        }
        // Nothing to roll (unknown or emptied category, or a chest filled by hand): hand out a copy of the original.
        if (!rolled && reference != null) {
            for (int i = 0; i < items.length && i < reference.length; i++) {
                if (reference[i] != null) items[i] = reference[i].copy();
            }
        }
    }

    /** Removes the given player's inventory from every Lootr chest in this save. */
    public static int clearPlayer(UUID player) {
        int cleared = 0;
        for (String key : allKeys()) {
            ChestData data = (ChestData) overworld().mapStorage.loadData(ChestData.class, key);
            if (data != null && data.remove(player)) cleared++;
        }
        return cleared;
    }

    private static List<String> allKeys() {
        List<String> keys = new ArrayList<>();
        File marker = overworld().getSaveHandler()
            .getMapFileFromName("lootr");
        if (marker == null || marker.getParentFile() == null) return keys;
        collect(new File(marker.getParentFile(), "lootr"), keys);
        return keys;
    }

    private static void collect(File dir, List<String> keys) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) collect(f, keys);
            else if (f.getName()
                .endsWith(".dat")) {
                    String id = f.getName()
                        .substring(
                            0,
                            f.getName()
                                .length() - 4);
                    try {
                        keys.add(ChestData.key(UUID.fromString(id)));
                    } catch (IllegalArgumentException ignored) {}
                }
        }
    }
}
