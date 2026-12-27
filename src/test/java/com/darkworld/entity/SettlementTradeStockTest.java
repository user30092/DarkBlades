package com.darkworld.entity;

import net.minecraft.nbt.NBTTagCompound;
import org.junit.Test;
import static org.junit.Assert.*;

public class SettlementTradeStockTest {
    @Test public void traderAndAshKeeperHaveIndependentDailyQuotas() {
        SettlementTradeStock stock = new SettlementTradeStock();
        for (int i = 0; i < SettlementTradeStock.TRADER_DAILY_STOCK; i++)
            assertTrue(stock.consume(SettlementProfession.TRADER, 4L));
        assertFalse(stock.hasStock(SettlementProfession.TRADER, 4L));
        assertTrue(stock.hasStock(SettlementProfession.ASH_KEEPER, 4L));
        assertEquals(SettlementTradeStock.ASH_KEEPER_DAILY_STOCK,
                stock.getRemaining(SettlementProfession.ASH_KEEPER, 4L));
    }

    @Test public void stockRestocksWhenWorldDayChanges() {
        SettlementTradeStock stock = new SettlementTradeStock();
        assertTrue(stock.consume(SettlementProfession.TRADER, 10L));
        assertEquals(SettlementTradeStock.TRADER_DAILY_STOCK - 1,
                stock.getRemaining(SettlementProfession.TRADER, 10L));
        assertEquals(SettlementTradeStock.TRADER_DAILY_STOCK,
                stock.getRemaining(SettlementProfession.TRADER, 11L));
    }

    @Test public void stockSurvivesNbtRoundTrip() {
        SettlementTradeStock original = new SettlementTradeStock();
        original.consume(SettlementProfession.TRADER, 25L);
        original.consume(SettlementProfession.ASH_KEEPER, 25L);
        NBTTagCompound tag = new NBTTagCompound();
        original.writeToNBT(tag);
        SettlementTradeStock restored = new SettlementTradeStock();
        restored.readFromNBT(tag);
        assertEquals(SettlementTradeStock.TRADER_DAILY_STOCK - 1,
                restored.getRemaining(SettlementProfession.TRADER, 25L));
        assertEquals(SettlementTradeStock.ASH_KEEPER_DAILY_STOCK - 1,
                restored.getRemaining(SettlementProfession.ASH_KEEPER, 25L));
    }

    @Test public void unsupportedProfessionsAreNotLimitedByThisLedger() {
        SettlementTradeStock stock = new SettlementTradeStock();
        assertTrue(stock.hasStock(SettlementProfession.BLACKSMITH, 0L));
        assertTrue(stock.consume(SettlementProfession.BLACKSMITH, 0L));
    }

    @Test public void malformedSavedCountsAreClamped() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setLong("TradeStockDay", 2L);
        tag.setInteger("TraderStock", 999);
        tag.setInteger("AshKeeperStock", -50);
        SettlementTradeStock restored = new SettlementTradeStock();
        restored.readFromNBT(tag);
        assertEquals(SettlementTradeStock.TRADER_DAILY_STOCK,
                restored.getRemaining(SettlementProfession.TRADER, 2L));
        assertEquals(0, restored.getRemaining(SettlementProfession.ASH_KEEPER, 2L));
    }
}
