package com.darkworld.client;

import com.darkworld.DarkBlades;
import com.darkworld.block.DarkBlocks;
import com.darkworld.item.DarkItems;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = DarkBlades.MODID, value = Side.CLIENT)
public final class DarkBlockModels {
    private DarkBlockModels() { }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        register(DarkBlocks.DEAD_SOIL);
        register(DarkBlocks.MARSH_MUD);
        register(DarkBlocks.ASHSTONE);
        register(DarkBlocks.FROSTSTONE);
        register(DarkBlocks.DARKSTONE);
        register(DarkBlocks.RUIN_BRICK);
        ModelLoader.setCustomModelResourceLocation(DarkItems.CLEANSING_TONIC, 0,
                new ModelResourceLocation(DarkItems.CLEANSING_TONIC.getRegistryName(), "inventory"));
    }

    private static void register(Block block) {
        Item item = Item.getItemFromBlock(block);
        if (item != null) ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(block.getRegistryName(), "inventory"));
    }
}
