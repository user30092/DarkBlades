package com.darkworld.coremod.darkmixin;

import net.minecraft.launchwrapper.IClassTransformer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * LaunchWrapper entry point for DarkMixin.
 *
 * The transformer is intentionally independent of ModLauncher and supports
 * the LaunchWrapper contract used by Forge 1.12.2 across the 14.23.5 line.
 */
public final class DarkMixinTransformer implements IClassTransformer {
    private static final Logger LOGGER = LogManager.getLogger("DarkBladesCore");

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null) return null;
        byte[] transformed = DarkMixinRegistry.transform(name, transformedName, basicClass);
        if (transformed != basicClass) {
            LOGGER.info("[DarkMixin] transformed {} (name={})", transformedName, name);
        }
        return transformed;
    }
}
