package com.darkworld.item;

import com.darkworld.DarkBlades;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkWeaponItems {
    public static final ItemDarkWeapon SCAVENGER_KNIFE = weapon("scavenger_knife", Item.ToolMaterial.WOOD, 7.0F, 8);
    public static final ItemDarkWeapon RUSTED_SWORD = weapon("rusted_sword", Item.ToolMaterial.STONE, 11.0F, 12);
    public static final ItemDarkWeapon HEAVY_CLEAVER = weapon("heavy_cleaver", Item.ToolMaterial.IRON, 17.0F, 18);

    private DarkWeaponItems() { }
    private static ItemDarkWeapon weapon(String name, Item.ToolMaterial material, float cost, int recovery) {
        return (ItemDarkWeapon) new ItemDarkWeapon(material, cost, recovery)
                .setRegistryName(DarkBlades.MODID, name)
                .setUnlocalizedName(DarkBlades.MODID + "." + name);
    }
    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(SCAVENGER_KNIFE, RUSTED_SWORD, HEAVY_CLEAVER);
    }
}
