package com.darkworld.world.tall;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.material.Material;

/**
 * Per-chunk metadata owned by the native tall-world pipeline.
 * This object is not yet attached to vanilla Chunk or the Anvil loader.
 */
public final class TallChunkData {
    public static final String ROOT_KEY = "DarkBladesTall";
    public static final int FORMAT_VERSION = 1;

    private final int dimensionId;
    private final TallChunkStorage storage;
    private final TallHeightMap heightMap;
    private boolean dirty;

    public TallChunkData(int dimensionId, boolean hasSkyLight) {
        TallWorldRegistry.requireTallDimension(dimensionId);
        this.dimensionId = dimensionId;
        this.storage = new TallChunkStorage(dimensionId, hasSkyLight);
        this.heightMap = new TallHeightMap();
        this.dirty = true;
    }

    public int getDimensionId() { return dimensionId; }
    public TallChunkStorage getStorage() { return storage; }
    public TallHeightMap getHeightMap() { return heightMap; }

    public IBlockState getBlockState(int localX, int y, int localZ) {
        return storage.getBlockState(localX, y, localZ);
    }

    /**
     * Mutates logical storage and keeps the column's exclusive top-Y value
     * synchronized. TileEntity lifecycle and world neighbor notifications
     * remain the responsibility of the future Chunk bridge.
     */
    public IBlockState setBlockState(int localX, int y, int localZ, IBlockState state) {
        IBlockState previous = storage.setBlockState(localX, y, localZ, state);
        if (previous.equals(state)) return previous;

        int oldHeight = heightMap.getHeight(localX, localZ);
        if (state.getMaterial() != Material.AIR) {
            if (y + 1 > oldHeight) heightMap.setHeight(localX, localZ, y + 1);
        } else if (previous.getMaterial() != Material.AIR && y + 1 >= oldHeight) {
            heightMap.setHeight(localX, localZ, storage.recalculateColumnHeight(localX, localZ));
        }
        dirty = true;
        return previous;
    }

    public int getBlockLight(int localX, int y, int localZ) {
        return storage.getBlockLight(localX, y, localZ);
    }

    public void setBlockLight(int localX, int y, int localZ, int value) {
        storage.setBlockLight(localX, y, localZ, value);
        dirty = true;
    }

    public int getSkyLight(int localX, int y, int localZ) {
        return storage.getSkyLight(localX, y, localZ);
    }

    public void setSkyLight(int localX, int y, int localZ, int value) {
        storage.setSkyLight(localX, y, localZ, value);
        dirty = true;
    }

    public boolean isDirty() { return dirty; }
    public void markDirty() { dirty = true; }
    public void markClean() { dirty = false; }

    /**
     * Writes only the metadata that has a finalized, validated codec today.
     * Section block data is intentionally not serialized until the stable
     * block-state palette codec and lifecycle integration are implemented.
     */
    public void writeMetadata(NBTTagCompound chunkTag) {
        NBTTagCompound root = new NBTTagCompound();
        root.setInteger("FormatVersion", FORMAT_VERSION);
        root.setInteger("Dimension", dimensionId);
        root.setInteger("MinY", TallWorldConstants.MIN_Y);
        root.setInteger("Height", TallWorldConstants.HEIGHT);
        root.setInteger("SectionCount", TallWorldConstants.SECTION_COUNT);
        heightMap.writeToNBT(root);
        chunkTag.setTag(ROOT_KEY, root);
    }

    public void readMetadata(NBTTagCompound chunkTag) {
        if (!chunkTag.hasKey(ROOT_KEY, 10)) {
            throw new IllegalArgumentException("Missing " + ROOT_KEY + " chunk metadata");
        }
        NBTTagCompound root = chunkTag.getCompoundTag(ROOT_KEY);
        if (root.getInteger("FormatVersion") != FORMAT_VERSION
            || root.getInteger("Dimension") != dimensionId
            || root.getInteger("MinY") != TallWorldConstants.MIN_Y
            || root.getInteger("Height") != TallWorldConstants.HEIGHT
            || root.getInteger("SectionCount") != TallWorldConstants.SECTION_COUNT) {
            throw new IllegalArgumentException("Incompatible DarkBlades tall chunk metadata");
        }
        heightMap.readFromNBT(root);
        dirty = false;
    }
}
