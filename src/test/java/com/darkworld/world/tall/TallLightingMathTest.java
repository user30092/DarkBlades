package com.darkworld.world.tall;

import org.junit.Test;
import static org.junit.Assert.*;

public class TallLightingMathTest {
    @Test
    public void clampsLightValuesToMinecraftNibbleRange() {
        assertEquals(0, TallLightingMath.clampLight(-4));
        assertEquals(0, TallLightingMath.clampLight(0));
        assertEquals(15, TallLightingMath.clampLight(15));
        assertEquals(15, TallLightingMath.clampLight(99));
    }

    @Test
    public void opacityAlwaysCostsAtLeastOneForLateralPropagation() {
        assertEquals(1, TallLightingMath.attenuationFromOpacity(0));
        assertEquals(1, TallLightingMath.attenuationFromOpacity(1));
        assertEquals(7, TallLightingMath.attenuationFromOpacity(7));
        assertEquals(15, TallLightingMath.attenuationFromOpacity(15));
        assertEquals(15, TallLightingMath.attenuationFromOpacity(40));
    }

    @Test
    public void propagatesLightWithCorrectAttenuation() {
        assertEquals(14, TallLightingMath.propagate(15, 0));
        assertEquals(14, TallLightingMath.propagate(15, 1));
        assertEquals(8, TallLightingMath.propagate(15, 7));
        assertEquals(0, TallLightingMath.propagate(15, 15));
        assertEquals(0, TallLightingMath.propagate(1, 0));
    }

    @Test
    public void directSkylightPreservesTransparentColumns() {
        assertEquals(15, TallLightingMath.directSky(15, 0));
        assertEquals(14, TallLightingMath.directSky(15, 1));
        assertEquals(8, TallLightingMath.directSky(15, 7));
        assertEquals(0, TallLightingMath.directSky(15, 15));
        assertEquals(0, TallLightingMath.directSky(0, 0));
    }

    @Test
    public void directSkylightClampsInputs() {
        assertEquals(15, TallLightingMath.directSky(99, 0));
        assertEquals(0, TallLightingMath.directSky(-5, 0));
        assertEquals(0, TallLightingMath.directSky(15, 99));
    }
}
