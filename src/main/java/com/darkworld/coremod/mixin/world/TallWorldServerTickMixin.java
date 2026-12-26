package com.darkworld.coremod.mixin.world;

import com.darkworld.coremod.TallWorldHooks;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Supplies the fixed-height section array to the vanilla server random-tick loop.
 */
@Mixin(WorldServer.class)
public abstract class TallWorldServerTickMixin {
    @Redirect(
        method = "updateBlocks()V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/chunk/Chunk;getBlockStorageArray()[Lnet/minecraft/world/chunk/storage/ExtendedBlockStorage;"
        ),
        require = 1
    )
    private ExtendedBlockStorage[] darkblades$useTallRandomTickSections(Chunk chunk) {
        return TallWorldHooks.getTickStorageArray(chunk);
    }
}
