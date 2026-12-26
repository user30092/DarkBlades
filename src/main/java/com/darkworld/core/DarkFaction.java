package com.darkworld.core;

public enum DarkFaction {
    ASHEN_ORDER("ashen_order"),
    BLACKSMITHS("blacksmiths"),
    LAST_HUMANS("last_humans"),
    VOID_CULT("void_cult"),
    ANCIENT_GUARDIANS("ancient_guardians");

    private final String key;
    DarkFaction(String key) { this.key = key; }
    public String getKey() { return key; }

    public DarkFactionStanding getStanding(int reputation) {
        return DarkFactionStanding.fromReputation(reputation);
    }

    public static DarkFaction byKey(String key) {
        if (key != null) for (DarkFaction faction : values())
            if (faction.key.equals(key)) return faction;
        return null;
    }
}
