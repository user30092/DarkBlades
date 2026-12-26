package com.darkworld.world.tall;

import java.util.Arrays;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/**
 * Logical 24-section block/light storage for one DarkBlades tall chunk.
 *
 * <p>This adapter is owned by the DarkBlades Chunk capability and is the
 * authoritative block/light storage for registered tall dimensions. Vanilla
 * Chunk sections remain untouched for legacy serialization and non-tall code;
 * the Mixin bridge routes tall access, collision queries, rendering and ticking here.
 * Live TileEntity instances remain owned by vanilla Chunk/World maps; block mutations must pass through the coremod World/Chunk bridge.</p>
 */
public final class TallChunkStorage {
    private final int dimensionId;
    private final boolean hasSkyLight;
    private final ExtendedBlockStorage[] sections =
        new ExtendedBlockStorage[TallWorldConstants.SECTION_COUNT];

    public TallChunkStorage(int dimensionId, boolean hasSkyLight) {
        TallWorldRegistry.requireTallDimension(dimensionId);
        this.dimensionId = dimensionId;
        this.hasSkyLight = hasSkyLight;
    }

    public int getDimensionId() {
        return dimensionId;
    }

    public boolean hasSkyLight() {
        return hasSkyLight;
    }

    public IBlockState getBlockState(int x, int y, int z) {
        requireHorizontal(x, z);
        int index = TallWorldHeight.sectionIndex(y);
        ExtendedBlockStorage section = sections[index];
        return section == null ? Blocks.AIR.getDefaultState()
            : section.get(x, TallWorldHeight.localY(y), z);
    }

    /**
     * Sets a block state and returns the previous state. The caller must mark
     * its owning chunk dirty and update height maps, tile entities and light.
     */
    public IBlockState setBlockState(int x, int y, int z, IBlockState state) {
        requireHorizontal(x, z);
        if (state == null) {
            throw new IllegalArgumentException("Block state cannot be null");
        }

        int index = TallWorldHeight.sectionIndex(y);
        int localY = TallWorldHeight.localY(y);
        ExtendedBlockStorage section = sections[index];

        if (section == null) {
            if (state.getBlock() == Blocks.AIR) {
                return Blocks.AIR.getDefaultState();
            }
            section = getOrCreateSection(index);
        }

        IBlockState previous = section.get(x, localY, z);
        section.set(x, localY, z, state);
        // Keep allocated empty sections: their light arrays may still contain
        // data until the dedicated relighting pipeline has reconciled them.
        return previous;
    }


    public int getBlockLight(int x, int y, int z) {
        requireHorizontal(x, z);
        ExtendedBlockStorage section = sections[TallWorldHeight.sectionIndex(y)];
        return section == null ? 0
            : section.getBlockLight(x, TallWorldHeight.localY(y), z);
    }

    public void setBlockLight(int x, int y, int z, int value) {
        requireHorizontal(x, z);
        requireLightValue(value);
        int index = TallWorldHeight.sectionIndex(y);
        ExtendedBlockStorage section = getOrCreateSection(index);
        section.setBlockLight(x, TallWorldHeight.localY(y), z, value);
    }

    public int getSkyLight(int x, int y, int z) {
        requireHorizontal(x, z);
        if (!hasSkyLight) return 0;
        ExtendedBlockStorage section = sections[TallWorldHeight.sectionIndex(y)];
        return section == null ? 0
            : section.getSkyLight(x, TallWorldHeight.localY(y), z);
    }

    public void setSkyLight(int x, int y, int z, int value) {
        requireHorizontal(x, z);
        requireLightValue(value);
        if (!hasSkyLight) {
            if (value != 0) throw new IllegalStateException("This dimension has no skylight");
            return;
        }
        int index = TallWorldHeight.sectionIndex(y);
        ExtendedBlockStorage section = getOrCreateSection(index);
        section.setSkyLight(x, TallWorldHeight.localY(y), z, value);
    }

