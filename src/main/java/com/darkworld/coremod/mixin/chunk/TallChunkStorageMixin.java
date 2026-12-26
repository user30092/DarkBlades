package com.darkworld.coremod.mixin.chunk;

import com.darkworld.coremod.TallWorldHooks;
import java.util.Arrays;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.ClassInheritanceMultiMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Routes the vanilla Chunk facade to DarkBlades' fixed 24-section capability.
 * Vanilla dimensions and unsupported coordinates retain vanilla behaviour.
 */
@Mixin(Chunk.class)
public abstract class TallChunkStorageMixin {

    @org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final
    @org.spongepowered.asm.mixin.Mutable
    private ClassInheritanceMultiMap<Entity>[] entityLists;

    @Inject(method = "<init>(Lnet/minecraft/world/World;II)V",
        at = @At("RETURN"), require = 1)
    private void darkblades$expandEntitySections(World world, int chunkX, int chunkZ, CallbackInfo callback) {
        darkblades$ensureEntitySections(world);
    }

    // ChunkProviderServer and the Anvil loader can construct chunks directly
    // with a ChunkPrimer, bypassing the three-argument convenience constructor.
    // Inject both overloads; the helper is idempotent if one delegates to the other.
    @Inject(method = "<init>(Lnet/minecraft/world/World;IILnet/minecraft/world/chunk/ChunkPrimer;)V",
        at = @At("RETURN"), require = 1)
    private void darkblades$expandGeneratedEntitySections(World world, int chunkX, int chunkZ,
                                                           ChunkPrimer primer, CallbackInfo callback) {
        darkblades$ensureEntitySections(world);
    }

    private void darkblades$ensureEntitySections(World world) {
        int sectionCount = TallWorldHooks.getEntitySectionCount(world);
        if (sectionCount <= 16 || this.entityLists == null
            || this.entityLists.length >= sectionCount) return;
        int previousLength = this.entityLists.length;
        this.entityLists = Arrays.copyOf(this.entityLists, sectionCount);
        for (int section = previousLength; section < sectionCount; section++) {
            this.entityLists[section] = new ClassInheritanceMultiMap<Entity>(Entity.class);
        }
    }

    @Inject(method = "getBlockStorageArray()[Lnet/minecraft/world/chunk/storage/ExtendedBlockStorage;",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getTallBlockStorageArray(
        CallbackInfoReturnable<ExtendedBlockStorage[]> callback) {
        ExtendedBlockStorage[] sections = TallWorldHooks.getBlockStorageArray((Chunk) (Object) this);
        if (sections != null) callback.setReturnValue(sections);
    }

    @Inject(method = "enqueueRelightChecks()V",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$skipVanillaRelightChecks(CallbackInfo callback) {
        if (TallWorldHooks.skipVanillaRelightChecks((Chunk) (Object) this)) callback.cancel();
    }

    @Inject(method = "checkLight()V",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$handleTallLightPopulation(CallbackInfo callback) {
        if (TallWorldHooks.handleTallChunkLightPopulation((Chunk) (Object) this)) callback.cancel();
    }

    @Inject(method = "recheckGaps(Z)V",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$skipTallGapRelight(boolean onlyOne, CallbackInfo callback) {
        if (TallWorldHooks.skipVanillaRelightChecks((Chunk) (Object) this)) callback.cancel();
    }

    @Inject(method = "getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getBlockState(BlockPos pos, CallbackInfoReturnable<IBlockState> callback) {
        IBlockState state = TallWorldHooks.getBlockState((Chunk) (Object) this, pos);
        if (state != null) callback.setReturnValue(state);
    }

    @Inject(method = "setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)Lnet/minecraft/block/state/IBlockState;",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$setBlockState(BlockPos pos, IBlockState state,
        CallbackInfoReturnable<IBlockState> callback) {
        IBlockState previous = TallWorldHooks.setBlockState((Chunk) (Object) this, pos, state);
        if (previous != null) callback.setReturnValue(previous);
    }

    @Inject(method = "getHeightValue(II)I", at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getHeightValue(int localX, int localZ, CallbackInfoReturnable<Integer> callback) {
        int value = TallWorldHooks.getHeightValue((Chunk) (Object) this, localX, localZ);
        if (value >= 0) callback.setReturnValue(value);
    }

    @Inject(method = "getLowestHeight()I", at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getLowestHeight(CallbackInfoReturnable<Integer> callback) {
        int value = TallWorldHooks.getLowestHeight((Chunk) (Object) this);
        if (value >= 0) callback.setReturnValue(value);
    }

    @Inject(method = "getPrecipitationHeight(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/BlockPos;",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getPrecipitationHeight(BlockPos pos, CallbackInfoReturnable<BlockPos> callback) {
        BlockPos value = TallWorldHooks.getPrecipitationHeight((Chunk) (Object) this, pos);
        if (value != null) callback.setReturnValue(value);
    }

    @Inject(method = "getLightSubtracted(Lnet/minecraft/util/math/BlockPos;I)I",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getLightSubtracted(BlockPos pos, int amount,
        CallbackInfoReturnable<Integer> callback) {
        int value = TallWorldHooks.getChunkLightSubtracted((Chunk) (Object) this, pos, amount);
        if (value >= 0) callback.setReturnValue(value);
    }

    @Inject(method = "canSeeSky(Lnet/minecraft/util/math/BlockPos;)Z",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$canSeeSky(BlockPos pos, CallbackInfoReturnable<Boolean> callback) {
        int value = TallWorldHooks.canChunkSeeSky((Chunk) (Object) this, pos);
        if (value >= 0) callback.setReturnValue(value != 0);
    }

    @Inject(method = "getTopFilledSegment()I", at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getTopFilledSegment(CallbackInfoReturnable<Integer> callback) {
        int value = TallWorldHooks.getTopFilledSegment((Chunk) (Object) this);
        if (value >= 0) callback.setReturnValue(value);
    }

    @Inject(method = "isEmptyBetween(II)Z", at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$isEmptyBetween(int startY, int endY,
        CallbackInfoReturnable<Boolean> callback) {
        int value = TallWorldHooks.isEmptyBetween((Chunk) (Object) this, startY, endY);
        if (value >= 0) callback.setReturnValue(value != 0);
    }

    @Inject(method = "getLightFor(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;)I",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void darkblades$getLightFor(EnumSkyBlock type, BlockPos pos,
        CallbackInfoReturnable<Integer> callback) {
        int value = TallWorldHooks.getChunkLightFor((Chunk) (Object) this, type, pos);
        if (value >= 0) callback.setReturnValue(value);
    }
}
