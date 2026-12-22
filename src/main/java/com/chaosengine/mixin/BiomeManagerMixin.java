package com.chaosengine.mixin;

import com.chaosengine.compatibility.ChaosBiomeHook;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Server-side biome queries return the configured biome while the modifier is active. */
@Mixin(BiomeManager.class)
public abstract class BiomeManagerMixin {
    @Inject(method = "getBiome(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;",
            at = @At("HEAD"), cancellable = true)
    private void chaosForcedBiomePos(BlockPos pos, CallbackInfoReturnable<Holder<Biome>> cir) {
        Holder<Biome> forced = ChaosBiomeHook.current();
        if (forced != null) cir.setReturnValue(forced);
    }

    @Inject(method = "getBiome(III)Lnet/minecraft/core/Holder;",
            at = @At("HEAD"), cancellable = true)
    private void chaosForcedBiomeCoords(int x, int y, int z, CallbackInfoReturnable<Holder<Biome>> cir) {
        Holder<Biome> forced = ChaosBiomeHook.current();
        if (forced != null) cir.setReturnValue(forced);
    }
}
