package com.darkworld.world.tall;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.material.Material;

/**
 * Per-chunk tall data attached to Forge's Chunk capability lifecycle.
 * This stores the authoritative 24-section layer for registered DarkBlades dimensions.
 * Vanilla Chunk storage remains intact for unrelated dimensions and legacy serialization.
 */
public final class TallChunkData {
    public static final String ROOT_KEY = "DarkBladesTall";
    public static final int FORMAT_VERSION = 1;

    private final int dimensionId;
    private final TallChunkStorage storage;
    private final TallHeightMap heightMap;
    private boolean dirty;
    private Runnable dirtyListener;
    private long revision;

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
    public long getRevision() { return revision; }

    public IBlockState getBlockState(int localX, int y, int localZ) {
        return storage.getBlockState(localX, y, localZ);
    }

    /**
     * Mutates logical storage and keeps the column's exclusive top-Y value
     * synchronized. The coremod Chunk bridge owns vanilla world notifications
     * and routes TileEntity creation/removal through the owning World and Chunk.
     */
    public IBlockState setBlockState(int localX, int y, int localZ, IBlockState state) {
        if (revision == Long.MAX_VALUE) {
            throw new IllegalStateException("Tall chunk revision exhausted");
        }
        return mutateBlockState(localX, y, localZ, state, revision + 1L, false);
    }

    /**
     * Applies a server-authored block delta only when it is the next contiguous
     * chunk revision. A state may already match because the client predicted
     * the same placement; the authoritative revision must still be consumed.
     * A gap requires a fresh full-chunk snapshot.
     */
    public IBlockState applyBlockState(int localX, int y, int localZ,
                                       IBlockState state, long nextRevision) {
        if (revision == Long.MAX_VALUE || nextRevision != revision + 1L) {
            throw new IllegalStateException("Out-of-order tall block delta: current="
                + revision + ", received=" + nextRevision);
        }
        return mutateBlockState(localX, y, localZ, state, nextRevision, true);
    }

    /**
     * Applies a client-side prediction without consuming a server revision.
     * The following authoritative delta may contain the same state; that
     * confirmation must still advance the revision stream.
     */
    public IBlockState setPredictedBlockState(int localX, int y, int localZ, IBlockState state) {
        if (state == null) throw new IllegalArgumentException("Block state cannot be null");
        IBlockState previous = storage.setBlockState(localX, y, localZ, state);
        if (!previous.equals(state)) updateHeightMap(localX, y, localZ, previous, state);
        return previous;
    }

    private IBlockState mutateBlockState(int localX, int y, int localZ,
                                         IBlockState state, long nextRevision,
                                         boolean allowNoOpRevision) {
        if (state == null) throw new IllegalArgumentException("Block state cannot be null");
        IBlockState previous = storage.setBlockState(localX, y, localZ, state);
        if (previous.equals(state)) {
            if (allowNoOpRevision) {
                revision = nextRevision;
                markDirty();
            }
            return previous;
        }

        updateHeightMap(localX, y, localZ, previous, state);
        revision = nextRevision;
        markDirty();
        return previous;
    }

    private void updateHeightMap(int localX, int y, int localZ,
                                 IBlockState previous, IBlockState state) {
        int oldHeight = heightMap.getHeight(localX, localZ);
        if (state.getMaterial() != Material.AIR) {
            if (y + 1 > oldHeight) heightMap.setHeight(localX, localZ, y + 1);
        } else if (previous.getMaterial() != Material.AIR && y + 1 >= oldHeight) {
            heightMap.setHeight(localX, localZ, storage.recalculateColumnHeight(localX, localZ));
        }
    }

    public int getBlockLight(int localX, int y, int localZ) {
        return storage.getBlockLight(localX, y, localZ);
    }

    public void setBlockLight(int localX, int y, int localZ, int value) {
        storage.setBlockLight(localX, y, localZ, value);
        markDirty();
    }

    public int getSkyLight(int localX, int y, int localZ) {
        return storage.getSkyLight(localX, y, localZ);
    }

    public void setSkyLight(int localX, int y, int localZ, int value) {
        storage.setSkyLight(localX, y, localZ, value);
        markDirty();
    }

    public boolean isDirty() { return dirty; }

    public void setDirtyListener(Runnable listener) {
        this.dirtyListener = listener;
    }

    public void markDirty() {
        dirty = true;
        if (dirtyListener != null) dirtyListener.run();
    }

    public void markClean() { dirty = false; }