    /**
     * Recalculates one column's exclusive top Y from stored block states.
     * This is a geometric top-of-non-air map, not a skylight propagation pass.
     */
    public int recalculateColumnHeight(int x, int z) {
        requireHorizontal(x, z);
        for (int y = TallWorldConstants.MAX_Y_EXCLUSIVE - 1;
             y >= TallWorldConstants.MIN_Y; y--) {
            if (getBlockState(x, y, z).getMaterial() != Material.AIR) return y + 1;
        }
        return TallWorldConstants.MIN_Y;
    }

    private ExtendedBlockStorage getOrCreateSection(int index) {
        ExtendedBlockStorage section = sections[index];
        if (section == null) {
            section = new ExtendedBlockStorage(TallWorldHeight.sectionBaseY(index), hasSkyLight);
            sections[index] = section;
        }
        return section;
    }

    private static void requireLightValue(int value) {
        if (value < 0 || value > 15) {
            throw new IllegalArgumentException("Light value must be in [0, 15]: " + value);
        }
    }

    /** Atomically validates and replaces all logical section slots. */
    public void replaceSections(ExtendedBlockStorage[] replacement) {
        if (replacement == null || replacement.length != TallWorldConstants.SECTION_COUNT) {
            throw new IllegalArgumentException("Expected exactly "
                + TallWorldConstants.SECTION_COUNT + " section slots");
        }
        for (int i = 0; i < replacement.length; i++) {
            ExtendedBlockStorage section = replacement[i];
            if (section != null && section.getYLocation() != TallWorldHeight.sectionBaseY(i)) {
                throw new IllegalArgumentException("Section " + i + " has invalid base Y "
                    + section.getYLocation());
            }
        }
        System.arraycopy(replacement, 0, sections, 0, sections.length);
    }

    public TallSectionMask createSectionMask() {
        TallSectionMask mask = new TallSectionMask();
        for (int i = 0; i < sections.length; i++) {
            if (sections[i] != null) mask.set(i, true);
        }
        return mask;
    }

    /**
     * Installs a decoded section after validating its vertical base. Passing
     * null clears the slot. The supplied section remains owned by this adapter.
     */
    public void setSection(int sectionIndex, ExtendedBlockStorage section) {
        requireSectionIndex(sectionIndex);
        if (section != null
            && section.getYLocation() != TallWorldHeight.sectionBaseY(sectionIndex)) {
            throw new IllegalArgumentException("Section base Y mismatch for index "
                + sectionIndex + ": " + section.getYLocation());
        }
        sections[sectionIndex] = section;
    }

    public ExtendedBlockStorage getSection(int sectionIndex) {
        requireSectionIndex(sectionIndex);
        return sections[sectionIndex];
    }

    /** Returns a shallow copy so callers cannot replace this storage's slots. */
    public ExtendedBlockStorage[] copySectionArray() {
        return Arrays.copyOf(sections, sections.length);
    }

    /**
     * Read-only iteration view for WorldServer.updateBlocks. In 1.12.2,
     * Chunk.NULL_BLOCK_STORAGE is null, and vanilla explicitly skips null
     * section entries. Returning the stable backing array avoids per-tick copies.
     */
    public ExtendedBlockStorage[] getSectionsForIteration() {
        return sections;
    }

    public boolean isSectionEmpty(int sectionIndex) {
        requireSectionIndex(sectionIndex);
        ExtendedBlockStorage section = sections[sectionIndex];
        return section == null || section.isEmpty();
    }

    public int getAllocatedSectionCount() {
        int count = 0;
        for (ExtendedBlockStorage section : sections) {
            if (section != null) {
                count++;
            }
        }
        return count;
    }

    public void clear() {
        Arrays.fill(sections, null);
    }

    private static void requireHorizontal(int x, int z) {
        if (x < 0 || x > 15 || z < 0 || z > 15) {
            throw new IndexOutOfBoundsException("Chunk-local X/Z must be in [0, 15]: "
                + x + ", " + z);
        }
    }

    private static void requireSectionIndex(int sectionIndex) {
        if (sectionIndex < 0 || sectionIndex >= TallWorldConstants.SECTION_COUNT) {
            throw new IndexOutOfBoundsException("Section index " + sectionIndex
                + " outside [0, " + TallWorldConstants.SECTION_COUNT + ")");
        }
    }
}
