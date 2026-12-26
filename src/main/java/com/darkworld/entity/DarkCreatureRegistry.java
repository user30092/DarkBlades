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
    private static final int SCAVENGER_ID = 1, ASHLING_ID = 2, MARSH_VERMIN_ID = 3,
            SETTLEMENT_NPC_ID = 4, TRIAL_WARDEN_ID = 5;
    private static boolean spawnsRegistered;
    private DarkCreatureRegistry() { }

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
        event.getRegistry().registerAll(
                EntityEntryBuilder.<EntityScavenger>create().entity(EntityScavenger.class)
                        .id(new ResourceLocation(DarkBlades.MODID, "scavenger"), SCAVENGER_ID)
                        .name("scavenger").tracker(64, 3, true).egg(0x51483E, 0xA18A69).build(),
                EntityEntryBuilder.<EntityAshling>create().entity(EntityAshling.class)
                        .id(new ResourceLocation(DarkBlades.MODID, "ashling"), ASHLING_ID)
                        .name("ashling").tracker(64, 3, true).egg(0x51483E, 0xD17B3D).build(),
                EntityEntryBuilder.<EntityMarshVermin>create().entity(EntityMarshVermin.class)
                        .id(new ResourceLocation(DarkBlades.MODID, "marsh_vermin"), MARSH_VERMIN_ID)
                        .name("marsh_vermin").tracker(64, 3, true).egg(0x293A32, 0x8B7650).build(),
                EntityEntryBuilder.<EntitySettlementNPC>create().entity(EntitySettlementNPC.class)
                        .id(new ResourceLocation(DarkBlades.MODID, "settlement_npc"), SETTLEMENT_NPC_ID)
                        .name("settlement_npc").tracker(80, 3, true).egg(0xC6A77B, 0x51483E).build(),
                EntityEntryBuilder.<EntityTrialWarden>create().entity(EntityTrialWarden.class)
                        .id(new ResourceLocation(DarkBlades.MODID, "trial_warden"), TRIAL_WARDEN_ID)
                        .name("trial_warden").tracker(96, 3, true).egg(0x33243F, 0x9A6BC2).build()
        );
    }

    public static void registerSpawns() {
        if (spawnsRegistered) return;
        addScavenger(DarkBiomes.DEAD_FOREST, 9);
        addScavenger(DarkBiomes.ANCIENT_THICKET, 6);
        addScavenger(DarkBiomes.FORGOTTEN_PLAINS, 3);
        addAshling(DarkBiomes.ASHEN_WASTES, 8);
        addMarshVermin(DarkBiomes.BLACK_MARSH, 7);
        addAshling(DarkBiomes.ABYSSAL_REACH, 5);
        addScavenger(DarkBiomes.FORGOTTEN_KINGDOM, 4);
        addAshling(DarkBiomes.ASHEN_LIMIT, 7);
        spawnsRegistered = true;
    }

    private static void addScavenger(Biome biome, int weight) {
        biome.getSpawnableList(EnumCreatureType.MONSTER).add(
                new Biome.SpawnListEntry(EntityScavenger.class, weight, 1, 2));
    }

    private static void addAshling(Biome biome, int weight) {
        biome.getSpawnableList(EnumCreatureType.MONSTER).add(
                new Biome.SpawnListEntry(EntityAshling.class, weight, 2, 3));
    }

    private static void addMarshVermin(Biome biome, int weight) {
        biome.getSpawnableList(EnumCreatureType.MONSTER).add(
                new Biome.SpawnListEntry(EntityMarshVermin.class, weight, 1, 2));
    }
}
