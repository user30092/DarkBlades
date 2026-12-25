package com.darkworld.core;

public class CommonProxy {
    public void preInit() {
    }

    public void init() {
    }

    public void handlePlayerDataSync(double strength, double agility, double vitality,
                                     double intellect, double willpower, float corruption) {
        // Dedicated server intentionally has no client implementation.
    }
}