    /**
     * Rebuilds the derived column-height cache from the authoritative section
     * contents. Bulk terrain/structure generators that write directly to the
     * storage adapter must call this once after completing their batch.
     */
    public void rebuildHeightMapFromStorage() {
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                heightMap.setHeight(x, z, storage.recalculateColumnHeight(x, z));
            }
        }
        markDirty();
    }

    /**
     * Writes the complete logical tall chunk payload. The caller must attach
     * this compound to its chunk NBT and mark the owning vanilla chunk dirty.
     */
    public void writeToNBT(NBTTagCompound chunkTag) {
        NBTTagCompound root = new NBTTagCompound();
        root.setInteger("FormatVersion", FORMAT_VERSION);
        root.setInteger("Dimension", dimensionId);
        root.setInteger("MinY", TallWorldConstants.MIN_Y);
        root.setInteger("Height", TallWorldConstants.HEIGHT);
        root.setInteger("SectionCount", TallWorldConstants.SECTION_COUNT);
        root.setLong("Revision", revision);
        heightMap.writeToNBT(root);

        NBTTagList sectionList = new NBTTagList();
        for (int i = 0; i < TallWorldConstants.SECTION_COUNT; i++) {
            ExtendedBlockStorage section = storage.getSection(i);
            if (section != null) {
                sectionList.appendTag(TallChunkSectionCodec.encode(i, section, storage.hasSkyLight()));
            }
        }
        root.setTag("Sections", sectionList);
        root.setInteger("SectionCodecVersion", TallChunkSectionCodec.CODEC_VERSION);
        chunkTag.setTag(ROOT_KEY, root);
        dirty = false;
    }

    /**
     * Decodes into temporary structures first. Existing live data is replaced
     * only after every section is validated and the derived height map is rebuilt.
     */
    public void readFromNBT(NBTTagCompound chunkTag) {
        if (!chunkTag.hasKey(ROOT_KEY, 10)) {
            throw new IllegalArgumentException("Missing " + ROOT_KEY + " chunk metadata");
        }
        NBTTagCompound root = chunkTag.getCompoundTag(ROOT_KEY);
        if (root.getInteger("FormatVersion") != FORMAT_VERSION
            || root.getInteger("Dimension") != dimensionId
            || root.getInteger("MinY") != TallWorldConstants.MIN_Y
            || root.getInteger("Height") != TallWorldConstants.HEIGHT
            || root.getInteger("SectionCount") != TallWorldConstants.SECTION_COUNT
            || root.getInteger("SectionCodecVersion") != TallChunkSectionCodec.CODEC_VERSION) {
            throw new IllegalArgumentException("Incompatible DarkBlades tall chunk metadata");
        }

        long decodedRevision = root.hasKey("Revision", 4) ? root.getLong("Revision") : 0L;
        if (decodedRevision < 0L) {
            throw new IllegalArgumentException("Negative tall chunk revision");
        }

        TallHeightMap decodedHeightMap = new TallHeightMap();
        decodedHeightMap.readFromNBT(root);
        if (!root.hasKey("Sections", 9)) {
            throw new IllegalArgumentException("Missing tall chunk section list");
        }
        NBTTagList sectionList = root.getTagList("Sections", 10);
        if (sectionList.tagCount() > TallWorldConstants.SECTION_COUNT) {
            throw new IllegalArgumentException("Too many sections in tall chunk payload");
        }

        ExtendedBlockStorage[] decodedSections =
            new ExtendedBlockStorage[TallWorldConstants.SECTION_COUNT];
        boolean[] seen = new boolean[TallWorldConstants.SECTION_COUNT];
        for (int i = 0; i < sectionList.tagCount(); i++) {
            NBTTagCompound encodedSection = sectionList.getCompoundTagAt(i);
            int sectionIndex = encodedSection.getInteger("SectionIndex");
            if (sectionIndex < 0 || sectionIndex >= TallWorldConstants.SECTION_COUNT) {
                throw new IllegalArgumentException("Invalid section index: " + sectionIndex);
            }
            if (seen[sectionIndex]) {
                throw new IllegalArgumentException("Duplicate section index: " + sectionIndex);
            }
            seen[sectionIndex] = true;
            decodedSections[sectionIndex] = TallChunkSectionCodec.decode(
                encodedSection, sectionIndex, storage.hasSkyLight());
        }

        TallChunkStorage validatedStorage = new TallChunkStorage(dimensionId, storage.hasSkyLight());
        validatedStorage.replaceSections(decodedSections);
        // HeightMap is a derived cache, not authoritative block data. Older
        // generator paths could place structures directly into section storage
        // without updating it. Validate its format/range above, then repair any
        // stale column values from the decoded sections instead of crashing the
        // entire world while loading an otherwise valid chunk.
        boolean repairedHeightMap = false;
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                int storedHeight = decodedHeightMap.getHeight(x, z);
                int calculatedHeight = validatedStorage.recalculateColumnHeight(x, z);
                if (storedHeight != calculatedHeight) repairedHeightMap = true;
                decodedHeightMap.setHeight(x, z, calculatedHeight);
            }
        }

        storage.replaceSections(decodedSections);
        revision = decodedRevision;
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                heightMap.setHeight(x, z, decodedHeightMap.getHeight(x, z));
            }
        }
        dirty = repairedHeightMap;
        if (repairedHeightMap && dirtyListener != null) dirtyListener.run();
    }
}
