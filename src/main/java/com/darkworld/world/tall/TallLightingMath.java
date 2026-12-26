package com.darkworld.world.tall;

/** Pure light-value calculations shared by the tall lighting solver and tests. */
public final class TallLightingMath {
    private TallLightingMath() { }

    public static int clampLight(int value) {
        return Math.max(0, Math.min(15, value));
    }

    /** Minecraft-style propagation loses at least one level per block. */
    public static int attenuationFromOpacity(int opacity) {
        int clamped = clampLight(opacity);
        return clamped >= 15 ? 15 : Math.max(1, clamped);
    }

    public static int propagate(int currentLight, int targetOpacity) {
        int current = clampLight(currentLight);
        int loss = attenuationFromOpacity(targetOpacity);
        return current > loss ? current - loss : 0;
    }

    /** Direct vertical skylight: transparent blocks preserve light; opaque stop it. */
    public static int directSky(int lightAbove, int opacity) {
        int above = clampLight(lightAbove);
        int clampedOpacity = clampLight(opacity);
        if (clampedOpacity >= 15) return 0;
        if (clampedOpacity == 0) return above;
        return Math.max(0, above - clampedOpacity);
    }
}
