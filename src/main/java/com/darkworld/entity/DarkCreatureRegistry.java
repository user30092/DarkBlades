package com.darkworld.entity;

import com.darkworld.DarkBlades;
import com.darkworld.world.biome.DarkBiomes;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkCreatureRegistry {
    private static final int SCAVENGER_ID = 1;
    private static boolean spawnsRegistered;

    private DarkCreatureRegistry() { }

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
        event.getRegistry().register(EntityEntryBuilder.<EntityScavenger>create()
                .entity(EntityScavenger.class)
                .id(new ResourceLocation(DarkBlades.MODID, "scavenger"), SCAVENGER_ID)
                .name("scavenger")
                .tracker(64, 3, true)
                .egg(0x51483E, 0xA18A69)
                .build());
    }

    /** Called after biome registration; entries are intentionally uncommon and small-group. */
    public static void registerSpawns() {
        if (spawnsRegistered) return;
        add(DarkBiomes.DEAD_FOREST, 9);
        add(DarkBiomes.ANCIENT_THICKET, 6);
        add(DarkBiomes.FORGOTTEN_PLAINS, 3);
        spawnsRegistered = true;
    }

    private static void add(Biome biome, int weight) {
        biome.getSpawnableList(EnumCreatureType.MONSTER)
                .add(new Biome.SpawnListEntry(EntityScavenger.class, weight, 1, 2));
    }
}
