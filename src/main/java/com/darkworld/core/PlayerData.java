package com.darkworld.core;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

/** Persistent, server-authoritative progression and survival data attached to a player. */
public class PlayerData {
    public static final int DATA_VERSION = 7;

    @CapabilityInject(PlayerData.class)
    public static Capability<PlayerData> CAPABILITY = null;

    private double strength = 1.0D, agility = 1.0D, vitality = 1.0D, intellect = 1.0D, willpower = 1.0D;
    private float corruption, thermalStress, stamina = 105.0F, mana = 105.0F;
    private int level = 1, experience, skillPoints;
    private final NBTTagCompound factionReputation = new NBTTagCompound();
    private final NBTTagCompound questStates = new NBTTagCompound();
    private final NBTTagCompound storyFlags = new NBTTagCompound();
    private long donationDay = Long.MIN_VALUE;
    private int donationFactionMask;

    public double getStrength() { return strength; }
    public double getAgility() { return agility; }
    public double getVitality() { return vitality; }
    public double getIntellect() { return intellect; }
    public double getWillpower() { return willpower; }
    public float getCorruption() { return corruption; }
    /** -100 is severe cold stress, +100 is severe heat stress, zero is comfortable. */
    public float getThermalStress() { return thermalStress; }
    public float getStamina() { return stamina; }
    public float getMaxStamina() { return 100.0F + (float) vitality * 5.0F; }
    public float getMana() { return mana; }
    public float getMaxMana() { return 100.0F + (float) intellect * 5.0F; }
    public int getLevel() { return level; }
    public int getExperience() { return experience; }
    public int getExperienceToNextLevel() { return experienceRequired(level); }
    public int getSkillPoints() { return skillPoints; }

    public void setFactionReputationFromSync(DarkFaction faction, int value) {
        if (faction != null) factionReputation.setInteger(faction.getKey(), Math.max(-100, Math.min(100, value)));
    }

    public int getFactionReputation(DarkFaction faction) {
        return faction == null ? 0 : Math.max(-100, Math.min(100, factionReputation.getInteger(faction.getKey())));
    }
    public int getQuestState(String questId) {
        return isValidProgressKey(questId) ? Math.max(0, Math.min(3, questStates.getInteger(questId))) : 0;
    }
    public void setQuestState(String questId, int state) {
        if (isValidProgressKey(questId)) questStates.setInteger(questId, Math.max(0, Math.min(3, state)));
    }
    public boolean getStoryFlag(String flag) { return isValidProgressKey(flag) && storyFlags.getBoolean(flag); }
    public void setStoryFlag(String flag, boolean value) { if (isValidProgressKey(flag)) storyFlags.setBoolean(flag, value); }

    /** One donation per faction per in-game day; permits reconciliation even at hostile standing. */
    public boolean tryRecordFactionDonation(DarkFaction faction, long worldDay) {
        if (faction == null || faction.ordinal() >= 31) return false;
        if (donationDay != worldDay) {
            donationDay = worldDay;
            donationFactionMask = 0;
        }
        int bit = 1 << faction.ordinal();
        if ((donationFactionMask & bit) != 0) return false;
        donationFactionMask |= bit;
        return true;
    }

    public void addFactionReputation(DarkFaction faction, int amount) {
        if (faction == null || amount == 0) return;
        int current = getFactionReputation(faction);
        factionReputation.setInteger(faction.getKey(), Math.max(-100, Math.min(100, current + amount)));
    }

    public void setResourcesFromSync(float stamina, float mana) {
        this.stamina = (float) clamp(stamina, 0.0D, getMaxStamina());
        this.mana = (float) clamp(mana, 0.0D, getMaxMana());
    }

    public void setProgressionFromSync(int level, int experience, int skillPoints) {
        this.level = Math.max(1, Math.min(1000, level));
        this.experience = Math.max(0, Math.min(experienceRequired(this.level) - 1, experience));
        this.skillPoints = Math.max(0, Math.min(1000000, skillPoints));
    }

    public void setAttributes(double strength, double agility, double vitality, double intellect, double willpower) {
        this.strength = clamp(strength, 0.0D, 1000.0D);
        this.agility = clamp(agility, 0.0D, 1000.0D);
        this.vitality = clamp(vitality, 0.0D, 1000.0D);
        this.intellect = clamp(intellect, 0.0D, 1000.0D);
        this.willpower = clamp(willpower, 0.0D, 1000.0D);
        stamina = Math.min(stamina, getMaxStamina());
        mana = Math.min(mana, getMaxMana());
    }

