package com.darkworld.core;

import java.util.List;
import net.minecraft.nbt.NBTTagCompound;

public class CommonProxy {
    public void preInit() { }
    public void init() { }
    public void handleWeatherSync(int weatherOrdinal) { }
    public void handleSettlementMapSync(NBTTagCompound payload) { }
    public void handleTallChunkSync(int dimension, int chunkX, int chunkZ, NBTTagCompound payload) { }
    public void handleTallBlockUpdate(int dimension, int x, int y, int z,
                                       long revision, NBTTagCompound state, NBTTagCompound tileEntityData) { }
    public void handleDialogueOpen(int npcId, String title, String body, List<String> choices) { }
    public void handlePlayerDataSync(double strength, double agility, double vitality,
        double intellect, double willpower, float corruption, float thermalStress,
        float stamina, float mana, int level, int experience, int experienceToNextLevel,
        int skillPoints, int[] factionReputation, int[] questStates) {
        // Dedicated server intentionally has no client implementation.
    }
}
