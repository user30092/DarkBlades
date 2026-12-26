package com.darkworld.world.tall;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.biome.Biome;

/**
 * Read-only Minecraft block-access view over the native 384-high storage.
 * Intended for custom renderers and systems that explicitly opt into tall data.
 */
public final class TallBlockAccess implements IBlockAccess {
    private final World world;
    private int cachedChunkX = Integer.MIN_VALUE;
    private int cachedChunkZ = Integer.MIN_VALUE;
    private TallChunkData cachedChunkData;

    public TallBlockAccess(World world) {
        if (!TallWorldAccess.supports(world)) {
            throw new IllegalArgumentException("TallBlockAccess requires a DarkBlades tall dimension");
        }
        this.world = world;
    }

    @Override
    public TileEntity getTileEntity(BlockPos pos) {
        if (pos == null) return null;
        // TileEntities remain owned by the vanilla Chunk position map and
        // World tick lists. Do not hide valid tall-range instances here.
        return world.getTileEntity(pos);
    }

    @Override
    public int getCombinedLight(BlockPos pos, int lightValue) {
        if (pos.getY() < TallWorldConstants.MIN_Y
            || pos.getY() >= TallWorldConstants.MAX_Y_EXCLUSIVE) {
            return world.getCombinedLight(pos, lightValue);
        }
        TallChunkData data = getTallChunkData(pos);
        int minimumBlock = Math.max(0, Math.min(15, lightValue));
        int block = Math.max(minimumBlock,
            data.getBlockLight(pos.getX() & 15, pos.getY(), pos.getZ() & 15));
        int sky = data.getSkyLight(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
        return (sky << 20) | (block << 4);
    }

    /** Explicit channel query for tall-aware systems; vanilla IBlockAccess has no such method. */
    public int getLightFor(EnumSkyBlock type, BlockPos pos) {
        if (pos.getY() < TallWorldConstants.MIN_Y
            || pos.getY() >= TallWorldConstants.MAX_Y_EXCLUSIVE) {
            return world.getLightFor(type, pos);
        }
        TallChunkData data = getTallChunkData(pos);
        return type == EnumSkyBlock.SKY
            ? data.getSkyLight(pos.getX() & 15, pos.getY(), pos.getZ() & 15)
            : data.getBlockLight(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
    }

    @Override
    public net.minecraft.block.state.IBlockState getBlockState(BlockPos pos) {
        if (pos.getY() < TallWorldConstants.MIN_Y
            || pos.getY() >= TallWorldConstants.MAX_Y_EXCLUSIVE) {
            return world.getBlockState(pos);
        }
        return getTallChunkData(pos).getBlockState(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
    }

    /**
     * Reuses the last chunk capability while the renderer/light solver walks
     * vertical columns. This avoids resolving the same Chunk for every block.
     */
    private TallChunkData getTallChunkData(BlockPos pos) {
        int chunkX = pos.getX() >> 4;
        int chunkZ = pos.getZ() >> 4;
        if (cachedChunkData == null || chunkX != cachedChunkX || chunkZ != cachedChunkZ) {
            cachedChunkData = TallWorldAccess.getChunkData(world, pos.getX(), pos.getZ());
            cachedChunkX = chunkX;
            cachedChunkZ = chunkZ;
        }
        return cachedChunkData;
    }

    @Override
    public boolean isAirBlock(BlockPos pos) {
        return getBlockState(pos).getMaterial() == net.minecraft.block.material.Material.AIR;
    }

    @Override
    public Biome getBiome(BlockPos pos) {
        return world.getBiome(pos);
    }

    @Override
    public int getStrongPower(BlockPos pos, EnumFacing direction) {
        return pos == null ? 0 : world.getStrongPower(pos, direction);
    }

    @Override
    public WorldType getWorldType() {
        return world.getWorldType();
    }

    @Override
    public boolean isSideSolid(BlockPos pos, EnumFacing side, boolean _default) {
        net.minecraft.block.state.IBlockState state = getBlockState(pos);
        return state.isSideSolid(this, pos, side);
    }
}
