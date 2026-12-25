package com.darkworld.client;

import com.darkworld.environment.DarkWeatherType;

public final class DarkClientWeather {
    private static volatile DarkWeatherType current = DarkWeatherType.CLEAR;
    private DarkClientWeather() { }
    public static DarkWeatherType get() { return current; }
    public static void set(int ordinal) {
        DarkWeatherType[] values = DarkWeatherType.values();
        current = ordinal >= 0 && ordinal < values.length ? values[ordinal] : DarkWeatherType.CLEAR;
    }
}
