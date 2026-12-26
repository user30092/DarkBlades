package com.darkworld.entity;

public enum SettlementProfession {
    TRADER(0, "trader"), BLACKSMITH(1, "blacksmith"), ASH_KEEPER(2, "ash_keeper"),
    VOID_ACOLYTE(3, "void_acolyte"), ANCIENT_SENTINEL(4, "ancient_sentinel");
    private final int id;
    private final String key;
    SettlementProfession(int id, String key) { this.id = id; this.key = key; }
    public int getId() { return id; }
    public String getKey() { return key; }
    public static SettlementProfession byId(int id) {
        for (SettlementProfession value : values()) if (value.id == id) return value;
        return TRADER;
    }
}
