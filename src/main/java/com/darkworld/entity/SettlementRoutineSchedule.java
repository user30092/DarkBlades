package com.darkworld.entity;

/** Shared day/night schedule boundaries for settlement residents. */
public final class SettlementRoutineSchedule {
    private static final long DAY_LENGTH = 24000L;
    private static final long WORKDAY_LENGTH = 12000L;

    private SettlementRoutineSchedule() { }

    public static boolean isWorkingHours(long worldTime) {
        return Math.floorMod(worldTime, DAY_LENGTH) < WORKDAY_LENGTH;
    }
}
