package com.darkworld.item;

import com.darkworld.DarkBlades;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkItems {
    public static final Item CLEANSING_TONIC = new ItemCleansingTonic()
            .setRegistryName(DarkBlades.MODID, "cleansing_tonic")
            .setUnlocalizedName(DarkBlades.MODID + ".cleansing_tonic");

    private DarkItems() { }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(CLEANSING_TONIC);
    }
}
