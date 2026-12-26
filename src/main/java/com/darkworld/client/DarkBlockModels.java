package com.darkworld.client;

import com.darkworld.DarkBlades;
import com.darkworld.block.DarkBlocks;
import com.darkworld.item.DarkItems;
import com.darkworld.item.DarkWeaponItems;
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
        register(DarkBlocks.ROOTBOUND_SOIL);
        register(DarkBlocks.PEAT_BRICKS);
        register(DarkBlocks.MARSHSTONE);
        register(DarkBlocks.ASHSTONE);
        register(DarkBlocks.FROSTSTONE);
        register(DarkBlocks.DARKSTONE);
        register(DarkBlocks.CORRUPTED_STONE);
        register(DarkBlocks.ASHSTONE_BRICKS);
        register(DarkBlocks.CRACKED_ASHSTONE_BRICKS);
        register(DarkBlocks.DARKSTONE_BRICKS);
        register(DarkBlocks.CRACKED_DARKSTONE_BRICKS);
        register(DarkBlocks.FROSTSTONE_BRICKS);
        register(DarkBlocks.FROSTSTONE_TILES);
        register(DarkBlocks.RUIN_BRICK);
        register(DarkBlocks.RUIN_BRICK_CRACKED);
        register(DarkBlocks.RUIN_BRICK_MOSSY);
        register(DarkBlocks.ANCIENT_STONE);
        register(DarkBlocks.ANCIENT_STONE_BRICKS);
        register(DarkBlocks.CRACKED_ANCIENT_STONE);

        registerItem(DarkItems.CLEANSING_TONIC);
        registerItem(DarkItems.ASHEN_CORE);
        registerItem(DarkItems.ANCIENT_SEAL);
        registerItem(DarkItems.WARD_CHARM);
        registerItem(DarkWeaponItems.SCAVENGER_KNIFE);
        registerItem(DarkWeaponItems.RUSTED_SWORD);
        registerItem(DarkWeaponItems.HEAVY_CLEAVER);
        registerItem(DarkWeaponItems.OATHBREAKER);
    }

    private static void register(Block block) {
        Item item = Item.getItemFromBlock(block);
        if (item != null) registerItem(item);
    }

    private static void registerItem(Item item) {
        if (item.getRegistryName() != null) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                    new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }
}
