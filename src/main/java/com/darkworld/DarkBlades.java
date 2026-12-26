package com.darkworld;

import com.darkworld.combat.DarkCombatEvents;
import com.darkworld.combat.DarkCombatTickEvents;
import com.darkworld.combat.DarkAttributeEvents;
import com.darkworld.core.CommonProxy;
import com.darkworld.core.ModConfig;
import com.darkworld.core.PlayerData;
import com.darkworld.core.PlayerDataEvents;
import com.darkworld.entity.DarkCreatureRegistry;
import com.darkworld.environment.DarkEnvironmentEvents;
import com.darkworld.environment.DarkWeatherEvents;
import com.darkworld.network.NetworkHandler;
import com.darkworld.world.DarkWorldType;
import com.darkworld.world.biome.DarkBiomes;
import com.darkworld.world.gen.DarkWorldGeneration;
import com.darkworld.world.dimension.DarkDimensions;
import com.darkworld.world.tall.TallChunkCapability;
import com.darkworld.world.tall.TallChunkCapabilityEvents;
import com.darkworld.world.tall.TallLightingEvents;
import com.darkworld.world.settlement.SettlementDiscoveryEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.Mod.EventHandler;

@Mod(modid=DarkBlades.MODID, name=DarkBlades.NAME, version=DarkBlades.VERSION,
    acceptedMinecraftVersions="[1.12.2]", acceptableRemoteVersions="*")
public final class DarkBlades {
    public static final String MODID="dark", NAME="DarkBlades", VERSION="0.1.0";
    public static final DarkWorldType WORLD_TYPE = new DarkWorldType();
    @SidedProxy(clientSide="com.darkworld.client.ClientProxy", serverSide="com.darkworld.core.CommonProxy")
    public static CommonProxy PROXY;
    @Mod.Instance(MODID) public static DarkBlades INSTANCE;

    @EventHandler public void preInit(FMLPreInitializationEvent event) {
        ModConfig.load(event.getSuggestedConfigurationFile());
        DarkDimensions.register();
        TallChunkCapability.register();
        MinecraftForge.EVENT_BUS.register(new TallChunkCapabilityEvents());
        MinecraftForge.EVENT_BUS.register(new TallLightingEvents());
        MinecraftForge.EVENT_BUS.register(new SettlementDiscoveryEvents());
        CapabilityManager.INSTANCE.register(PlayerData.class, new PlayerData.Storage(), PlayerData::new);
        NetworkHandler.register();
        MinecraftForge.EVENT_BUS.register(new PlayerDataEvents());
        MinecraftForge.EVENT_BUS.register(new DarkEnvironmentEvents());
        MinecraftForge.EVENT_BUS.register(new DarkWeatherEvents());
        MinecraftForge.EVENT_BUS.register(new DarkCombatEvents());
        MinecraftForge.EVENT_BUS.register(new DarkCombatTickEvents());
        MinecraftForge.EVENT_BUS.register(new DarkAttributeEvents());
        PROXY.preInit();
    }
    @EventHandler public void init(FMLInitializationEvent event) {
        DarkBiomes.registerBiomePools();
        DarkCreatureRegistry.registerSpawns();
        DarkWorldGeneration.register();
        PROXY.init();
    }
    @EventHandler public void serverStarting(FMLServerStartingEvent event) { }
}
