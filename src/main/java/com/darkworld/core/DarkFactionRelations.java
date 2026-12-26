package com.darkworld.core;

/**
 * Deterministic faction-vs-faction diplomacy.
 *
 * Player reputation remains an immutable input to this calculation: rival pressure
 * only changes the standing an NPC uses for its response.
 */
public final class DarkFactionRelations {
    private DarkFactionRelations() { }

    public static boolean areRivals(DarkFaction first, DarkFaction second) {
        if (first == null || second == null || first == second) return false;
        return (first == DarkFaction.ASHEN_ORDER && second == DarkFaction.VOID_CULT)
                || (first == DarkFaction.VOID_CULT && second == DarkFaction.ASHEN_ORDER)
                || (first == DarkFaction.VOID_CULT && second == DarkFaction.ANCIENT_GUARDIANS)
                || (first == DarkFaction.ANCIENT_GUARDIANS && second == DarkFaction.VOID_CULT);
    }

    public static DarkFactionStanding getEffectiveStanding(PlayerData data, DarkFaction faction) {
        if (faction == null) return DarkFactionStanding.NEUTRAL;
        if (data == null) return DarkFactionStanding.NEUTRAL;

        int tier = faction.getStanding(data.getFactionReputation(faction)).ordinal();
        int pressure = 0;
        int relief = 0;
        for (DarkFaction other : DarkFaction.values()) {
            if (!areRivals(faction, other)) continue;
            DarkFactionStanding rivalStanding = other.getStanding(data.getFactionReputation(other));
            if (rivalStanding == DarkFactionStanding.ALLIED) pressure += 2;
            else if (rivalStanding == DarkFactionStanding.FRIENDLY) pressure += 1;
            else if (rivalStanding == DarkFactionStanding.HOSTILE) relief += 1;
        }
        tier = Math.max(0, Math.min(DarkFactionStanding.values().length - 1, tier - pressure + relief));
        return DarkFactionStanding.values()[tier];
    }
}
