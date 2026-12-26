package com.darkworld.world.tall;

/** Immutable chunk-local coordinate helper for the tall storage adapter. */
public final class TallChunkPos {
    private final int chunkX;
    private final int chunkZ;

    public TallChunkPos(int chunkX, int chunkZ) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
    }

    public int getChunkX() { return chunkX; }
    public int getChunkZ() { return chunkZ; }

    public int toWorldX(int localX) {
        requireLocal(localX);
        return (chunkX << 4) + localX;
    }

    public int toWorldZ(int localZ) {
        requireLocal(localZ);
        return (chunkZ << 4) + localZ;
    }

    public int toLocalX(int worldX) {
        if ((worldX >> 4) != chunkX) throw new IllegalArgumentException("World X is outside this chunk");
        return worldX & 15;
    }

    public int toLocalZ(int worldZ) {
        if ((worldZ >> 4) != chunkZ) throw new IllegalArgumentException("World Z is outside this chunk");
        return worldZ & 15;
    }

    private static void requireLocal(int value) {
        if (value < 0 || value > 15) throw new IndexOutOfBoundsException("Local coordinate must be 0..15");
    }
}
