package com.darkworld.entity;

import org.junit.Test;
import static org.junit.Assert.*;

public class SettlementProfessionTest {
    @Test public void forgottenPlainsFavorCivilianProfessions() {
        assertEquals(SettlementProfession.TRADER, SettlementProfession.forSettlementRoll(0, false));
        assertEquals(SettlementProfession.TRADER, SettlementProfession.forSettlementRoll(34, false));
        assertEquals(SettlementProfession.BLACKSMITH, SettlementProfession.forSettlementRoll(35, false));
        assertEquals(SettlementProfession.ASH_KEEPER, SettlementProfession.forSettlementRoll(60, false));
        assertEquals(SettlementProfession.VOID_ACOLYTE, SettlementProfession.forSettlementRoll(80, false));
        assertEquals(SettlementProfession.ANCIENT_SENTINEL, SettlementProfession.forSettlementRoll(90, false));
    }

    @Test public void ancientThicketFavorsItsLoreProfessions() {
        assertEquals(SettlementProfession.TRADER, SettlementProfession.forSettlementRoll(0, true));
        assertEquals(SettlementProfession.BLACKSMITH, SettlementProfession.forSettlementRoll(10, true));
        assertEquals(SettlementProfession.ASH_KEEPER, SettlementProfession.forSettlementRoll(20, true));
        assertEquals(SettlementProfession.VOID_ACOLYTE, SettlementProfession.forSettlementRoll(45, true));
        assertEquals(SettlementProfession.ANCIENT_SENTINEL, SettlementProfession.forSettlementRoll(70, true));
    }

    @Test public void professionSelectionIsStableForOutOfRangeRolls() {
        assertEquals(SettlementProfession.forSettlementRoll(15, true),
                SettlementProfession.forSettlementRoll(115, true));
        assertEquals(SettlementProfession.forSettlementRoll(95, false),
                SettlementProfession.forSettlementRoll(-5, false));
    }
}
