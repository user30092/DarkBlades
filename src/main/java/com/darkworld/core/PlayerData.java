package com.darkworld.core;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

/** Persistent, server-authoritative progression data attached to a player. */
public class PlayerData {
    public static final int DATA_VERSION = 1;

    @CapabilityInject(PlayerData.class)
    public static Capability<PlayerData> CAPABILITY = null;

    private double strength = 1.0D;
    private double agility = 1.0D;
    private double vitality = 1.0D;
    private double intellect = 1.0D;
    private double willpower = 1.0D;
    private float corruption = 0.0F;

    public double getStrength() { return strength; }
    public double getAgility() { return agility; }
    public double getVitality() { return vitality; }
    public double getIntellect() { return intellect; }
    public double getWillpower() { return willpower; }
    public float getCorruption() { return corruption; }

    public void setAttributes(double strength, double agility, double vitality,
                              double intellect, double willpower) {
        this.strength = clamp(strength, 0.0D, 1000.0D);
        this.agility = clamp(agility, 0.0D, 1000.0D);
        this.vitality = clamp(vitality, 0.0D, 1000.0D);
        this.intellect = clamp(intellect, 0.0D, 1000.0D);
        this.willpower = clamp(willpower, 0.0D, 1000.0D);
    }

    public void setCorruption(float value) {
        corruption = (float) clamp(value, 0.0D, 100.0D);
    }

    public NBTTagCompound serializeNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("DataVersion", DATA_VERSION);
        tag.setDouble("Strength", strength);
        tag.setDouble("Agility", agility);
        tag.setDouble("Vitality", vitality);
        tag.setDouble("Intellect", intellect);
        tag.setDouble("Willpower", willpower);
        tag.setFloat("Corruption", corruption);
        return tag;
    }

    public void deserializeNBT(NBTTagCompound tag) {
        resetToDefaults();
        if (tag == null) return;

        int version = tag.hasKey("DataVersion") ? tag.getInteger("DataVersion") : 0;
        if (version <= 0 || version > DATA_VERSION) {
            // Legacy data has no progression; unknown future schemas are not reinterpreted.
            return;
        }

        setAttributes(
            tag.hasKey("Strength") ? tag.getDouble("Strength") : 1.0D,
            tag.hasKey("Agility") ? tag.getDouble("Agility") : 1.0D,
            tag.hasKey("Vitality") ? tag.getDouble("Vitality") : 1.0D,
            tag.hasKey("Intellect") ? tag.getDouble("Intellect") : 1.0D,
            tag.hasKey("Willpower") ? tag.getDouble("Willpower") : 1.0D
        );
        setCorruption(tag.hasKey("Corruption") ? tag.getFloat("Corruption") : 0.0F);
    }

    private void resetToDefaults() {
        strength = agility = vitality = intellect = willpower = 1.0D;
        corruption = 0.0F;
    }

    private static double clamp(double value, double min, double max) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }

    public static final class Storage implements Capability.IStorage<PlayerData> {
        @Override
        public NBTTagCompound writeNBT(Capability<PlayerData> capability, PlayerData instance,
                                       net.minecraft.util.EnumFacing side) {
            return instance.serializeNBT();
        }

        @Override
        public void readNBT(Capability<PlayerData> capability, PlayerData instance,
                            net.minecraft.util.EnumFacing side, net.minecraft.nbt.NBTBase nbt) {
            if (nbt instanceof NBTTagCompound) instance.deserializeNBT((NBTTagCompound) nbt);
        }
    }

    public static final class Provider implements ICapabilitySerializable<NBTTagCompound> {
        private final PlayerData instance = new PlayerData();

        @Override
        public boolean hasCapability(Capability<?> capability, net.minecraft.util.EnumFacing facing) {
            return capability == CAPABILITY;
        }

        @Override
        public <T> T getCapability(Capability<T> capability, net.minecraft.util.EnumFacing facing) {
            return capability == CAPABILITY ? CAPABILITY.cast(instance) : null;
        }

        @Override
        public NBTTagCompound serializeNBT() { return instance.serializeNBT(); }

        @Override
        public void deserializeNBT(NBTTagCompound nbt) { instance.deserializeNBT(nbt); }
    }
}
