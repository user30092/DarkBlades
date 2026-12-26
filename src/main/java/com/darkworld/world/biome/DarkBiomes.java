package com.darkworld.world.biome;

import com.darkworld.DarkBlades;
import com.darkworld.block.DarkBlocks;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Authored regional biomes; no vanilla biome surface blocks are used as their top/filler palette. */
@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkBiomes {
    public static final DarkBiome DEAD_FOREST = DarkBiome.create(
            "dead_forest", .65F, .35F, .12F, .18F, 0x555B48, false,
            DarkBlocks.DEAD_SOIL.getDefaultState(), DarkBlocks.DARKSTONE.getDefaultState());
    public static final DarkBiome BLACK_MARSH = DarkBiome.create(
            "black_marsh", .85F, .95F, -.08F, .06F, 0x263B35, false,
            DarkBlocks.MARSH_MUD.getDefaultState(), DarkBlocks.MARSHSTONE.getDefaultState());
    public static final DarkBiome ASHEN_WASTES = DarkBiome.create(
            "ashen_wastes", 1.8F, 0F, .08F, .12F, 0x665B50, true,
            DarkBlocks.ASHSTONE.getDefaultState(), DarkBlocks.DARKSTONE.getDefaultState());
    public static final DarkBiome FORGOTTEN_PLAINS = DarkBiome.create(
            "forgotten_plains", .7F, .4F, .1F, .08F, 0x52634B, false,
            DarkBlocks.ROOTBOUND_SOIL.getDefaultState(), DarkBlocks.DEAD_SOIL.getDefaultState());
    public static final DarkBiome CURSED_MOUNTAINS = DarkBiome.create(
            "cursed_mountains", .2F, .3F, 1.25F, .85F, 0x59636B, false,
            DarkBlocks.DARKSTONE.getDefaultState(), DarkBlocks.CORRUPTED_STONE.getDefaultState());
    public static final DarkBiome FROSTLANDS = DarkBiome.create(
            "frostlands", 0F, .5F, .18F, .22F, 0xA6C4C9, false,
            DarkBlocks.FROSTSTONE.getDefaultState(), DarkBlocks.FROSTSTONE.getDefaultState());
    public static final DarkBiome ANCIENT_THICKET = DarkBiome.create(
            "ancient_thicket", .8F, .8F, .2F, .3F, 0x344D3A, false,
            DarkBlocks.ROOTBOUND_SOIL.getDefaultState(), DarkBlocks.DEAD_SOIL.getDefaultState());
    public static final DarkBiome ABYSSAL_REACH = DarkBiome.create(
            "abyssal_reach", .35F, .15F, .25F, .55F, 0x38264D, true,
            DarkBlocks.CORRUPTED_STONE.getDefaultState(), DarkBlocks.DARKSTONE.getDefaultState());
    public static final DarkBiome ASHEN_LIMIT = DarkBiome.create(
            "ashen_limit", 1.65F, 0F, .12F, .28F, 0x8B5941, true,
            DarkBlocks.ASHSTONE.getDefaultState(), DarkBlocks.ASHSTONE.getDefaultState());
    public static final DarkBiome FORGOTTEN_KINGDOM = DarkBiome.create(
            "forgotten_kingdom", .45F, .25F, .45F, .62F, 0x69717A, true,
            DarkBlocks.ANCIENT_STONE.getDefaultState(), DarkBlocks.ANCIENT_STONE_BRICKS.getDefaultState());

    private static boolean poolsRegistered;
    private DarkBiomes() { }

    @SubscribeEvent
    public static void registerBiomes(RegistryEvent.Register<Biome> event) {
        event.getRegistry().registerAll(DEAD_FOREST, BLACK_MARSH, ASHEN_WASTES,
                FORGOTTEN_PLAINS, CURSED_MOUNTAINS, FROSTLANDS, ANCIENT_THICKET,
                ABYSSAL_REACH, ASHEN_LIMIT, FORGOTTEN_KINGDOM);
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
