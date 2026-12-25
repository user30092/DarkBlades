package com.darkworld.world.biome;

import com.darkworld.DarkBlades;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Registry and vanilla world-type biome-pool integration for the first seven regions. */
@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkBiomes {
    public static final DarkBiome DEAD_FOREST = DarkBiome.create("dead_forest", 0.65F, 0.35F, 0.12F, 0.18F, 0x555B48, false, Blocks.DIRT.getDefaultState(), Blocks.STONE.getDefaultState());
    public static final DarkBiome BLACK_MARSH = DarkBiome.create("black_marsh", 0.85F, 0.95F, -0.08F, 0.06F, 0x263B35, false, Blocks.DIRT.getDefaultState(), Blocks.CLAY.getDefaultState());
    public static final DarkBiome ASHEN_WASTES = DarkBiome.create("ashen_wastes", 1.8F, 0.0F, 0.08F, 0.12F, 0x665B50, true, Blocks.HARDENED_CLAY.getDefaultState(), Blocks.STONE.getDefaultState());
    public static final DarkBiome FORGOTTEN_PLAINS = DarkBiome.create("forgotten_plains", 0.7F, 0.4F, 0.1F, 0.08F, 0x52634B, false, Blocks.GRASS.getDefaultState(), Blocks.DIRT.getDefaultState());
    public static final DarkBiome CURSED_MOUNTAINS = DarkBiome.create("cursed_mountains", 0.2F, 0.3F, 1.25F, 0.85F, 0x59636B, false, Blocks.STONE.getDefaultState(), Blocks.STONE.getDefaultState());
    public static final DarkBiome FROSTLANDS = DarkBiome.create("frostlands", 0.0F, 0.5F, 0.18F, 0.22F, 0xA6C4C9, false, Blocks.SNOW.getDefaultState(), Blocks.PACKED_ICE.getDefaultState());
    public static final DarkBiome ANCIENT_THICKET = DarkBiome.create("ancient_thicket", 0.8F, 0.8F, 0.2F, 0.3F, 0x344D3A, false, Blocks.GRASS.getDefaultState(), Blocks.DIRT.getDefaultState());

    private static boolean poolsRegistered;
    private DarkBiomes() { }

    @SubscribeEvent
    public static void registerBiomes(RegistryEvent.Register<Biome> event) {
        event.getRegistry().registerAll(DEAD_FOREST, BLACK_MARSH, ASHEN_WASTES,
            FORGOTTEN_PLAINS, CURSED_MOUNTAINS, FROSTLANDS, ANCIENT_THICKET);
    }

    public static void registerBiomePools() {
        if (poolsRegistered) return;
        BiomeManager.addBiome(BiomeManager.BiomeType.COOL, new BiomeManager.BiomeEntry(DEAD_FOREST, 7));
        BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(BLACK_MARSH, 5));
        BiomeManager.addBiome(BiomeManager.BiomeType.DESERT, new BiomeManager.BiomeEntry(ASHEN_WASTES, 5));
        BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(FORGOTTEN_PLAINS, 8));
        BiomeManager.addBiome(BiomeManager.BiomeType.COOL, new BiomeManager.BiomeEntry(CURSED_MOUNTAINS, 4));
        BiomeManager.addBiome(BiomeManager.BiomeType.ICY, new BiomeManager.BiomeEntry(FROSTLANDS, 6));
        BiomeManager.addBiome(BiomeManager.BiomeType.COOL, new BiomeManager.BiomeEntry(ANCIENT_THICKET, 4));
        poolsRegistered = true;
    }
}
