package com.darkworld.world.tall;

import com.darkworld.world.dimension.DarkDimensions;
import net.minecraft.init.Blocks;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.junit.Test;
import static org.junit.Assert.*;

public class TallChunkStorageTickViewTest {
    @Test
    public void emptySectionsUseVanillaNullStorageSentinel() {
        TallChunkStorage storage = new TallChunkStorage(DarkDimensions.ABYSS_ID, true);
        ExtendedBlockStorage[] tickView = storage.getSectionsForIteration();

        assertEquals(TallWorldConstants.SECTION_COUNT, tickView.length);
        for (ExtendedBlockStorage section : tickView) {
            assertSame(Chunk.NULL_BLOCK_STORAGE, section);
        }
    }

    @Test
    public void allocatedSectionsAreVisibleWithoutReplacingTheTickView() {
        TallChunkStorage storage = new TallChunkStorage(DarkDimensions.ABYSS_ID, true);
        ExtendedBlockStorage[] tickView = storage.getSectionsForIteration();

        storage.setBlockState(1, 383, 1, Blocks.STONE.getDefaultState());

        assertSame(storage.getSection(23), tickView[23]);
        assertNotSame(Chunk.NULL_BLOCK_STORAGE, tickView[23]);
        assertSame(Chunk.NULL_BLOCK_STORAGE, tickView[22]);
    }

    @Test
    public void clearedSectionsRestoreVanillaSentinel() {
        TallChunkStorage storage = new TallChunkStorage(DarkDimensions.ABYSS_ID, true);
        storage.setBlockState(1, 256, 1, Blocks.STONE.getDefaultState());

        storage.setSection(16, null);

        assertSame(Chunk.NULL_BLOCK_STORAGE, storage.getSectionsForIteration()[16]);
    }
}
