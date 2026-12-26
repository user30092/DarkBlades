package com.darkworld.entity;

import org.junit.Test;
import static org.junit.Assert.*;

public class SettlementRoutineScheduleTest {
    @Test public void workdayRunsFromDawnUntilDusk() {
        assertTrue(SettlementRoutineSchedule.isWorkingHours(0L));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(11999L));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(12000L));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(23999L));
    }

    @Test public void scheduleRepeatsAcrossWorldDays() {
        assertTrue(SettlementRoutineSchedule.isWorkingHours(24000L));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(35999L));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(36000L));
        assertFalse(SettlementRoutineSchedule.isWorkingHours(48000L));
        assertTrue(SettlementRoutineSchedule.isWorkingHours(-24000L));
    }
}
