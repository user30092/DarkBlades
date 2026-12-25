package com.darkworld.core;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;

/** Save-wide state stored once in the overworld MapStorage and shared by all dimensions. */
public final class WorldData extends WorldSavedData {
    public static final String DATA_NAME = "dark_world_state";
    public static final int DATA_VERSION = 1;

    private float globalCorruption;
    private NBTTagCompound flags = new NBTTagCompound();

    public WorldData(String name) {
        super(name);
    }

    /** Returns server-owned data, or null when called without a logical server. */
    public static WorldData get(World world) {
        if (world == null || world.isRemote) return null;
        MinecraftServer server = world.getMinecraftServer();
        if (server == null) return null;
        WorldServer overworld = server.getWorld(0);
        if (overworld == null) return null;

        MapStorage storage = overworld.getPerWorldStorage();
        WorldData data = (WorldData) storage.getOrLoadData(WorldData.class, DATA_NAME);
        if (data == null) {
            data = new WorldData(DATA_NAME);
            storage.setData(DATA_NAME, data);
        }
        return data;
    }

    public float getGlobalCorruption() {
        return globalCorruption;
    }

    public void setGlobalCorruption(float value) {
        float safe = (float) Math.max(0.0D, Math.min(100.0D,
            Float.isNaN(value) || Float.isInfinite(value) ? 0.0D : value));
        if (Float.compare(globalCorruption, safe) != 0) {
            globalCorruption = safe;
            markDirty();
        }
    }

    public boolean getFlag(String key) {
        return isValidKey(key) && flags.getBoolean(key);
    }

    public void setFlag(String key, boolean value) {
        if (!isValidKey(key)) return;
        if (!flags.hasKey(key) || flags.getBoolean(key) != value) {
            flags.setBoolean(key, value);
            markDirty();
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        globalCorruption = 0.0F;
        flags = new NBTTagCompound();
        int version = compound.hasKey("DataVersion") ? compound.getInteger("DataVersion") : 0;
        if (version < 0 || version > DATA_VERSION) return;
        if (version >= 1) {
            setGlobalCorruption(compound.getFloat("GlobalCorruption"));
            if (compound.hasKey("Flags", 10)) flags = compound.getCompoundTag("Flags");
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        compound.setInteger("DataVersion", DATA_VERSION);
        compound.setFloat("GlobalCorruption", globalCorruption);
        compound.setTag("Flags", flags.copy());
        return compound;
    }

    private static boolean isValidKey(String key) {
        return key != null && !key.isEmpty() && key.length() <= 64;
    }
}
