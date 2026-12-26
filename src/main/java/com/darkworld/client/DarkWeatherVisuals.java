package com.darkworld.client;

import com.darkworld.DarkBlades;
import com.darkworld.environment.DarkWeatherType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumParticleTypes;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = DarkBlades.MODID, value = Side.CLIENT)
public final class DarkWeatherVisuals {
    private DarkWeatherVisuals() { }

    @SubscribeEvent
    public static void fog(EntityViewRenderEvent.FogDensity event) {
        DarkWeatherType weather = DarkClientWeather.get();
        if (weather == DarkWeatherType.FOG) {
            event.setDensity(0.035F);
            event.setCanceled(true);
        } else if (weather == DarkWeatherType.ASHFALL) {
            event.setDensity(0.012F);
            event.setCanceled(true);
        } else if (weather == DarkWeatherType.SNOWSTORM) {
            event.setDensity(0.006F);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void particles(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null || mc.isGamePaused()
                || mc.player.ticksExisted % 5 != 0) return;
        DarkWeatherType weather = DarkClientWeather.get();
        if (weather != DarkWeatherType.ASHFALL && weather != DarkWeatherType.SNOWSTORM) return;
        int count = weather == DarkWeatherType.ASHFALL ? 5 : 8;
        for (int i = 0; i < count; i++) {
            double x = mc.player.posX + (mc.world.rand.nextDouble() - 0.5D) * 24.0D;
            double y = mc.player.posY + 5.0D + mc.world.rand.nextDouble() * 8.0D;
            double z = mc.player.posZ + (mc.world.rand.nextDouble() - 0.5D) * 24.0D;
            EnumParticleTypes particle = weather == DarkWeatherType.ASHFALL
                    ? EnumParticleTypes.SMOKE_NORMAL : EnumParticleTypes.SNOW_SHOVEL;
            mc.world.spawnParticle(particle, x, y, z, 0.0D, -0.035D, 0.0D);
        }
    }
}
