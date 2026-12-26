package com.darkworld.item;

import com.darkworld.DarkBlades;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkWeaponItems {
    public static final ItemDarkWeapon SCAVENGER_KNIFE =
            weapon("scavenger_knife", Item.ToolMaterial.WOOD, 7.0F, 8, 0.30F);
    public static final ItemDarkWeapon RUSTED_SWORD =
            weapon("rusted_sword", Item.ToolMaterial.STONE, 11.0F, 12, 0.55F);
    public static final ItemDarkWeapon HEAVY_CLEAVER =
            weapon("heavy_cleaver", Item.ToolMaterial.IRON, 17.0F, 18, 0.42F);
    public static final ItemDarkWeapon OATHBREAKER =
            weapon("oathbreaker", Item.ToolMaterial.DIAMOND, 22.0F, 24, 0.38F);
    public static final ItemDarkWeapon DARKFORGE_BLADE =
            weapon("darkforge_blade", Item.ToolMaterial.IRON, 18.0F, 20, 0.50F);

    private DarkWeaponItems() { }

    private static ItemDarkWeapon weapon(String name, Item.ToolMaterial material,
                                         float cost, int recovery, float guard) {
        return (ItemDarkWeapon) new ItemDarkWeapon(material, cost, recovery, guard)
                .setRegistryName(DarkBlades.MODID, name)
                .setUnlocalizedName(DarkBlades.MODID + "." + name);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(SCAVENGER_KNIFE, RUSTED_SWORD, HEAVY_CLEAVER, OATHBREAKER, DARKFORGE_BLADE);
    }
}