package com.darkworld.environment;

/** Regional weather states; presentation is deliberately decoupled from this server state. */
public enum DarkWeatherType {
    CLEAR("clear"), RAIN("rain"), HEAVY_RAIN("heavy_rain"),
    FOG("fog"), SNOWSTORM("snowstorm"), ASHFALL("ashfall");

    private final String id;
    DarkWeatherType(String id) { this.id = id; }
    public String getId() { return id; }

    public static DarkWeatherType fromId(String id) {
        for (DarkWeatherType type : values()) if (type.id.equals(id)) return type;
        return CLEAR;
    }
}
