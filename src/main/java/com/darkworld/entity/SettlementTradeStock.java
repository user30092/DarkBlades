package com.darkworld.entity;

import net.minecraft.nbt.NBTTagCompound;

/**
 * Small per-resident stock ledger for repeatable settlement consumable trades.
 * Stock is shared by all players trading with this resident and refreshes by world day.
 */
public final class SettlementTradeStock {
    public static final int TRADER_DAILY_STOCK = 8;
    public static final int ASH_KEEPER_DAILY_STOCK = 4;

    private long stockDay = Long.MIN_VALUE;
    private int traderRemaining = TRADER_DAILY_STOCK;
    private int ashKeeperRemaining = ASH_KEEPER_DAILY_STOCK;

    public boolean supports(SettlementProfession profession) {
        return profession == SettlementProfession.TRADER
                || profession == SettlementProfession.ASH_KEEPER;
    }

    public int getRemaining(SettlementProfession profession, long day) {
        refresh(day);
        if (profession == SettlementProfession.TRADER) return traderRemaining;
        if (profession == SettlementProfession.ASH_KEEPER) return ashKeeperRemaining;
        return Integer.MAX_VALUE;
    }

    public boolean hasStock(SettlementProfession profession, long day) {
        return !supports(profession) || getRemaining(profession, day) > 0;
    }

    /** Consumes one unit only after the caller has validated the full trade payment. */
    public boolean consume(SettlementProfession profession, long day) {
        if (!supports(profession)) return true;
        refresh(day);
        if (profession == SettlementProfession.TRADER) {
            if (traderRemaining <= 0) return false;
            traderRemaining--;
            return true;
        }
        if (ashKeeperRemaining <= 0) return false;
        ashKeeperRemaining--;
        return true;
    }

    private void refresh(long day) {
        if (stockDay == day) return;
        stockDay = day;
        traderRemaining = TRADER_DAILY_STOCK;
        ashKeeperRemaining = ASH_KEEPER_DAILY_STOCK;
    }

    public void readFromNBT(NBTTagCompound tag) {
        if (!tag.hasKey("TradeStockDay", 4)) return;
        stockDay = tag.getLong("TradeStockDay");
        traderRemaining = clamp(tag.getInteger("TraderStock"), TRADER_DAILY_STOCK);
        ashKeeperRemaining = clamp(tag.getInteger("AshKeeperStock"), ASH_KEEPER_DAILY_STOCK);
    }

    public void writeToNBT(NBTTagCompound tag) {
        tag.setLong("TradeStockDay", stockDay);
        tag.setInteger("TraderStock", traderRemaining);
        tag.setInteger("AshKeeperStock", ashKeeperRemaining);
    }

    private static int clamp(int value, int maximum) {
        return Math.max(0, Math.min(maximum, value));
    }
}
