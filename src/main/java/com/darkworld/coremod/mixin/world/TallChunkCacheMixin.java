package com.darkworld.coremod.mixin.world;

import com.darkworld.coremod.TallWorldHooks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.ChunkCache;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes cached block/light reads observe TallChunkData in registered tall worlds.
 */
@Mixin(ChunkCache.class)
public abstract class TallChunkCacheMixin {
    @Shadow @Final private World world;

    @Inject(method = "getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getTallBlockState(BlockPos pos,
        CallbackInfoReturnable<IBlockState> callback) {
        IBlockState state = TallWorldHooks.getWorldBlockState(this.world, pos);
        if (state != null) callback.setReturnValue(state);
    }

    @Inject(method = "getLightForExt(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;)I",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getTallLightForExt(EnumSkyBlock type, BlockPos pos,
        CallbackInfoReturnable<Integer> callback) {
        int value = TallWorldHooks.getLightForExt(this.world, type, pos);
        if (value >= 0) callback.setReturnValue(value);
    }

    @Inject(method = "getLightFor(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;)I",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getTallLight(EnumSkyBlock type, BlockPos pos,
        CallbackInfoReturnable<Integer> callback) {
        int value = TallWorldHooks.getLightFor(this.world, type, pos);
        if (value >= 0) callback.setReturnValue(value);
    }
}
