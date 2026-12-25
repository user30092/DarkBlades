package com.darkworld.core;

public class CommonProxy {
    public void preInit() { }
    public void init() { }

    public void handlePlayerDataSync(double strength, double agility, double vitality,
                                     double intellect, double willpower, float corruption,
                                     float stamina, float mana, int level, int experience,
                                     int experienceToNextLevel, int skillPoints) {
        // Dedicated server intentionally has no client implementation.
    }
}
