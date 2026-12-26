package com.darkworld.coremod.darkmixin;

import net.minecraft.launchwrapper.IClassTransformer;

/**
 * LaunchWrapper entry point for DarkMixin.
 *
 * The transformer is intentionally independent of ModLauncher and supports
 * the LaunchWrapper contract used by Forge 1.12.2 across the 14.23.5 line.
 */
public final class DarkMixinTransformer implements IClassTransformer {
    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null) return null;
        return DarkMixinRegistry.transform(name, transformedName, basicClass);
    }
}
