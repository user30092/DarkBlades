package com.darkworld.world.biome;
import com.darkworld.DarkBlades;
import com.darkworld.block.DarkBlocks;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
@Mod.EventBusSubscriber(modid=DarkBlades.MODID)
public final class DarkBiomes {
 public static final DarkBiome DEAD_FOREST=DarkBiome.create("dead_forest",.65F,.35F,.12F,.18F,0x555B48,false,DarkBlocks.DEAD_SOIL.getDefaultState(),Blocks.STONE.getDefaultState());
 public static final DarkBiome BLACK_MARSH=DarkBiome.create("black_marsh",.85F,.95F,-.08F,.06F,0x263B35,false,DarkBlocks.MARSH_MUD.getDefaultState(),Blocks.CLAY.getDefaultState());
 public static final DarkBiome ASHEN_WASTES=DarkBiome.create("ashen_wastes",1.8F,0F,.08F,.12F,0x665B50,true,DarkBlocks.ASHSTONE.getDefaultState(),Blocks.STONE.getDefaultState());
 public static final DarkBiome FORGOTTEN_PLAINS=DarkBiome.create("forgotten_plains",.7F,.4F,.1F,.08F,0x52634B,false,Blocks.GRASS.getDefaultState(),Blocks.DIRT.getDefaultState());
 public static final DarkBiome CURSED_MOUNTAINS=DarkBiome.create("cursed_mountains",.2F,.3F,1.25F,.85F,0x59636B,false,DarkBlocks.DARKSTONE.getDefaultState(),Blocks.STONE.getDefaultState());
 public static final DarkBiome FROSTLANDS=DarkBiome.create("frostlands",0F,.5F,.18F,.22F,0xA6C4C9,false,DarkBlocks.FROSTSTONE.getDefaultState(),Blocks.PACKED_ICE.getDefaultState());
 public static final DarkBiome ANCIENT_THICKET=DarkBiome.create("ancient_thicket",.8F,.8F,.2F,.3F,0x344D3A,false,DarkBlocks.DEAD_SOIL.getDefaultState(),Blocks.DIRT.getDefaultState());
 private static boolean poolsRegistered; private DarkBiomes(){}
 @SubscribeEvent public static void registerBiomes(RegistryEvent.Register<Biome> e){e.getRegistry().registerAll(DEAD_FOREST,BLACK_MARSH,ASHEN_WASTES,FORGOTTEN_PLAINS,CURSED_MOUNTAINS,FROSTLANDS,ANCIENT_THICKET);}
 public static void registerBiomePools(){if(poolsRegistered)return;BiomeManager.addBiome(BiomeManager.BiomeType.COOL,new BiomeManager.BiomeEntry(DEAD_FOREST,7));BiomeManager.addBiome(BiomeManager.BiomeType.WARM,new BiomeManager.BiomeEntry(BLACK_MARSH,5));BiomeManager.addBiome(BiomeManager.BiomeType.DESERT,new BiomeManager.BiomeEntry(ASHEN_WASTES,5));BiomeManager.addBiome(BiomeManager.BiomeType.WARM,new BiomeManager.BiomeEntry(FORGOTTEN_PLAINS,8));BiomeManager.addBiome(BiomeManager.BiomeType.COOL,new BiomeManager.BiomeEntry(CURSED_MOUNTAINS,4));BiomeManager.addBiome(BiomeManager.BiomeType.ICY,new BiomeManager.BiomeEntry(FROSTLANDS,6));BiomeManager.addBiome(BiomeManager.BiomeType.COOL,new BiomeManager.BiomeEntry(ANCIENT_THICKET,4));poolsRegistered=true;}
}