package com.darkworld.entity;

public enum SettlementProfession {
    TRADER(0, "trader"), BLACKSMITH(1, "blacksmith"), ASH_KEEPER(2, "ash_keeper"),
    VOID_ACOLYTE(3, "void_acolyte"), ANCIENT_SENTINEL(4, "ancient_sentinel");
    private final int id;
    private final String key;
    SettlementProfession(int id, String key) { this.id = id; this.key = key; }
    public int getId() { return id; }
    public String getKey() { return key; }

    /** Weighted, deterministic profession selection for the two authored hamlet regions. */
    public static SettlementProfession forSettlementRoll(int roll, boolean ancientThicket) {
        int value = Math.floorMod(roll, 100);
        if (ancientThicket) {
            if (value < 10) return TRADER;
            if (value < 20) return BLACKSMITH;
            if (value < 45) return ASH_KEEPER;
            if (value < 70) return VOID_ACOLYTE;
            return ANCIENT_SENTINEL;
        }
        if (value < 35) return TRADER;
        if (value < 60) return BLACKSMITH;
        if (value < 80) return ASH_KEEPER;
        if (value < 90) return VOID_ACOLYTE;
        return ANCIENT_SENTINEL;
    }

    public static SettlementProfession byId(int id) {
        for (SettlementProfession value : values()) if (value.id == id) return value;
        return TRADER;
    }
}
