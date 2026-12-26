package com.darkworld.world.dimension;

import net.minecraft.world.DimensionType;
import net.minecraftforge.common.DimensionManager;

/** Stable dimension IDs are deliberately fixed so save-folder identities never drift between launches. */
public final class DarkDimensions {
    public static final int ABYSS_ID = 71;
    public static final int ASHEN_ID = 72;
    public static final int FORGOTTEN_ID = 73;

    public static DimensionType ABYSS_TYPE;
    public static DimensionType ASHEN_TYPE;
    public static DimensionType FORGOTTEN_TYPE;
    private static boolean registered;

    private DarkDimensions() { }

    public static void register() {
        if (registered) return;
        ensureFree(ABYSS_ID, "Abyss");
        ensureFree(ASHEN_ID, "Ashen Limit");
        ensureFree(FORGOTTEN_ID, "Forgotten Kingdom");

        ABYSS_TYPE = DimensionType.register("DARK_ABYSS", "_dark_abyss", ABYSS_ID, AbyssProvider.class, false);
        ASHEN_TYPE = DimensionType.register("DARK_ASHEN_LIMIT", "_dark_ashen_limit", ASHEN_ID, AshenLimitProvider.class, false);
        FORGOTTEN_TYPE = DimensionType.register("DARK_FORGOTTEN_KINGDOM", "_dark_forgotten_kingdom", FORGOTTEN_ID, ForgottenKingdomProvider.class, false);

        DimensionManager.registerDimension(ABYSS_ID, ABYSS_TYPE);
        DimensionManager.registerDimension(ASHEN_ID, ASHEN_TYPE);
        DimensionManager.registerDimension(FORGOTTEN_ID, FORGOTTEN_TYPE);
        registered = true;
    }

    private static void ensureFree(int id, String name) {
        if (DimensionManager.isDimensionRegistered(id)) {
            throw new IllegalStateException("DarkBlades cannot register " + name
                + ": dimension ID " + id + " is already occupied. Change the stable ID in DarkDimensions.");
        }
    }

    public static boolean isDarkDimension(int id) {
        return id == ABYSS_ID || id == ASHEN_ID || id == FORGOTTEN_ID;
    }
}
