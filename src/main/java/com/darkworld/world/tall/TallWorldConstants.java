package com.darkworld.world.tall;

/** Canonical vertical layout for DarkBlades-owned tall dimensions. */
public final class TallWorldConstants {
    public static final int MIN_Y = 0;
    public static final int MAX_Y_EXCLUSIVE = 384;
    public static final int HEIGHT = MAX_Y_EXCLUSIVE - MIN_Y;
    public static final int SECTION_SHIFT = 4;
    public static final int SECTION_SIZE = 1 << SECTION_SHIFT;
    public static final int SECTION_MASK = SECTION_SIZE - 1;
    public static final int SECTION_COUNT = HEIGHT >> SECTION_SHIFT;

    private TallWorldConstants() { }

    static {
        if ((HEIGHT & SECTION_MASK) != 0 || SECTION_COUNT != 24) {
            throw new ExceptionInInitializerError("Invalid DarkBlades tall-world section layout");
        }
    }
}
