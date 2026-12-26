package com.darkworld.core;

/** Reputation bands shared by NPC diplomacy, trade rules and the Chronicle. */
public enum DarkFactionStanding {
    HOSTILE("hostile", -100, -50),
    UNFRIENDLY("unfriendly", -49, -20),
    NEUTRAL("neutral", -19, 24),
    FRIENDLY("friendly", 25, 59),
    ALLIED("allied", 60, 100);

    private final String key;
    private final int minimum;
    private final int maximum;

    DarkFactionStanding(String key, int minimum, int maximum) {
        this.key = key;
        this.minimum = minimum;
        this.maximum = maximum;
    }

    public String getKey() { return key; }
    public int getMinimum() { return minimum; }
    public int getMaximum() { return maximum; }

    public static DarkFactionStanding fromReputation(int reputation) {
        int value = Math.max(-100, Math.min(100, reputation));
        for (DarkFactionStanding standing : values()) {
            if (value >= standing.minimum && value <= standing.maximum) return standing;
        }
        return NEUTRAL;
    }
}
