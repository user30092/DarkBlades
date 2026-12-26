package com.darkworld.coremod.mixin.client;

import com.darkworld.coremod.TallWorldHooks;
import net.minecraft.client.renderer.ViewFrustum;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Gives vanilla's circular render-chunk array the fixed 24-section tall range.
 */
@Mixin(ViewFrustum.class)
public abstract class TallViewFrustumMixin {
    @Shadow @Final protected World world;

    @ModifyConstant(method = "setCountChunksXYZ(I)V",
        constant = @Constant(intValue = 16), require = 1)
    private int darkblades$extendVerticalRenderSections(int vanillaCount) {
        int count = TallWorldHooks.getVerticalRenderSectionCount(this.world);
        return count > 0 ? count : vanillaCount;
    }
}
