package com.darkworld.world.tall;

import org.junit.Test;
import static org.junit.Assert.*;

public class TallWorldHeightTest {
    @Test
    public void mapsEveryYToExpectedSectionAndLocalCoordinate() {
        for (int y = 0; y < 384; y++) {
            int section = TallWorldHeight.sectionIndex(y);
            int localY = TallWorldHeight.localY(y);
            assertEquals(y / 16, section);
            assertEquals(y % 16, localY);
            assertEquals(y, TallWorldHeight.sectionBaseY(section) + localY);
        }
    }

    @Test
    public void supportsBothVerticalEdges() {
        assertTrue(TallWorldHeight.contains(0));
        assertTrue(TallWorldHeight.contains(383));
        assertFalse(TallWorldHeight.contains(-1));
        assertFalse(TallWorldHeight.contains(384));
        assertEquals(0, TallWorldHeight.sectionIndex(0));
        assertEquals(23, TallWorldHeight.sectionIndex(383));
        assertEquals(368, TallWorldHeight.sectionBaseY(23));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void rejectsYBelowWorld() {
        TallWorldHeight.sectionIndex(-1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void rejectsYAtExclusiveUpperBound() {
        TallWorldHeight.localY(384);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void rejectsInvalidSectionIndex() {
        TallWorldHeight.sectionBaseY(24);
    }
}
