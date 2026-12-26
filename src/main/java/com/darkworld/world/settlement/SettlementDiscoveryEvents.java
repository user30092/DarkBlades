package com.darkworld.world.settlement;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.village.Village;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Server-authoritative discovery and bounded indexing of both native and vanilla settlements. */
public final class SettlementDiscoveryEvents {
    private static final long VILLAGE_SCAN_INTERVAL = 100L;
    private static final Map<World, Long> LAST_VILLAGE_SCAN = new WeakHashMap<World, Long>();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side != Side.SERVER || event.phase != TickEvent.Phase.END
            || event.player == null || event.player.world == null
            || event.player.world.isRemote || event.player.ticksExisted % 20 != 0) return;

        EntityPlayer player = event.player;
        SettlementMapData data = SettlementMapData.get(player.world);
        if (data == null) return;

        String discoveredName = data.discoverAtWithName(player.world, player.getPosition());
        if (discoveredName != null) {
            TextComponentTranslation message = new TextComponentTranslation(
                    "message.dark.atlas.discovered", discoveredName);
            message.getStyle().setColor(TextFormatting.GOLD);
            player.sendMessage(message);
            player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.65F, 1.0F);
        }
        if (shouldIndexVanillaVillages(player.world)) {
            indexVanillaVillages(player.world, data);
        }
    }

    /** Scan each world's already-known VillageCollection at most once every five seconds. */
    private static boolean shouldIndexVanillaVillages(World world) {
        synchronized (LAST_VILLAGE_SCAN) {
            long now = world.getTotalWorldTime();
            Long previous = LAST_VILLAGE_SCAN.get(world);
            if (previous != null && now >= previous.longValue()
                    && now - previous.longValue() < VILLAGE_SCAN_INTERVAL) return false;
            LAST_VILLAGE_SCAN.put(world, now);
            return true;
        }
    }

    private static void indexVanillaVillages(World world, SettlementMapData data) {
        List<Village> villages = world.getVillageCollection().getVillageList();
        for (Village village : villages) {
            if (village == null || village.isAnnihilated()) continue;
            BlockPos center = village.getCenter();
            if (center == null) continue;
            data.register(world, center.getX(), center.getZ(), "vanilla_village");
        }
    }
}
