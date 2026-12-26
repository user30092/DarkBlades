package com.darkworld.world.tall;

import com.darkworld.world.dimension.DarkDimensions;

/** Dimension policy for the native DarkBlades tall-world implementation. */
public final class TallWorldRegistry {
    private TallWorldRegistry() { }

    public static boolean isTallDimension(int dimensionId) {
        return DarkDimensions.isDarkDimension(dimensionId);
    }

    public static int getMinY(int dimensionId) {
        requireTallDimension(dimensionId);
        return TallWorldConstants.MIN_Y;
    }

    public static int getMaxYExclusive(int dimensionId) {
        requireTallDimension(dimensionId);
        return TallWorldConstants.MAX_Y_EXCLUSIVE;
    }

    public static int getSectionCount(int dimensionId) {
        requireTallDimension(dimensionId);
        return TallWorldConstants.SECTION_COUNT;
    }

    public static void requireTallDimension(int dimensionId) {
        if (!isTallDimension(dimensionId)) {
            throw new IllegalArgumentException("Dimension " + dimensionId
                + " is not registered as a DarkBlades tall dimension");
        }
    }
}
