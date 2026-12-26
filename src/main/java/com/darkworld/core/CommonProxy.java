package com.darkworld.core;

import java.util.List;

public class CommonProxy {
    public void preInit() { }
    public void init() { }
    public void handleWeatherSync(int weatherOrdinal) { }
    public void handleDialogueOpen(int npcId, String title, String body, List<String> choices) { }
    public void handlePlayerDataSync(double strength, double agility, double vitality,
        double intellect, double willpower, float corruption, float thermalStress,
        float stamina, float mana, int level, int experience, int experienceToNextLevel,
        int skillPoints, int[] factionReputation, int[] questStates) {
        // Dedicated server intentionally has no client implementation.
    }
}