    public void addCorruption(float amount) {
        if (Float.isNaN(amount) || Float.isInfinite(amount)) return;
        setCorruption(corruption + amount);
    }

    public void setCorruption(float value) { corruption = (float) clamp(value, 0.0D, 100.0D); }
    public void setThermalStress(float value) { thermalStress = (float) clamp(value, -100.0D, 100.0D); }
    public void addThermalStress(float amount) {
        if (!Float.isNaN(amount) && !Float.isInfinite(amount)) setThermalStress(thermalStress + amount);
    }

    public boolean consumeStamina(float amount) {
        if (!isFinitePositive(amount) || stamina < amount) return false;
        stamina -= amount;
        return true;
    }
    public boolean consumeMana(float amount) {
        if (!isFinitePositive(amount) || mana < amount) return false;
        mana -= amount;
        return true;
    }
    public void regenerateResources(float staminaAmount, float manaAmount) {
        if (isFinitePositive(staminaAmount)) stamina = Math.min(getMaxStamina(), stamina + staminaAmount);
        if (isFinitePositive(manaAmount)) mana = Math.min(getMaxMana(), mana + manaAmount);
    }

    public void addExperience(int amount) {
        if (amount <= 0 || level >= 1000) return;
        long remaining = (long) experience + amount;
        while (remaining >= experienceRequired(level) && level < 1000) {
            remaining -= experienceRequired(level);
            level++;
            skillPoints = Math.min(1000000, skillPoints + 1);
        }
        experience = (int) Math.min(remaining, experienceRequired(level) - 1L);
    }

    public boolean upgradeAttribute(PlayerAttribute attribute) {
        if (attribute == null || skillPoints < 1) return false;
        switch (attribute) {
            case STRENGTH: if (strength >= 1000.0D) return false; strength++; break;
            case AGILITY: if (agility >= 1000.0D) return false; agility++; break;
            case VITALITY: if (vitality >= 1000.0D) return false; vitality++; break;
            case INTELLECT: if (intellect >= 1000.0D) return false; intellect++; break;
            case WILLPOWER: if (willpower >= 1000.0D) return false; willpower++; break;
            default: return false;
        }
        skillPoints--;
        stamina = Math.min(stamina, getMaxStamina());
        mana = Math.min(mana, getMaxMana());
        return true;
    }

    public boolean spendSkillPoints(int amount) {
        if (amount <= 0 || amount > skillPoints) return false;
        skillPoints -= amount;
        return true;
    }

    private static int experienceRequired(int currentLevel) {
        return (int) Math.min(1000000000L, 100L + (long) Math.max(1, currentLevel) * 50L);
    }
    private static boolean isValidProgressKey(String key) { return key != null && !key.isEmpty() && key.length() <= 64; }
    private static boolean isFinitePositive(float value) {
        return value > 0.0F && !Float.isNaN(value) && !Float.isInfinite(value);
    }

