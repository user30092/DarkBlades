package com.darkworld.world.tall;

import com.darkworld.world.dimension.DarkDimensions;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

/**
 * Forge capability registration and per-Chunk serializable provider.
 * Forge's Chunk capability hooks persist this payload with the owning Anvil chunk.
 */
public final class TallChunkCapability {
    public static final String KEY = "darkblades_tall_chunk";

    @CapabilityInject(TallChunkData.class)
    public static Capability<TallChunkData> CAPABILITY = null;

    private TallChunkCapability() { }

    public static void register() {
        CapabilityManager.INSTANCE.register(TallChunkData.class,
            new Capability.IStorage<TallChunkData>() {
                @Override
                public NBTBase writeNBT(Capability<TallChunkData> capability,
                                        TallChunkData instance, EnumFacing side) {
                    NBTTagCompound tag = new NBTTagCompound();
                    instance.writeToNBT(tag);
                    return tag;
                }

                @Override
                public void readNBT(Capability<TallChunkData> capability,
                                    TallChunkData instance, EnumFacing side, NBTBase nbt) {
                    if (!(nbt instanceof NBTTagCompound)) {
                        throw new IllegalArgumentException("Tall chunk capability requires compound NBT");
                    }
                    instance.readFromNBT((NBTTagCompound) nbt);
                }
            },
            () -> new TallChunkData(DarkDimensions.ABYSS_ID, true));
    }

    public static final class Provider implements ICapabilitySerializable<NBTTagCompound> {
        private final TallChunkData instance;

        public Provider(int dimensionId, boolean hasSkyLight, final Runnable markChunkDirty) {
            this.instance = new TallChunkData(dimensionId, hasSkyLight);
            this.instance.setDirtyListener(markChunkDirty);
        }

        public TallChunkData getData() {
            return instance;
        }

        @Override
        public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
            return CAPABILITY != null && capability == CAPABILITY;
        }

        @Override
        public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
            if (CAPABILITY == null || capability != CAPABILITY) return null;
            return CAPABILITY.cast(instance);
        }

        @Override
        public NBTTagCompound serializeNBT() {
            NBTTagCompound tag = new NBTTagCompound();
            instance.writeToNBT(tag);
            return tag;
        }

        @Override
        public void deserializeNBT(NBTTagCompound nbt) {
            instance.readFromNBT(nbt);
        }
    }
}
