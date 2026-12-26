package com.darkworld.block;

import com.darkworld.DarkBlades;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Central registry for DarkBlades' terrain and architectural palette.
 * Keep registry names stable: worlds store these identifiers in chunk data.
 */
@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkBlocks {
    // Biome terrain.
    public static final Block DEAD_SOIL = make("dead_soil", Material.GROUND, 0.6F, 2F);
    public static final Block MARSH_MUD = make("marsh_mud", Material.GROUND, 0.5F, 1.5F);
    public static final Block ROOTBOUND_SOIL = make("rootbound_soil", Material.GROUND, 0.7F, 2.5F);
    public static final Block PEAT_BRICKS = make("peat_bricks", Material.GROUND, 1.1F, 4F);
    public static final Block MARSHSTONE = make("marshstone", Material.ROCK, 1.6F, 7F);
    public static final Block ASHSTONE = make("ashstone", Material.ROCK, 1.8F, 8F);
    public static final Block FROSTSTONE = make("froststone", Material.ROCK, 2F, 9F);
    public static final Block DARKSTONE = make("darkstone", Material.ROCK, 3F, 18F);
    public static final Block CORRUPTED_STONE = make("corrupted_stone", Material.ROCK, 3.2F, 20F);

    // Processed biome stone: intact, cracked and tiled variants.
    public static final Block ASHSTONE_BRICKS = make("ashstone_bricks", Material.ROCK, 2F, 10F);
    public static final Block CRACKED_ASHSTONE_BRICKS = make("cracked_ashstone_bricks", Material.ROCK, 1.8F, 8F);
    public static final Block DARKSTONE_BRICKS = make("darkstone_bricks", Material.ROCK, 3.2F, 18F);
    public static final Block CRACKED_DARKSTONE_BRICKS = make("cracked_darkstone_bricks", Material.ROCK, 2.8F, 15F);
    public static final Block FROSTSTONE_BRICKS = make("froststone_bricks", Material.ROCK, 2.2F, 10F);
    public static final Block FROSTSTONE_TILES = make("froststone_tiles", Material.ROCK, 2F, 9F);

    // Ruins and pre-human architecture.
    public static final Block RUIN_BRICK = make("ruin_brick", Material.ROCK, 2.2F, 10F);
    public static final Block RUIN_BRICK_CRACKED = make("ruin_brick_cracked", Material.ROCK, 1.7F, 8F);
    public static final Block RUIN_BRICK_MOSSY = make("ruin_brick_mossy", Material.ROCK, 2F, 10F);
    public static final Block ANCIENT_STONE = make("ancient_stone", Material.ROCK, 2.5F, 12F);
    public static final Block ANCIENT_STONE_BRICKS = make("ancient_stone_bricks", Material.ROCK, 2.8F, 14F);
    public static final Block CRACKED_ANCIENT_STONE = make("cracked_ancient_stone", Material.ROCK, 2.2F, 10F);

    private DarkBlocks() { }

    private static Block make(String name, Material material, float hardness, float resistance) {
        return new Block(material)
                .setRegistryName(DarkBlades.MODID, name)
                .setUnlocalizedName(DarkBlades.MODID + "." + name)
                .setHardness(hardness)
                .setResistance(resistance)
                .setCreativeTab(CreativeTabs.BUILDING_BLOCKS);
    }

    private static ItemBlock itemBlock(Block block) {
        return new ItemBlock(block).setRegistryName(block.getRegistryName());
    }

    @SubscribeEvent
    public static void blocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(
                DEAD_SOIL, MARSH_MUD, ROOTBOUND_SOIL, PEAT_BRICKS, MARSHSTONE,
                ASHSTONE, FROSTSTONE, DARKSTONE, CORRUPTED_STONE,
                ASHSTONE_BRICKS, CRACKED_ASHSTONE_BRICKS,
                DARKSTONE_BRICKS, CRACKED_DARKSTONE_BRICKS,
                FROSTSTONE_BRICKS, FROSTSTONE_TILES,
                RUIN_BRICK, RUIN_BRICK_CRACKED, RUIN_BRICK_MOSSY,
                ANCIENT_STONE, ANCIENT_STONE_BRICKS, CRACKED_ANCIENT_STONE
        );
    }

    @SubscribeEvent
    public static void items(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
                itemBlock(DEAD_SOIL), itemBlock(MARSH_MUD), itemBlock(ROOTBOUND_SOIL),
                itemBlock(PEAT_BRICKS), itemBlock(MARSHSTONE), itemBlock(ASHSTONE),
                itemBlock(FROSTSTONE), itemBlock(DARKSTONE), itemBlock(CORRUPTED_STONE),
                itemBlock(ASHSTONE_BRICKS), itemBlock(CRACKED_ASHSTONE_BRICKS),
                itemBlock(DARKSTONE_BRICKS), itemBlock(CRACKED_DARKSTONE_BRICKS),
                itemBlock(FROSTSTONE_BRICKS), itemBlock(FROSTSTONE_TILES),
                itemBlock(RUIN_BRICK), itemBlock(RUIN_BRICK_CRACKED),
                itemBlock(RUIN_BRICK_MOSSY), itemBlock(ANCIENT_STONE),
                itemBlock(ANCIENT_STONE_BRICKS), itemBlock(CRACKED_ANCIENT_STONE)
        );
    }
}
