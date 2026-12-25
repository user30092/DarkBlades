package com.darkworld.world;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeProvider;
/** Selectable DarkBlades world preset with its own contiguous regional biome provider. */
public final class DarkWorldType extends WorldType {
 public DarkWorldType(){super("darkblades");}
 @Override public BiomeProvider getBiomeProvider(World world){return new DarkBiomeProvider(world);}
}