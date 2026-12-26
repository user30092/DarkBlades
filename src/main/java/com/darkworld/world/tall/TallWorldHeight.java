package com.darkworld.world.tall;

/** Coordinate conversion helpers shared by storage, generation and networking. */
public final class TallWorldHeight {
    private TallWorldHeight() { }

    public static boolean contains(int y) {
        return y >= TallWorldConstants.MIN_Y && y < TallWorldConstants.MAX_Y_EXCLUSIVE;
    }

    public static void requireValid(int y) {
        if (!contains(y)) {
            throw new IndexOutOfBoundsException("Y=" + y + " outside DarkBlades tall range ["
                + TallWorldConstants.MIN_Y + ", " + TallWorldConstants.MAX_Y_EXCLUSIVE + ")");
        }
    }

    public static int sectionIndex(int y) {
        requireValid(y);
        return (y - TallWorldConstants.MIN_Y) >> TallWorldConstants.SECTION_SHIFT;
    }

    public static int localY(int y) {
        requireValid(y);
        return (y - TallWorldConstants.MIN_Y) & TallWorldConstants.SECTION_MASK;
    }

    public static int sectionBaseY(int sectionIndex) {
        if (sectionIndex < 0 || sectionIndex >= TallWorldConstants.SECTION_COUNT) {
            throw new IndexOutOfBoundsException("Section index " + sectionIndex
                + " outside [0, " + TallWorldConstants.SECTION_COUNT + ")");
        }
        return TallWorldConstants.MIN_Y + (sectionIndex << TallWorldConstants.SECTION_SHIFT);
    }
}
