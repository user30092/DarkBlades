package com.darkworld.world.tall;

import org.junit.Test;
import static org.junit.Assert.*;

public class TallSectionMaskTest {
    @Test
    public void storesAllTwentyFourSectionBits() {
        TallSectionMask mask = new TallSectionMask();
        for (int i = 0; i < TallWorldConstants.SECTION_COUNT; i++) {
            mask.set(i, true);
            assertTrue(mask.contains(i));
        }
        assertEquals(24, mask.countPresent());
        assertEquals(0x00ffffff, mask.toInt());
    }

    @Test
    public void clearsOnlyRequestedBit() {
        TallSectionMask mask = new TallSectionMask(0x00ffffff);
        mask.set(7, false);
        assertFalse(mask.contains(7));
        assertTrue(mask.contains(6));
        assertTrue(mask.contains(8));
        assertEquals(23, mask.countPresent());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsBitsOutsideTwentyFourSections() {
        new TallSectionMask(0x01000000);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void rejectsOutOfRangeSectionLookup() {
        new TallSectionMask().contains(24);
    }
}
