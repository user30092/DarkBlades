package com.darkworld.world.tall;

import com.darkworld.coremod.TallWorldHooks;
import org.junit.Test;
import static org.junit.Assert.*;

public class TallWorldBoundsTest {
    @Test public void acceptsTheCompleteTallRange() {
        assertFalse(TallWorldHooks.isOutsideBuildHeight(0));
        assertFalse(TallWorldHooks.isOutsideBuildHeight(255));
        assertFalse(TallWorldHooks.isOutsideBuildHeight(256));
        assertFalse(TallWorldHooks.isOutsideBuildHeight(383));
    }

    @Test public void rejectsCoordinatesOutsideTheTallRange() {
        assertTrue(TallWorldHooks.isOutsideBuildHeight(-1));
        assertTrue(TallWorldHooks.isOutsideBuildHeight(384));
        assertTrue(TallWorldHooks.isOutsideBuildHeight(512));
    }

    @Test public void sectionLayoutCoversAllTallCoordinates() {
        assertEquals(0, TallWorldHeight.sectionIndex(0));
        assertEquals(15, TallWorldHeight.sectionIndex(255));
        assertEquals(16, TallWorldHeight.sectionIndex(256));
        assertEquals(23, TallWorldHeight.sectionIndex(383));
        assertEquals(368, TallWorldHeight.sectionBaseY(23));
    }
}
