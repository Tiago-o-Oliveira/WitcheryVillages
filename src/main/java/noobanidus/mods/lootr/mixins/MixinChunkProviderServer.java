package noobanidus.mods.lootr.mixins;

import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import noobanidus.mods.lootr.world.LootrHooks;

/**
 * Marks the span of chunk population (terrain decoration, structures and every IWorldGenerator), so chests placed
 * anywhere during it can be found again, even in neighbouring chunks that were populated earlier.
 */
@Mixin(ChunkProviderServer.class)
public abstract class MixinChunkProviderServer {

    @Inject(method = "populate", at = @At("HEAD"))
    private void lootr$enterPopulate(IChunkProvider provider, int x, int z, CallbackInfo ci) {
        LootrHooks.enterPopulate();
    }

    @Inject(method = "populate", at = @At("RETURN"))
    private void lootr$exitPopulate(IChunkProvider provider, int x, int z, CallbackInfo ci) {
        LootrHooks.exitPopulate();
    }
}
