package com.darkworld.coremod.mixin.client;

import com.darkworld.coremod.TallWorldHooks;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Makes render-chunk vertical offset checks use the active world's height.
 */
@Mixin(RenderGlobal.class)
public abstract class TallRenderGlobalMixin {
    @Shadow @Final private WorldClient world;

    @ModifyConstant(
        method = "getRenderChunkOffset(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/client/renderer/chunk/RenderChunk;Lnet/minecraft/util/EnumFacing;)Lnet/minecraft/client/renderer/chunk/RenderChunk;",
        constant = @Constant(intValue = 256),
        require = 1
    )
    private int darkblades$extendRenderChunkVerticalBounds(int vanillaHeight) {
        return TallWorldHooks.getVerticalBuildHeight(this.world);
    }
}
