package witcheryvillages.world;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;

import com.emoniph.witchery.Witchery;
import com.emoniph.witchery.item.ItemGeneral;

import witcheryvillages.WitcheryVillages;

/** Chest contents, built on first use (Witchery's items exist by then). */
final class Loot {

    private Loot() {}

    private static WeightedRandomChestContent[] herbalist, lodge, shrine;

    private static final class Builder {

        final List<WeightedRandomChestContent> list = new ArrayList<>();

        Builder add(ItemGeneral.SubItem sub, int min, int max, int weight) {
            try {
                if (sub != null) list.add(new WeightedRandomChestContent(sub.createStack(), min, max, weight));
            } catch (RuntimeException e) {
                WitcheryVillages.LOGGER.debug("Skipping loot entry", e);
            }
            return this;
        }

        Builder add(Item item, int min, int max, int weight) {
            if (item != null) list.add(new WeightedRandomChestContent(new ItemStack(item), min, max, weight));
            return this;
        }

        WeightedRandomChestContent[] build() {
            return list.toArray(new WeightedRandomChestContent[0]);
        }
    }

    private static ItemGeneral g() {
        return Witchery.Items.GENERIC;
    }

    static WeightedRandomChestContent[] herbalist() {
        if (herbalist == null) {
            ItemGeneral g = g();
            herbalist = new Builder().add(g.itemBelladonnaFlower, 1, 4, 10)
                .add(g.itemMandrakeRoot, 1, 3, 10)
                .add(g.itemWolfsbane, 1, 3, 8)
                .add(g.itemWormwood, 1, 3, 8)
                .add(g.itemArtichoke, 1, 3, 6)
                .add(g.itemRowanBerries, 2, 5, 8)
                .add(g.itemAshWood, 2, 6, 8)
                .add(g.itemEmptyClayJar, 2, 6, 10)
                .add(g.itemQuicklime, 1, 4, 6)
                .add(g.itemGypsum, 1, 4, 6)
                .add(g.itemWhiffOfMagic, 1, 2, 4)
                .add(g.itemOdourOfPurity, 1, 2, 4)
                .add(g.itemBreathOfTheGoddess, 1, 2, 3)
                .add(g.itemHintOfRebirth, 1, 1, 2)
                .add(g.itemBookHerbology, 1, 1, 2)
                .add(g.itemBookOven, 1, 1, 2)
                .add(g.itemBookDistilling, 1, 1, 2)
                .add(Witchery.Items.SEEDS_BELLADONNA, 1, 4, 8)
                .add(Witchery.Items.SEEDS_MANDRAKE, 1, 4, 8)
                .add(Witchery.Items.SEEDS_WOLFSBANE, 1, 3, 6)
                .add(Witchery.Items.SEEDS_WORMWOOD, 1, 3, 6)
                .add(Witchery.Items.SEEDS_GARLIC, 1, 4, 6)
                .add(Witchery.Items.SEEDS_ARTICHOKE, 1, 3, 5)
                .add(Witchery.Items.SEEDS_SNOWBELL, 1, 2, 3)
                .add(Witchery.Items.CHALK_RITUAL, 1, 1, 3)
                .add(Items.glass_bottle, 2, 6, 6)
                .build();
        }
        return herbalist;
    }

    static WeightedRandomChestContent[] lodge() {
        if (lodge == null) {
            ItemGeneral g = g();
            lodge = new Builder().add(g.itemWoodenStake, 1, 3, 10)
                .add(g.itemBoltStake, 4, 12, 8)
                .add(g.itemBoltSilver, 2, 8, 6)
                .add(g.itemBoltHoly, 2, 6, 4)
                .add(g.itemSilverDust, 1, 4, 8)
                .add(g.itemWolfsbane, 1, 4, 8)
                .add(g.itemVampireBookPage, 1, 1, 3)
                .add(Witchery.Items.SEEDS_GARLIC, 2, 5, 8)
                .add(Witchery.Items.SEEDS_WOLFSBANE, 1, 3, 6)
                .add(Witchery.Items.CROSSBOW_PISTOL, 1, 1, 2)
                .add(Witchery.Items.SILVER_SWORD, 1, 1, 2)
                .add(Witchery.Items.HUNTER_HAT, 1, 1, 2)
                .add(Witchery.Items.HUNTER_COAT, 1, 1, 2)
                .add(Witchery.Items.HUNTER_LEGS, 1, 1, 2)
                .add(Witchery.Items.HUNTER_BOOTS, 1, 1, 2)
                .add(Items.arrow, 4, 12, 8)
                .add(Items.leather, 1, 4, 6)
                .add(Items.cooked_beef, 1, 4, 6)
                .add(Items.cooked_porkchop, 1, 4, 6)
                .build();
        }
        return lodge;
    }

    static WeightedRandomChestContent[] shrine() {
        if (shrine == null) {
            ItemGeneral g = g();
            shrine = new Builder().add(g.itemTearOfTheGoddess, 1, 1, 2)
                .add(g.itemBreathOfTheGoddess, 1, 2, 4)
                .add(g.itemOdourOfPurity, 1, 2, 5)
                .add(g.itemDropOfLuck, 1, 1, 2)
                .add(g.itemRowanBerries, 2, 5, 8)
                .add(g.itemAttunedStone, 1, 1, 2)
                .add(g.itemCandelabra, 1, 1, 3)
                .add(Items.gold_nugget, 1, 5, 8)
                .add(Items.bread, 1, 3, 6)
                .add(Items.apple, 1, 3, 6)
                .add(Items.emerald, 1, 2, 3)
                .build();
        }
        return shrine;
    }
}
