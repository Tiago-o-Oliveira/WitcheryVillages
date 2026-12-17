package noobanidus.mods.lootr.mixins;

import java.util.ArrayList;
import java.util.Random;

import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import noobanidus.mods.lootr.world.LootrHooks;

/** Remembers which category (and which pool) produced each item array, so the chest it fills can be tagged. */
@Mixin(value = ChestGenHooks.class, remap = false)
public abstract class MixinChestGenHooks {

    @Shadow
    private String category;

    @Shadow
    private ArrayList<WeightedRandomChestContent> contents;

    @Inject(method = "getItems(Ljava/util/Random;)[Lnet/minecraft/util/WeightedRandomChestContent;", at = @At("RETURN"))
    private void lootr$recordCategory(Random rnd, CallbackInfoReturnable<WeightedRandomChestContent[]> cir) {
        LootrHooks.recordItems((ChestGenHooks) (Object) this, cir.getReturnValue(), this.category, this.contents);
    }
}
