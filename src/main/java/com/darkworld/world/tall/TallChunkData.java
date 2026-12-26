package com.darkworld.world.tall;

import net.minecraft.nbt.NBTTagCompound;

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
