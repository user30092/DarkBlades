package com.darkworld.item;

import com.darkworld.DarkBlades;
import net.minecraft.item.Item;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = DarkBlades.MODID)
public final class DarkWeaponItems {
    /** Authored durability/damage tiers; do not inherit vanilla wood/stone/iron/diamond balance. */
    public static final Item.ToolMaterial SCAVENGER_MATERIAL =
            EnumHelper.addToolMaterial("DARK_SCAVENGER", 0, 120, 3.0F, 1.0F, 8);
    public static final Item.ToolMaterial RUSTED_MATERIAL =
            EnumHelper.addToolMaterial("DARK_RUSTED", 1, 180, 4.0F, 2.0F, 4);
    public static final Item.ToolMaterial HEAVY_MATERIAL =
            EnumHelper.addToolMaterial("DARK_HEAVY", 2, 350, 5.0F, 4.0F, 6);
    public static final Item.ToolMaterial RELIC_MATERIAL =
            EnumHelper.addToolMaterial("DARK_RELIC", 3, 1500, 8.0F, 6.0F, 12);
    public static final Item.ToolMaterial FORGE_MATERIAL =
            EnumHelper.addToolMaterial("DARK_FORGE", 3, 1100, 7.0F, 5.5F, 10);

    public static final ItemDarkWeapon SCAVENGER_KNIFE = weapon("scavenger_knife", SCAVENGER_MATERIAL, 7.0F, 8, 0.30F);
    public static final ItemDarkWeapon RUSTED_SWORD = weapon("rusted_sword", RUSTED_MATERIAL, 11.0F, 12, 0.55F);
    public static final ItemDarkWeapon HEAVY_CLEAVER = weapon("heavy_cleaver", HEAVY_MATERIAL, 17.0F, 18, 0.42F);
    public static final ItemDarkWeapon OATHBREAKER = weapon("oathbreaker", RELIC_MATERIAL, 22.0F, 24, 0.38F);
    public static final ItemDarkWeapon DARKFORGE_BLADE = weapon("darkforge_blade", FORGE_MATERIAL, 18.0F, 20, 0.50F);

    private DarkWeaponItems() { }

    private static ItemDarkWeapon weapon(String name, Item.ToolMaterial material,
                                         float cost, int recovery, float guard) {
        return (ItemDarkWeapon) new ItemDarkWeapon(material, cost, recovery, guard)
                .setRegistryName(DarkBlades.MODID, name)
                .setTranslationKey(DarkBlades.MODID + "." + name);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
                SCAVENGER_KNIFE, RUSTED_SWORD, HEAVY_CLEAVER, OATHBREAKER, DARKFORGE_BLADE);
    }
}
