package com.darkworld.world.tall;

/**
 * Validated 24-bit mask for sections present in a tall chunk payload.
 *
 * <p>The mask is a protocol/storage utility only; no network packet currently
 * uses it. Bits 0..23 correspond to section indices 0..23.</p>
 */
public final class TallSectionMask {
    private static final int VALID_BITS = (1 << TallWorldConstants.SECTION_COUNT) - 1;
    private int bits;

    public TallSectionMask() {
        this(0);
    }

    public TallSectionMask(int bits) {
        if ((bits & ~VALID_BITS) != 0) {
            throw new IllegalArgumentException("Tall section mask contains bits outside 0.."
                + (TallWorldConstants.SECTION_COUNT - 1) + ": 0x" + Integer.toHexString(bits));
        }
        this.bits = bits;
    }

    public boolean contains(int sectionIndex) {
        requireSectionIndex(sectionIndex);
        return (bits & (1 << sectionIndex)) != 0;
    }

    public void set(int sectionIndex, boolean present) {
        requireSectionIndex(sectionIndex);
        int bit = 1 << sectionIndex;
        bits = present ? bits | bit : bits & ~bit;
    }

    public int toInt() {
        return bits;
    }

    public int countPresent() {
        return Integer.bitCount(bits);
    }

    public boolean isEmpty() {
        return bits == 0;
    }

    private static void requireSectionIndex(int sectionIndex) {
        if (sectionIndex < 0 || sectionIndex >= TallWorldConstants.SECTION_COUNT) {
            throw new IndexOutOfBoundsException("Section index " + sectionIndex
                + " outside [0, " + TallWorldConstants.SECTION_COUNT + ")");
        }
    }
}
