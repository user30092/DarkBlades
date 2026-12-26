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

@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkBlocks {
    public static final Block DEAD_SOIL = make("dead_soil", Material.GROUND, 0.6F, 2F);
    public static final Block MARSH_MUD = make("marsh_mud", Material.GROUND, 0.5F, 1.5F);
    public static final Block ASHSTONE = make("ashstone", Material.ROCK, 1.8F, 8F);
    public static final Block FROSTSTONE = make("froststone", Material.ROCK, 2F, 9F);
    public static final Block DARKSTONE = make("darkstone", Material.ROCK, 3F, 18F);
    public static final Block RUIN_BRICK = make("ruin_brick", Material.ROCK, 2.2F, 10F);

    private DarkBlocks() { }

    private static Block make(String name, Material material, float hardness, float resistance) {
        return new Block(material)
                .setRegistryName(DarkBlades.MODID, name)
                .setUnlocalizedName(DarkBlades.MODID + "." + name)
                .setHardness(hardness)
                .setResistance(resistance)
                .setCreativeTab(CreativeTabs.BUILDING_BLOCKS);
    }

    @SubscribeEvent
    public static void blocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(DEAD_SOIL, MARSH_MUD, ASHSTONE, FROSTSTONE, DARKSTONE, RUIN_BRICK);
    }

    @SubscribeEvent
    public static void items(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
                new ItemBlock(DEAD_SOIL).setRegistryName(DEAD_SOIL.getRegistryName()),
                new ItemBlock(MARSH_MUD).setRegistryName(MARSH_MUD.getRegistryName()),
                new ItemBlock(ASHSTONE).setRegistryName(ASHSTONE.getRegistryName()),
                new ItemBlock(FROSTSTONE).setRegistryName(FROSTSTONE.getRegistryName()),
                new ItemBlock(DARKSTONE).setRegistryName(DARKSTONE.getRegistryName()),
                new ItemBlock(RUIN_BRICK).setRegistryName(RUIN_BRICK.getRegistryName())
        );
    }
}
