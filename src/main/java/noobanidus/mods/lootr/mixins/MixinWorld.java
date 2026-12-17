package noobanidus.mods.lootr.mixins;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import noobanidus.mods.lootr.world.LootrHooks;

/** Notices every chest tile entity that appears while a chunk is being populated. */
@Mixin(World.class)
public abstract class MixinWorld {

    @Inject(method = "setTileEntity", at = @At("HEAD"))
    private void lootr$onSetTileEntity(int x, int y, int z, TileEntity tile, CallbackInfo ci) {
        LootrHooks.onSetTileEntity((World) (Object) this, x, y, z, tile);
    }
}
