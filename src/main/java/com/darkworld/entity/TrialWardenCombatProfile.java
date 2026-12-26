package com.darkworld.entity;

/** Immutable tuning for the Trial Warden's two combat phases. */
public final class TrialWardenCombatProfile {
    public static final TrialWardenCombatProfile STANDARD =
            new TrialWardenCombatProfile(4.5D, 6.0F, 105, 1.0F);
    public static final TrialWardenCombatProfile ENRAGED =
            new TrialWardenCombatProfile(6.5D, 8.0F, 75, 1.35F);

    private final double shockwaveRadius;
    private final float shockwaveDamage;
    private final int shockwaveCooldown;
    private final float knockback;

    private TrialWardenCombatProfile(double radius, float damage, int cooldown, float knockback) {
        this.shockwaveRadius = radius;
        this.shockwaveDamage = damage;
        this.shockwaveCooldown = cooldown;
        this.knockback = knockback;
    }

    public double getShockwaveRadius() { return shockwaveRadius; }
    public float getShockwaveDamage() { return shockwaveDamage; }
    public int getShockwaveCooldown() { return shockwaveCooldown; }
    public float getKnockback() { return knockback; }

    public static TrialWardenCombatProfile forHealth(float health, float maxHealth) {
        if (maxHealth <= 0.0F || Float.isNaN(health) || Float.isNaN(maxHealth))
            return STANDARD;
        return health <= maxHealth * 0.5F ? ENRAGED : STANDARD;
    }
}
