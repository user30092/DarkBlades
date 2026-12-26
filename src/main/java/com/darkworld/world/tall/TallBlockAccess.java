package com.darkworld.world.tall;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.Biome;

/**
 * Read-only Minecraft block-access view over the native 384-high storage.
 * Intended for custom renderers and systems that explicitly opt into tall data.
 */
public final class TallBlockAccess implements IBlockAccess {
    private final World world;

    public TallBlockAccess(World world) {
        if (!TallWorldAccess.supports(world)) {
            throw new IllegalArgumentException("TallBlockAccess requires a DarkBlades tall dimension");
        }
        this.world = world;
    }

    @Override
    public TileEntity getTileEntity(BlockPos pos) {
        if (pos.getY() >= 256) return null;
        return world.getTileEntity(pos);
    }

    @Override
    public int getCombinedLight(BlockPos pos, int lightValue) {
        if (pos.getY() < TallWorldConstants.MIN_Y
            || pos.getY() >= TallWorldConstants.MAX_Y_EXCLUSIVE) {
            return world.getCombinedLight(pos, lightValue);
        }
        TallChunkData data = TallWorldAccess.getChunkData(world, pos.getX(), pos.getZ());
        int block = Math.max(lightValue, data.getBlockLight(pos.getX() & 15, pos.getY(), pos.getZ() & 15));
        int sky = data.getSkyLight(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
        return (sky << 20) | (block << 4);
    }

    @Override
    public net.minecraft.block.state.IBlockState getBlockState(BlockPos pos) {
        if (pos.getY() < TallWorldConstants.MIN_Y
            || pos.getY() >= TallWorldConstants.MAX_Y_EXCLUSIVE) {
            return world.getBlockState(pos);
        }
        return TallWorldAccess.getBlockState(world, pos);
    }

    @Override
    public boolean isAirBlock(BlockPos pos) {
        return getBlockState(pos).getMaterial().isReplaceable()
            && getBlockState(pos).getMaterial() == net.minecraft.block.material.Material.AIR;
    }

    @Override
    public Biome getBiome(BlockPos pos) {
        return world.getBiome(pos);
    }

    @Override
    public int getStrongPower(BlockPos pos, EnumFacing direction) {
        if (pos.getY() >= 256) return 0;
        return world.getStrongPower(pos, direction);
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
