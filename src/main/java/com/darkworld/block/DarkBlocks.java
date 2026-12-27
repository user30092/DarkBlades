package com.darkworld.block;
import com.darkworld.DarkBlades;
import com.darkworld.core.DarkCreativeTabs;
import com.darkworld.item.DarkItems;
import com.darkworld.world.dimension.DarkDimensions;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
@Mod.EventBusSubscriber(modid=DarkBlades.MODID)
public final class DarkBlocks {
 public static final Block DARK_FORGE=new BlockDarkForge().setRegistryName(DarkBlades.MODID,"dark_forge").setTranslationKey(DarkBlades.MODID+".dark_forge");
 public static final Block ABYSS_GATE=gate("abyss_gate",DarkDimensions.ABYSS_ID);
 public static final Block ASHEN_GATE=gate("ashen_gate",DarkDimensions.ASHEN_ID);
 public static final Block FORGOTTEN_GATE=gate("forgotten_gate",DarkDimensions.FORGOTTEN_ID);
 public static final Block ROOTBOUND_PLANKS=new BlockRootboundPlanks().setRegistryName(DarkBlades.MODID,"rootbound_planks").setTranslationKey(DarkBlades.MODID+".rootbound_planks");
 public static final Block ROOTBOUND_LOG=new BlockRootboundLog().setRegistryName(DarkBlades.MODID,"rootbound_log").setTranslationKey(DarkBlades.MODID+".rootbound_log");
 public static final Block ROOTBOUND_LEAVES=new BlockRootboundLeaves().setRegistryName(DarkBlades.MODID,"rootbound_leaves").setTranslationKey(DarkBlades.MODID+".rootbound_leaves");
 public static final Block ROOTBOUND_SPROUT=new BlockRootboundSprout().setRegistryName(DarkBlades.MODID,"rootbound_sprout").setTranslationKey(DarkBlades.MODID+".rootbound_sprout");
 public static final Block DEAD_SOIL=make("dead_soil",Material.GROUND,.6F,2F),MARSH_MUD=make("marsh_mud",Material.GROUND,.5F,1.5F),ROOTBOUND_SOIL=make("rootbound_soil",Material.GROUND,.7F,2.5F),PEAT_BRICKS=make("peat_bricks",Material.GROUND,1.1F,4F);
 public static final Block MARSHSTONE=make("marshstone",Material.ROCK,1.6F,7F),ASHSTONE=make("ashstone",Material.ROCK,1.8F,8F),FROSTSTONE=make("froststone",Material.ROCK,2F,9F),DARKSTONE=make("darkstone",Material.ROCK,3F,18F),CORRUPTED_STONE=make("corrupted_stone",Material.ROCK,3.2F,20F);
 public static final Block ASHEN_ORE=ore("ashen_ore",DarkItems.ASHEN_ORE_CHUNK,1,1,3,3F,12F),FROST_CRYSTAL_ORE=ore("frost_crystal_ore",DarkItems.FROST_CRYSTAL,2,2,5,3.5F,14F),GLOOM_ORE=ore("gloom_ore",DarkItems.GLOOM_SHARD,2,3,7,4F,18F);
 public static final Block ASHSTONE_BRICKS=make("ashstone_bricks",Material.ROCK,2F,10F),CRACKED_ASHSTONE_BRICKS=make("cracked_ashstone_bricks",Material.ROCK,1.8F,8F),DARKSTONE_BRICKS=make("darkstone_bricks",Material.ROCK,3.2F,18F),CRACKED_DARKSTONE_BRICKS=make("cracked_darkstone_bricks",Material.ROCK,2.8F,15F),FROSTSTONE_BRICKS=make("froststone_bricks",Material.ROCK,2.2F,10F),FROSTSTONE_TILES=make("froststone_tiles",Material.ROCK,2F,9F);
 public static final Block RUIN_BRICK=make("ruin_brick",Material.ROCK,2.2F,10F),RUIN_BRICK_CRACKED=make("ruin_brick_cracked",Material.ROCK,1.7F,8F),RUIN_BRICK_MOSSY=make("ruin_brick_mossy",Material.ROCK,2F,10F),ANCIENT_STONE=make("ancient_stone",Material.ROCK,2.5F,12F),ANCIENT_STONE_BRICKS=make("ancient_stone_bricks",Material.ROCK,2.8F,14F),CRACKED_ANCIENT_STONE=make("cracked_ancient_stone",Material.ROCK,2.2F,10F);
 static {
  // Regional material tiers: early stone, hardened darkstone, then endgame relic stone.
  DARKSTONE.setHarvestLevel("pickaxe",1);
  DARKSTONE_BRICKS.setHarvestLevel("pickaxe",1);
  CRACKED_DARKSTONE_BRICKS.setHarvestLevel("pickaxe",1);
  CORRUPTED_STONE.setHarvestLevel("pickaxe",3);
  ANCIENT_STONE.setHarvestLevel("pickaxe",3);
  ANCIENT_STONE_BRICKS.setHarvestLevel("pickaxe",3);
  CRACKED_ANCIENT_STONE.setHarvestLevel("pickaxe",3);
 }
 private DarkBlocks(){}
 private static Block make(String n,Material m,float h,float r){Block block=new Block(m).setRegistryName(DarkBlades.MODID,n).setTranslationKey(DarkBlades.MODID+"."+n).setHardness(h).setResistance(r).setCreativeTab(DarkCreativeTabs.CONTENT);if(m==Material.ROCK)block.setHarvestLevel("pickaxe",0);else if(m==Material.GROUND)block.setHarvestLevel("shovel",0);return block;}
 private static Block gate(String n,int dimension){return new BlockDarkGate(dimension).setRegistryName(DarkBlades.MODID,n).setTranslationKey(DarkBlades.MODID+"."+n);}
 private static Block ore(String n,Item drop,int tier,int xp1,int xp2,float h,float r){return new BlockDarkOre(drop,tier,xp1,xp2,h,r).setRegistryName(DarkBlades.MODID,n).setTranslationKey(DarkBlades.MODID+"."+n).setCreativeTab(DarkCreativeTabs.CONTENT);}
 private static ItemBlock ib(Block b){return (ItemBlock) new ItemBlock(b).setRegistryName(b.getRegistryName());}
 @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> e){e.getRegistry().registerAll(DARK_FORGE,ABYSS_GATE,ASHEN_GATE,FORGOTTEN_GATE,ROOTBOUND_PLANKS,ROOTBOUND_LOG,ROOTBOUND_LEAVES,ROOTBOUND_SPROUT,DEAD_SOIL,MARSH_MUD,ROOTBOUND_SOIL,PEAT_BRICKS,MARSHSTONE,ASHSTONE,FROSTSTONE,DARKSTONE,CORRUPTED_STONE,ASHEN_ORE,FROST_CRYSTAL_ORE,GLOOM_ORE,ASHSTONE_BRICKS,CRACKED_ASHSTONE_BRICKS,DARKSTONE_BRICKS,CRACKED_DARKSTONE_BRICKS,FROSTSTONE_BRICKS,FROSTSTONE_TILES,RUIN_BRICK,RUIN_BRICK_CRACKED,RUIN_BRICK_MOSSY,ANCIENT_STONE,ANCIENT_STONE_BRICKS,CRACKED_ANCIENT_STONE);}
 @SubscribeEvent public static void items(RegistryEvent.Register<Item> e){e.getRegistry().registerAll(ib(DARK_FORGE),ib(ABYSS_GATE),ib(ASHEN_GATE),ib(FORGOTTEN_GATE),ib(ROOTBOUND_PLANKS),ib(ROOTBOUND_LOG),ib(ROOTBOUND_LEAVES),ib(ROOTBOUND_SPROUT),ib(DEAD_SOIL),ib(MARSH_MUD),ib(ROOTBOUND_SOIL),ib(PEAT_BRICKS),ib(MARSHSTONE),ib(ASHSTONE),ib(FROSTSTONE),ib(DARKSTONE),ib(CORRUPTED_STONE),ib(ASHEN_ORE),ib(FROST_CRYSTAL_ORE),ib(GLOOM_ORE),ib(ASHSTONE_BRICKS),ib(CRACKED_ASHSTONE_BRICKS),ib(DARKSTONE_BRICKS),ib(CRACKED_DARKSTONE_BRICKS),ib(FROSTSTONE_BRICKS),ib(FROSTSTONE_TILES),ib(RUIN_BRICK),ib(RUIN_BRICK_CRACKED),ib(RUIN_BRICK_MOSSY),ib(ANCIENT_STONE),ib(ANCIENT_STONE_BRICKS),ib(CRACKED_ANCIENT_STONE));}
}
