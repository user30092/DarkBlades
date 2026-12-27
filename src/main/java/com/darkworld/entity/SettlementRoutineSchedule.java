package com.darkworld.entity;

/** Profession-aware day/night work windows for persistent settlement residents. */
public final class SettlementRoutineSchedule {
    private static final long DAY_LENGTH = 24000L;
    private static final long DEFAULT_WORK_START = 0L;
    private static final long DEFAULT_WORK_END = 12000L;

    private SettlementRoutineSchedule() { }

    /** Compatibility schedule for callers without a resident profession. */
    public static boolean isWorkingHours(long worldTime) {
        return isWithinWindow(worldTime, DEFAULT_WORK_START, DEFAULT_WORK_END);
    }

    /**
     * Work windows use the vanilla 24000-tick day, with start inclusive and end exclusive.
     * Night-oriented professions deliberately work across sunset and return home at dawn.
     */
    public static boolean isWorkingHours(long worldTime, SettlementProfession profession) {
        if (profession == null) return isWorkingHours(worldTime);
        switch (profession) {
            case TRADER:
                return isWithinWindow(worldTime, 1000L, 14000L);
            case BLACKSMITH:
                return isWithinWindow(worldTime, 0L, 12000L);
            case ASH_KEEPER:
                return isWithinWindow(worldTime, 2000L, 10000L);
            case VOID_ACOLYTE:
                return isWithinWindow(worldTime, 6000L, 18000L);
            case ANCIENT_SENTINEL:
                return isWithinWindow(worldTime, 12000L, 24000L);
            default:
                return isWorkingHours(worldTime);
        }
    }

    private static boolean isWithinWindow(long worldTime, long start, long end) {
        long timeOfDay = Math.floorMod(worldTime, DAY_LENGTH);
        return timeOfDay >= start && timeOfDay < end;
    }
}
