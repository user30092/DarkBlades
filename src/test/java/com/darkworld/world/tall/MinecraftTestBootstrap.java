package com.darkworld.world.tall;

import net.minecraft.init.Bootstrap;

/** Initializes vanilla block/item registries for isolated Forge unit tests. */
public final class MinecraftTestBootstrap {
    private MinecraftTestBootstrap() { }

    public static synchronized void initialize() {
        if (!Bootstrap.isRegistered()) {
            Bootstrap.register();
        }
    }
}
