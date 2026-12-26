package com.darkworld.coremod.mixin.world;

import com.darkworld.coremod.TallWorldHooks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Dimension-scoped height guard for the fixed 0..383 DarkBlades worlds.
 *
 * The vanilla implementation remains authoritative for every non-DarkBlades
 * dimension. The related Chunk, tick, cache and client-render hooks live in
 * their own narrowly scoped Mixins.
 */
@Mixin(World.class)
public abstract class TallWorldHeightMixin {
    @Inject(method = "isValid(Lnet/minecraft/util/math/BlockPos;)Z",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$extendValidBlockPositions(BlockPos pos,
        CallbackInfoReturnable<Boolean> callback) {
        int result = TallWorldHooks.isValidBlockPosition((World) (Object) this, pos);
        if (result >= 0) callback.setReturnValue(result != 0);
    }

    @Inject(
        method = "isOutsideBuildHeight(Lnet/minecraft/util/math/BlockPos;)Z",
        at = @At("HEAD"),
        cancellable = true,
        require = 1
    )
    private void darkblades$useTallBuildBounds(
        BlockPos pos,
        CallbackInfoReturnable<Boolean> callback
    ) {
        int result = TallWorldHooks.isOutsideBuildHeight((World) (Object) this, pos);
        if (result >= 0) {
            callback.setReturnValue(result != 0);
        }
    }

    @Inject(method = "checkLight(Lnet/minecraft/util/math/BlockPos;)Z",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$checkLight(BlockPos pos, CallbackInfoReturnable<Boolean> callback) {
        int value = TallWorldHooks.checkLight((World) (Object) this, pos);
        if (value >= 0) callback.setReturnValue(value != 0);
    }

    @Inject(method = "checkLightFor(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;)Z",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$checkLightFor(EnumSkyBlock type, BlockPos pos,
        CallbackInfoReturnable<Boolean> callback) {
        int value = TallWorldHooks.checkLightFor((World) (Object) this, type, pos);
        if (value >= 0) callback.setReturnValue(value != 0);
    }

    @Inject(method = "getLight(Lnet/minecraft/util/math/BlockPos;)I",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getLight(BlockPos pos, CallbackInfoReturnable<Integer> callback) {
        int value = TallWorldHooks.getLight((World) (Object) this, pos);
        if (value >= 0) callback.setReturnValue(value);
    }

    @Inject(method = "getLight(Lnet/minecraft/util/math/BlockPos;Z)I",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getLightWithNeighbors(BlockPos pos, boolean checkNeighbors,
        CallbackInfoReturnable<Integer> callback) {
        int value = TallWorldHooks.getLightWithNeighbors((World) (Object) this, pos, checkNeighbors);
        if (value >= 0) callback.setReturnValue(value);
    }

    @Inject(method = "canSeeSky(Lnet/minecraft/util/math/BlockPos;)Z",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$canSeeSky(BlockPos pos, CallbackInfoReturnable<Boolean> callback) {
        int value = TallWorldHooks.canSeeSky((World) (Object) this, pos);
        if (value >= 0) callback.setReturnValue(value != 0);
    }

    @Inject(method = "getCombinedLight(Lnet/minecraft/util/math/BlockPos;I)I",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getCombinedLight(BlockPos pos, int minimumBlockLight,
        CallbackInfoReturnable<Integer> callback) {
        int value = TallWorldHooks.getCombinedLight((World) (Object) this, pos, minimumBlockLight);
        if (value >= 0) callback.setReturnValue(value);
    }

    @Inject(method = "getActualHeight()I", at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getActualHeight(CallbackInfoReturnable<Integer> callback) {
        int value = TallWorldHooks.getActualHeight((World) (Object) this);
        if (value >= 0) callback.setReturnValue(value);
    }

    @ModifyConstant(method = "isAreaLoaded(IIIIIIZ)Z",
        constant = @Constant(intValue = 256), require = 1)
    private int darkblades$extendAreaLoadedHeight(int original) {
        return TallWorldHooks.getVerticalBuildHeight((World) (Object) this);
    }
}
