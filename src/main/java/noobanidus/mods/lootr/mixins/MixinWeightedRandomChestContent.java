package noobanidus.mods.lootr.mixins;

import java.util.Random;

import net.minecraft.inventory.IInventory;
import net.minecraft.util.WeightedRandomChestContent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import noobanidus.mods.lootr.world.LootrHooks;

@Mixin(WeightedRandomChestContent.class)
public abstract class MixinWeightedRandomChestContent {

    @Inject(method = "generateChestContents", at = @At("HEAD"))
    private static void lootr$tagChest(Random rand, WeightedRandomChestContent[] items, IInventory inventory, int count,
        CallbackInfo ci) {
        LootrHooks.onGenerateChestContents(items, inventory);
    }
}
