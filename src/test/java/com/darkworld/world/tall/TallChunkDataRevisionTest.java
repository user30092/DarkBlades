package com.darkworld.world.tall;

import com.darkworld.world.dimension.DarkDimensions;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class TallChunkDataRevisionTest {
    @BeforeClass public static void initializeMinecraftRegistries() {
        MinecraftTestBootstrap.initialize();
    }

    @Test public void revisionAdvancesOnlyForActualBlockChanges() {
        TallChunkData data = new TallChunkData(DarkDimensions.ABYSS_ID, true);
        assertEquals(0L, data.getRevision());
        data.setBlockState(2, 20, 3, Blocks.STONE.getDefaultState());
        assertEquals(1L, data.getRevision());
        data.setBlockState(2, 20, 3, Blocks.STONE.getDefaultState());
        assertEquals(1L, data.getRevision());
        data.setBlockState(2, 20, 3, Blocks.AIR.getDefaultState());
        assertEquals(2L, data.getRevision());
    }

    @Test public void clientDeltaMustBeTheNextRevision() {
        TallChunkData data = new TallChunkData(DarkDimensions.ABYSS_ID, true);
        try {
            data.applyBlockState(1, 10, 1, Blocks.STONE.getDefaultState(), 2L);
            fail("A revision gap must be rejected");
        } catch (IllegalStateException expected) {
            assertEquals(0L, data.getRevision());
        }
    }

    @Test public void clientPredictionDoesNotAdvanceAuthoritativeRevision() {
        TallChunkData data = new TallChunkData(DarkDimensions.ABYSS_ID, true);
        data.markClean();
        data.setPredictedBlockState(1, 300, 1, Blocks.STONE.getDefaultState());
        assertEquals(0L, data.getRevision());
        assertFalse("Client prediction must not mark persistent chunk data dirty", data.isDirty());
        assertEquals(Blocks.STONE.getDefaultState(), data.getBlockState(1, 300, 1));

        // The server confirms the predicted state. The state is unchanged,
        // but the authoritative revision still has to advance.
        data.applyBlockState(1, 300, 1, Blocks.STONE.getDefaultState(), 1L);
        assertEquals(1L, data.getRevision());
    }

    @Test public void authoritativeDeltaReplacesIncorrectClientPrediction() {
        TallChunkData data = new TallChunkData(DarkDimensions.ABYSS_ID, true);
        data.setPredictedBlockState(1, 300, 1, Blocks.DIRT.getDefaultState());
        data.applyBlockState(1, 300, 1, Blocks.STONE.getDefaultState(), 1L);
        assertEquals(1L, data.getRevision());
        assertEquals(Blocks.STONE.getDefaultState(), data.getBlockState(1, 300, 1));
    }

    @Test public void highestSectionHeightTracksPlacementAndRemoval() {
        TallChunkData data = new TallChunkData(DarkDimensions.ABYSS_ID, true);
        assertEquals(0, data.getHeightMap().getHeight(4, 7));
        data.setBlockState(4, 383, 7, Blocks.STONE.getDefaultState());
        assertEquals(384, data.getHeightMap().getHeight(4, 7));
        data.setBlockState(4, 383, 7, Blocks.AIR.getDefaultState());
        assertEquals(0, data.getHeightMap().getHeight(4, 7));
    }

    @Test public void blockAndHeightDataSurviveRoundTripAtSectionBoundaries() {
        TallChunkData original = new TallChunkData(DarkDimensions.ABYSS_ID, true);
        original.setBlockState(1, 255, 1, Blocks.STONE.getDefaultState());
        original.setBlockState(1, 256, 1, Blocks.DIRT.getDefaultState());
        original.setBlockState(1, 383, 1, Blocks.GOLD_BLOCK.getDefaultState());
        NBTTagCompound tag = new NBTTagCompound();
        original.writeToNBT(tag);

        TallChunkData restored = new TallChunkData(DarkDimensions.ABYSS_ID, true);
        restored.readFromNBT(tag);
        assertEquals(384, restored.getHeightMap().getHeight(1, 1));
        assertEquals(Blocks.STONE.getDefaultState(), restored.getBlockState(1, 255, 1));
        assertEquals(Blocks.DIRT.getDefaultState(), restored.getBlockState(1, 256, 1));
        assertEquals(Blocks.GOLD_BLOCK.getDefaultState(), restored.getBlockState(1, 383, 1));
    }

    @Test public void revisionSurvivesNbtRoundTrip() {
        TallChunkData original = new TallChunkData(DarkDimensions.ABYSS_ID, true);
        original.setBlockState(1, 12, 1, Blocks.STONE.getDefaultState());
        original.setBlockState(1, 13, 1, Blocks.DIRT.getDefaultState());
        NBTTagCompound tag = new NBTTagCompound();
        original.writeToNBT(tag);

        TallChunkData restored = new TallChunkData(DarkDimensions.ABYSS_ID, true);
        restored.readFromNBT(tag);
        assertEquals(2L, restored.getRevision());
        assertEquals(Blocks.DIRT.getDefaultState(), restored.getBlockState(1, 13, 1));
    }
}
