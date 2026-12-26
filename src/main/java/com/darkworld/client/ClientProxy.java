package com.darkworld.client;

import com.darkworld.core.CommonProxy;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import com.darkworld.core.PlayerData;
import com.darkworld.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import com.darkworld.world.tall.TallChunkCapability;
import com.darkworld.world.tall.TallChunkData;
import com.darkworld.world.tall.TallWorldConstants;
import com.darkworld.world.tall.TallWorldRegistry;
import com.darkworld.world.tall.TallLightingEvents;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class ClientProxy extends CommonProxy {
    private static final String[] QUEST_IDS = { "last_rations", "tempered_edge", "ashen_remnants", "void_pilgrimage", "oath_of_stone" };

    @Override public void init() {
        DarkEntityRenderers.register();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new DarkHudOverlay());
        DarkClientInput.register();
    }


    @Override public void handleSettlementMapSync(final NBTTagCompound payload) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() {
                if (Minecraft.getMinecraft().currentScreen instanceof DarkSettlementMapScreen)
                    ((DarkSettlementMapScreen) Minecraft.getMinecraft().currentScreen).setMapData(payload);
            }
        });
    }

    @Override public void handleTallChunkSync(final int dimension, final int chunkX,
                                               final int chunkZ, final NBTTagCompound payload) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() {
                World world = Minecraft.getMinecraft().world;
                if (world == null || world.provider.getDimension() != dimension
                    || !TallWorldRegistry.isTallDimension(dimension)
                    || chunkX < -1875000 || chunkX > 1875000
                    || chunkZ < -1875000 || chunkZ > 1875000) return;
                // A delayed snapshot must never force-load a chunk after the
                // client has stopped tracking it or changed its view distance.
                BlockPos chunkAnchor = new BlockPos(chunkX << 4, TallWorldConstants.MIN_Y,
                    chunkZ << 4);
                if (!world.isBlockLoaded(chunkAnchor)) return;
                Chunk chunk = world.getChunkProvider().getLoadedChunk(chunkX, chunkZ);
                if (chunk == null) return;
                TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
                if (data != null && payload != null
                    && payload.hasKey(TallChunkData.ROOT_KEY, 10)
                    && payload.hasKey("TallTileEntities", 9)) {
                    NBTTagList tileEntityTags = payload.getTagList("TallTileEntities", 10);
                    // Bound work before replacing the currently loaded TileEntity set.
                    if (tileEntityTags.tagCount() > 65536) return;
                    NBTTagCompound root = payload.getCompoundTag(TallChunkData.ROOT_KEY);
                    long incomingRevision = root.hasKey("Revision", 4) ? root.getLong("Revision") : 0L;
                    if (incomingRevision < data.getRevision()) return;
                    data.readFromNBT(payload);
                    restoreTallTileEntities(world, chunk, tileEntityTags);
                    TallLightingEvents.scheduleWithNeighbors(world, chunkX, chunkZ);
                    BlockPos from = new BlockPos(chunkX << 4, TallWorldConstants.MIN_Y, chunkZ << 4);
                    BlockPos to = new BlockPos((chunkX << 4) + 15,
                        TallWorldConstants.MAX_Y_EXCLUSIVE - 1, (chunkZ << 4) + 15);
                    world.markBlockRangeForRenderUpdate(from, to);
                }
            }
        });
    }


    private static void restoreTallTileEntities(World world, Chunk chunk, NBTTagList tags) {
        List<TileEntity> stale = new ArrayList<TileEntity>();
        for (TileEntity tileEntity : world.loadedTileEntityList) {
            BlockPos pos = tileEntity.getPos();
            if ((pos.getX() >> 4) == chunk.x && (pos.getZ() >> 4) == chunk.z
                && pos.getY() >= TallWorldConstants.MIN_Y
                && pos.getY() < TallWorldConstants.MAX_Y_EXCLUSIVE) {
                stale.add(tileEntity);
            }
        }
        for (TileEntity tileEntity : chunk.getTileEntityMap().values()) {
            BlockPos pos = tileEntity.getPos();
            if (pos.getY() >= TallWorldConstants.MIN_Y
                && pos.getY() < TallWorldConstants.MAX_Y_EXCLUSIVE
                && !stale.contains(tileEntity)) {
                stale.add(tileEntity);
            }
        }
        for (TileEntity tileEntity : stale) {
            tileEntity.onChunkUnload();
            tileEntity.invalidate();
            world.loadedTileEntityList.remove(tileEntity);
            world.tickableTileEntities.remove(tileEntity);
            chunk.getTileEntityMap().remove(tileEntity.getPos());
        }

        Set<BlockPos> restoredPositions = new HashSet<BlockPos>();
        for (int i = 0; i < tags.tagCount(); i++) {
            NBTTagCompound tag = tags.getCompoundTagAt(i);
            if (!tag.hasKey("x", 3) || !tag.hasKey("y", 3) || !tag.hasKey("z", 3)) continue;
            BlockPos pos = new BlockPos(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"));
            if ((pos.getX() >> 4) != chunk.x || (pos.getZ() >> 4) != chunk.z
                || pos.getY() < TallWorldConstants.MIN_Y
                || pos.getY() >= TallWorldConstants.MAX_Y_EXCLUSIVE
                || !restoredPositions.add(pos)) continue;

            net.minecraft.block.state.IBlockState state = world.getBlockState(pos);
            if (!state.getBlock().hasTileEntity(state)) continue;
            TileEntity tileEntity = state.getBlock().createTileEntity(world, state);
            if (tileEntity == null) continue;
            world.setTileEntity(pos, tileEntity);
            tileEntity.readFromNBT(tag);
            tileEntity.markDirty();
        }
    }

    @Override public void handleTallBlockUpdate(final int dimension, final int x, final int y,
                                                 final int z, final long revision,
                                                 final NBTTagCompound stateTag,
                                                 final NBTTagCompound tileEntityData) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() {
                World world = Minecraft.getMinecraft().world;
                if (world == null || world.provider.getDimension() != dimension
                    || !TallWorldRegistry.isTallDimension(dimension)
                    || y < 0 || y >= 384) return;
                net.minecraft.block.state.IBlockState state = NBTUtil.readBlockState(stateTag);
                if (state == null) return;
                BlockPos pos = new BlockPos(x, y, z);
                if (!world.isBlockLoaded(pos)) return;
                Chunk chunk = world.getChunk(x >> 4, z >> 4);
                TallChunkData data = chunk.getCapability(TallChunkCapability.CAPABILITY, null);
                if (data == null) return;
                if (revision <= data.getRevision()) return;
                if (data.getRevision() == Long.MAX_VALUE || revision != data.getRevision() + 1L) {
                    NetworkHandler.requestTallChunkResync(dimension, x >> 4, z >> 4, data.getRevision());
                    return;
                }
                net.minecraft.block.state.IBlockState old = data.getBlockState(x & 15, y, z & 15);
                boolean changed = !old.equals(state);
                boolean oldHasTileEntity = old.getBlock().hasTileEntity(old);
                boolean newHasTileEntity = state.getBlock().hasTileEntity(state);
                boolean replacingTileEntityBlock = old.getBlock() != state.getBlock();
                if (changed && oldHasTileEntity && (!newHasTileEntity || replacingTileEntityBlock)) {
                    world.removeTileEntity(pos);
                }
                // A predicted client placement can already have the authoritative
                // state. Consume the server revision even when no block-state
                // mutation is necessary, otherwise every later delta appears to
                // have a gap and forces an unnecessary full-chunk resync.
                data.applyBlockState(x & 15, y, z & 15, state, revision);

                if (newHasTileEntity) {
                    TileEntity tileEntity = world.getTileEntity(pos);
                    if (tileEntity == null || tileEntity.isInvalid()) {
                        tileEntity = state.getBlock().createTileEntity(world, state);
                        if (tileEntity != null) world.setTileEntity(pos, tileEntity);
                    } else {
                        tileEntity.updateContainingBlockInfo();
                    }
                    if (tileEntity != null && tileEntityData != null
                        && !tileEntityData.getKeySet().isEmpty()) {
                        tileEntity.readFromNBT(tileEntityData);
                        tileEntity.markDirty();
                    }
                }

                if (changed) {
                    TallLightingEvents.scheduleWithNeighbors(world, x >> 4, z >> 4);
                    world.notifyBlockUpdate(pos, old, state, 3);
                    world.markBlockRangeForRenderUpdate(pos, pos);
                }
            }
        });
    }

    @Override public void handleDialogueOpen(final int npcId, final String title, final String body, final List<String> choices) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() {
                Minecraft.getMinecraft().displayGuiScreen(new DarkDialogueScreen(npcId, title, body, choices));
            }
        });
    }

    @Override public void handleWeatherSync(final int weatherOrdinal) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() { DarkClientWeather.set(weatherOrdinal); }
        });
    }

    @Override public void handlePlayerDataSync(final double strength, final double agility, final double vitality,
        final double intellect, final double willpower, final float corruption, final float thermalStress,
        final float stamina, final float mana, final int level, final int experience,
        final int experienceToNextLevel, final int skillPoints, final int[] factionReputation,
        final int[] questStates) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override public void run() {
                EntityPlayer player = Minecraft.getMinecraft().player;
                if (player != null && player.hasCapability(PlayerData.CAPABILITY, null)) {
                    PlayerData data = player.getCapability(PlayerData.CAPABILITY, null);
                    data.setAttributes(strength, agility, vitality, intellect, willpower);
                    data.setCorruption(corruption);
                    data.setThermalStress(thermalStress);
                    data.setResourcesFromSync(stamina, mana);
                    data.setProgressionFromSync(level, experience, skillPoints);
                    for (com.darkworld.core.DarkFaction faction : com.darkworld.core.DarkFaction.values()) {
                        if (faction.ordinal() < factionReputation.length)
                            data.setFactionReputationFromSync(faction, factionReputation[faction.ordinal()]);
                    }
                    for (int i = 0; i < QUEST_IDS.length; i++) {
                        if (i < questStates.length) data.setQuestState(QUEST_IDS[i], questStates[i]);
                    }
                }
            }
        });
    }
}
