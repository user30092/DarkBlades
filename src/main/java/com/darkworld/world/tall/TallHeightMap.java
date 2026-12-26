package com.darkworld.world.tall;

import java.util.Arrays;
import net.minecraft.nbt.NBTTagCompound;

/**
 * 16x16 column height map for the 384-block DarkBlades vertical range.
 * Stored values are exclusive top Y coordinates in [0, 384].
 */
public final class TallHeightMap {
    public static final String NBT_KEY = "HeightMap";
    private static final String NBT_VERSION = "HeightMapVersion";
    private static final int VERSION = 1;
    private static final int COLUMN_COUNT = 16 * 16;
    private final short[] heights = new short[COLUMN_COUNT];

    public int getHeight(int localX, int localZ) {
        return heights[index(localX, localZ)] & 0xFFFF;
    }

    public void setHeight(int localX, int localZ, int exclusiveTopY) {
        if (exclusiveTopY < TallWorldConstants.MIN_Y
            || exclusiveTopY > TallWorldConstants.MAX_Y_EXCLUSIVE) {
            throw new IllegalArgumentException("Height outside [0, "
                + TallWorldConstants.MAX_Y_EXCLUSIVE + "]: " + exclusiveTopY);
        }
        heights[index(localX, localZ)] = (short) exclusiveTopY;
    }

    public void clear() {
        Arrays.fill(heights, (short) 0);
    }

    public int[] copyAsIntArray() {
        int[] result = new int[COLUMN_COUNT];
        for (int i = 0; i < COLUMN_COUNT; i++) result[i] = heights[i] & 0xFFFF;
        return result;
    }

    public void writeToNBT(NBTTagCompound parent) {
        NBTTagCompound data = new NBTTagCompound();
        data.setInteger(NBT_VERSION, VERSION);
        data.setInteger("MinY", TallWorldConstants.MIN_Y);
        data.setInteger("Height", TallWorldConstants.HEIGHT);
        data.setIntArray(NBT_KEY, copyAsIntArray());
        parent.setTag(NBT_KEY, data);
    }

    /**
     * Strictly decodes a height map. Invalid data is rejected instead of
     * silently clamped, since a bad height map can corrupt spawn and lighting.
     */
    public void readFromNBT(NBTTagCompound parent) {
        if (!parent.hasKey(NBT_KEY, 10)) {
            throw new IllegalArgumentException("Missing tall height-map compound");
        }
        NBTTagCompound data = parent.getCompoundTag(NBT_KEY);
        if (data.getInteger(NBT_VERSION) != VERSION
            || data.getInteger("MinY") != TallWorldConstants.MIN_Y
            || data.getInteger("Height") != TallWorldConstants.HEIGHT) {
            throw new IllegalArgumentException("Unsupported or incompatible tall height-map format");
        }
        int[] values = data.getIntArray(NBT_KEY);
        if (values.length != COLUMN_COUNT) {
            throw new IllegalArgumentException("Expected " + COLUMN_COUNT
                + " height-map entries, got " + values.length);
        }
        for (int i = 0; i < COLUMN_COUNT; i++) {
            if (values[i] < TallWorldConstants.MIN_Y
                || values[i] > TallWorldConstants.MAX_Y_EXCLUSIVE) {
                throw new IllegalArgumentException("Invalid height-map value at column " + i
                    + ": " + values[i]);
            }
        }
        for (int i = 0; i < COLUMN_COUNT; i++) heights[i] = (short) values[i];
    }

    private static int index(int x, int z) {
        if (x < 0 || x > 15 || z < 0 || z > 15) {
            throw new IndexOutOfBoundsException("Chunk-local X/Z must be in [0, 15]: " + x + ", " + z);
        }
        return z << 4 | x;
    }
}