    public NBTTagCompound serializeNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("DataVersion", DATA_VERSION);
        tag.setDouble("Strength", strength); tag.setDouble("Agility", agility);
        tag.setDouble("Vitality", vitality); tag.setDouble("Intellect", intellect);
        tag.setDouble("Willpower", willpower);
        tag.setFloat("Corruption", corruption); tag.setFloat("ThermalStress", thermalStress);
        tag.setFloat("Stamina", stamina); tag.setFloat("Mana", mana);
        tag.setInteger("Level", level); tag.setInteger("Experience", experience);
        tag.setInteger("SkillPoints", skillPoints);
        tag.setTag("FactionReputation", factionReputation.copy());
        tag.setTag("QuestStates", questStates.copy());
        tag.setTag("StoryFlags", storyFlags.copy());\n        tag.setTag("StoryFlags", storyFlags.copy());
        tag.setLong("DonationDay", donationDay);
        tag.setInteger("DonationFactionMask", donationFactionMask);
        return tag;
    }

    public void deserializeNBT(NBTTagCompound tag) {
        resetToDefaults();
        if (tag == null) return;
        int version = tag.hasKey("DataVersion") ? tag.getInteger("DataVersion") : 0;
        if (version <= 0 || version > DATA_VERSION) return;
        setAttributes(tag.hasKey("Strength") ? tag.getDouble("Strength") : 1.0D,
            tag.hasKey("Agility") ? tag.getDouble("Agility") : 1.0D,
            tag.hasKey("Vitality") ? tag.getDouble("Vitality") : 1.0D,
            tag.hasKey("Intellect") ? tag.getDouble("Intellect") : 1.0D,
            tag.hasKey("Willpower") ? tag.getDouble("Willpower") : 1.0D);
        setCorruption(tag.hasKey("Corruption") ? tag.getFloat("Corruption") : 0.0F);
        if (version >= 2) {
            level = Math.max(1, Math.min(1000, tag.getInteger("Level")));
            experience = Math.max(0, Math.min(experienceRequired(level) - 1, tag.getInteger("Experience")));
            skillPoints = Math.max(0, Math.min(1000000, tag.getInteger("SkillPoints")));
            stamina = (float) clamp(tag.getFloat("Stamina"), 0.0D, getMaxStamina());
            mana = (float) clamp(tag.getFloat("Mana"), 0.0D, getMaxMana());
        }
        if (version >= 3) setThermalStress(tag.getFloat("ThermalStress"));
        if (version >= 7 && tag.hasKey("StoryFlags", 10)) {
            NBTTagCompound savedFlags = tag.getCompoundTag("StoryFlags");
            for (String key : savedFlags.getKeySet()) {
                if (isValidProgressKey(key)) storyFlags.setBoolean(key, savedFlags.getBoolean(key));
            }
        }
        if (version >= 6) {
            donationDay = tag.getLong("DonationDay");
            donationFactionMask = tag.getInteger("DonationFactionMask");
        }
        if (version >= 5 && tag.hasKey("QuestStates", 10)) {
            NBTTagCompound savedQuests = tag.getCompoundTag("QuestStates");
            for (String key : savedQuests.getKeySet()) {
                if (isValidProgressKey(key)) questStates.setInteger(key, Math.max(0, Math.min(3, savedQuests.getInteger(key))));
            }
        }
        if (version >= 4 && tag.hasKey("FactionReputation", 10)) {
            NBTTagCompound saved = tag.getCompoundTag("FactionReputation");
            for (DarkFaction faction : DarkFaction.values()) {
                int value = Math.max(-100, Math.min(100, saved.getInteger(faction.getKey())));
                if (value != 0) factionReputation.setInteger(faction.getKey(), value);
            }
        }
    }

    private void resetToDefaults() {
        strength = agility = vitality = intellect = willpower = 1.0D;
        corruption = thermalStress = 0.0F;
        stamina = mana = 105.0F;
        level = 1; experience = skillPoints = 0;
        factionReputation.removeTag("ashen_order");
        factionReputation.removeTag("blacksmiths");
        factionReputation.removeTag("last_humans");
        factionReputation.removeTag("void_cult");
        factionReputation.removeTag("ancient_guardians");
        for (String key : questStates.getKeySet().toArray(new String[0])) questStates.removeTag(key);
        for (String key : storyFlags.getKeySet().toArray(new String[0])) storyFlags.removeTag(key);\n        for (String key : storyFlags.getKeySet().toArray(new String[0])) storyFlags.removeTag(key);
        donationDay = Long.MIN_VALUE;
        donationFactionMask = 0;
    }
    private static double clamp(double value, double min, double max) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }

    public static final class Storage implements Capability.IStorage<PlayerData> {
        @Override public NBTTagCompound writeNBT(Capability<PlayerData> capability, PlayerData instance, net.minecraft.util.EnumFacing side) {
            return instance.serializeNBT();
        }
        @Override public void readNBT(Capability<PlayerData> capability, PlayerData instance, net.minecraft.util.EnumFacing side, net.minecraft.nbt.NBTBase nbt) {
            if (nbt instanceof NBTTagCompound) instance.deserializeNBT((NBTTagCompound) nbt);
        }
    }
    public static final class Provider implements ICapabilitySerializable<NBTTagCompound> {
        private final PlayerData instance = new PlayerData();
        @Override public boolean hasCapability(Capability<?> capability, net.minecraft.util.EnumFacing facing) { return capability == CAPABILITY; }
        @Override public <T> T getCapability(Capability<T> capability, net.minecraft.util.EnumFacing facing) {
            return capability == CAPABILITY ? CAPABILITY.cast(instance) : null;
        }
        @Override public NBTTagCompound serializeNBT() { return instance.serializeNBT(); }
        @Override public void deserializeNBT(NBTTagCompound nbt) { instance.deserializeNBT(nbt); }
    }
}
