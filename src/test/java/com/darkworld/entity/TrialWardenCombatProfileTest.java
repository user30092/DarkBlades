package com.darkworld.entity;

import org.junit.Test;
import static org.junit.Assert.*;

public class TrialWardenCombatProfileTest {
    @Test public void remainsInStandardPhaseAboveHalfHealth() {
        assertSame(TrialWardenCombatProfile.STANDARD,
                TrialWardenCombatProfile.forHealth(80.01F, 160.0F));
    }

    @Test public void entersEnragedPhaseAtHalfHealth() {
        assertSame(TrialWardenCombatProfile.ENRAGED,
                TrialWardenCombatProfile.forHealth(80.0F, 160.0F));
        assertSame(TrialWardenCombatProfile.ENRAGED,
                TrialWardenCombatProfile.forHealth(1.0F, 160.0F));
    }

    @Test public void enragedShockwaveIsStrongerAndMoreFrequent() {
        TrialWardenCombatProfile standard = TrialWardenCombatProfile.STANDARD;
        TrialWardenCombatProfile enraged = TrialWardenCombatProfile.ENRAGED;
        assertTrue(enraged.getShockwaveRadius() > standard.getShockwaveRadius());
        assertTrue(enraged.getShockwaveDamage() > standard.getShockwaveDamage());
        assertTrue(enraged.getShockwaveCooldown() < standard.getShockwaveCooldown());
        assertTrue(enraged.getKnockback() > standard.getKnockback());
    }

    @Test public void invalidHealthUsesSafeStandardProfile() {
        assertSame(TrialWardenCombatProfile.STANDARD,
                TrialWardenCombatProfile.forHealth(1.0F, 0.0F));
        assertSame(TrialWardenCombatProfile.STANDARD,
                TrialWardenCombatProfile.forHealth(Float.NaN, 160.0F));
    }
}
