package com.darkworld.coremod.mixin.world;

import com.darkworld.coremod.TallWorldHooks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Dimension-scoped height guard for the fixed 0..383 DarkBlades worlds.
 *
 * The vanilla implementation remains authoritative for every non-DarkBlades
 * dimension. This is intentionally a narrow first Mixin migration; the other
 * World and Chunk hooks remain on the existing transformer until migrated.
 */
@Mixin(World.class)
public abstract class TallWorldHeightMixin {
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
}
