package com.darkworld.client;
import com.darkworld.DarkBlades;import com.darkworld.block.DarkBlocks;import com.darkworld.item.DarkItems;import com.darkworld.item.DarkWeaponItems;import com.darkworld.item.DarkArmorItems;import com.darkworld.item.DarkToolItems;
import net.minecraft.block.Block;import net.minecraft.client.renderer.block.model.ModelResourceLocation;import net.minecraft.item.Item;import net.minecraftforge.client.event.ModelRegistryEvent;import net.minecraftforge.client.model.ModelLoader;import net.minecraftforge.fml.common.Mod;import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;import net.minecraftforge.fml.relauncher.Side;
@Mod.EventBusSubscriber(modid=DarkBlades.MODID,value=Side.CLIENT)
public final class DarkBlockModels{
 private DarkBlockModels(){}
 @SubscribeEvent public static void registerModels(ModelRegistryEvent e){
  register(DarkBlocks.ABYSS_GATE);register(DarkBlocks.ROOTBOUND_PLANKS);register(DarkBlocks.ROOTBOUND_LOG);register(DarkBlocks.ROOTBOUND_LEAVES);register(DarkBlocks.ROOTBOUND_SPROUT);register(DarkBlocks.ASHEN_GATE);register(DarkBlocks.FORGOTTEN_GATE);register(DarkBlocks.DARK_FORGE);register(DarkBlocks.DEAD_SOIL);register(DarkBlocks.MARSH_MUD);register(DarkBlocks.ROOTBOUND_SOIL);register(DarkBlocks.PEAT_BRICKS);register(DarkBlocks.MARSHSTONE);register(DarkBlocks.ASHSTONE);register(DarkBlocks.FROSTSTONE);register(DarkBlocks.DARKSTONE);register(DarkBlocks.CORRUPTED_STONE);
  register(DarkBlocks.ASHEN_ORE);register(DarkBlocks.FROST_CRYSTAL_ORE);register(DarkBlocks.GLOOM_ORE);
  register(DarkBlocks.ASHSTONE_BRICKS);register(DarkBlocks.CRACKED_ASHSTONE_BRICKS);register(DarkBlocks.DARKSTONE_BRICKS);register(DarkBlocks.CRACKED_DARKSTONE_BRICKS);register(DarkBlocks.FROSTSTONE_BRICKS);register(DarkBlocks.FROSTSTONE_TILES);register(DarkBlocks.RUIN_BRICK);register(DarkBlocks.RUIN_BRICK_CRACKED);register(DarkBlocks.RUIN_BRICK_MOSSY);register(DarkBlocks.ANCIENT_STONE);register(DarkBlocks.ANCIENT_STONE_BRICKS);register(DarkBlocks.CRACKED_ANCIENT_STONE);
  registerItem(DarkItems.CLEANSING_TONIC);registerItem(DarkItems.ASHEN_CORE);registerItem(DarkItems.ANCIENT_SEAL);registerItem(DarkItems.WARD_CHARM);registerItem(DarkItems.ASHEN_ORE_CHUNK);registerItem(DarkItems.FROST_CRYSTAL);registerItem(DarkItems.GLOOM_SHARD);registerItem(DarkItems.DARK_ALLOY);registerItem(DarkItems.SCAVENGER_MEAT);registerItem(DarkItems.FIELD_RATION);registerItem(DarkItems.ROOTBOUND_FIBER);registerItem(DarkItems.ROOTBOUND_SHAFT);
  registerItem(DarkArmorItems.DARK_ALLOY_HELMET);registerItem(DarkArmorItems.DARK_ALLOY_CHESTPLATE);registerItem(DarkArmorItems.DARK_ALLOY_LEGGINGS);registerItem(DarkArmorItems.DARK_ALLOY_BOOTS);
  registerItem(DarkToolItems.ROOTBOUND_PICKAXE);registerItem(DarkToolItems.ROOTBOUND_AXE);registerItem(DarkToolItems.ROOTBOUND_SHOVEL);
  registerItem(DarkWeaponItems.SCAVENGER_KNIFE);registerItem(DarkWeaponItems.RUSTED_SWORD);registerItem(DarkWeaponItems.HEAVY_CLEAVER);registerItem(DarkWeaponItems.OATHBREAKER);registerItem(DarkWeaponItems.DARKFORGE_BLADE);
 }
 private static void register(Block b){Item i=Item.getItemFromBlock(b);if(i!=null)registerItem(i);}
 private static void registerItem(Item i){if(i.getRegistryName()!=null)ModelLoader.setCustomModelResourceLocation(i,0,new ModelResourceLocation(i.getRegistryName(),"inventory"));}
}