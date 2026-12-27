package com.darkworld.entity;

import org.junit.Test;
import static org.junit.Assert.*;

public class SettlementRoutineScheduleTest {
    @Test public void defaultWorkdayRunsFromDawnUntilDusk() {
        assertTrue(SettlementRoutineSchedule.isWorkingHours(0L));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(11999L));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(12000L));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(23999L));
    }

    @Test public void scheduleRepeatsAcrossWorldDays() {
        assertTrue(SettlementRoutineSchedule.isWorkingHours(24000L));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(35999L));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(36000L));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(48000L));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(-24000L));
    }

    @Test public void professionsHaveDistinctWorkWindows() {
        assertFalse(SettlementRoutineSchedule.isWorkingHours(500L, SettlementProfession.TRADER));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(1000L, SettlementProfession.TRADER));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(13999L, SettlementProfession.TRADER));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(14000L, SettlementProfession.TRADER));

        assertTrue(SettlementRoutineSchedule.isWorkingHours(0L, SettlementProfession.BLACKSMITH));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(12000L, SettlementProfession.BLACKSMITH));

        assertFalse(SettlementRoutineSchedule.isWorkingHours(1999L, SettlementProfession.ASH_KEEPER));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(2000L, SettlementProfession.ASH_KEEPER));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(10000L, SettlementProfession.ASH_KEEPER));

        assertFalse(SettlementRoutineSchedule.isWorkingHours(5999L, SettlementProfession.VOID_ACOLYTE));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(6000L, SettlementProfession.VOID_ACOLYTE));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(17999L, SettlementProfession.VOID_ACOLYTE));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(18000L, SettlementProfession.VOID_ACOLYTE));

        assertFalse(SettlementRoutineSchedule.isWorkingHours(11999L, SettlementProfession.ANCIENT_SENTINEL));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(12000L, SettlementProfession.ANCIENT_SENTINEL));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(23999L, SettlementProfession.ANCIENT_SENTINEL));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(24000L, SettlementProfession.ANCIENT_SENTINEL));
    }

    @Test public void professionScheduleWrapsAcrossNegativeAndLaterDays() {
        assertTrue(SettlementRoutineSchedule.isWorkingHours(30000L, SettlementProfession.VOID_ACOLYTE));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(-18000L, SettlementProfession.VOID_ACOLYTE));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(-12000L, SettlementProfession.ANCIENT_SENTINEL));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(24000L, null));
    }
}
