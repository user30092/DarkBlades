package com.darkworld.coremod;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.Mixins;

import java.util.Map;

/**
 * Early Forge 1.12.2 bootstrap for the Mixin runtime bundled in DarkBlades.
 *
 * Keep this class deliberately small: Forge loads it before ordinary mod
 * construction, and Mixin must be initialized before any target classes load.
 */
@IFMLLoadingPlugin.Name("DarkBladesCore")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.TransformerExclusions({
        "com.darkworld.coremod.",
        "org.spongepowered.asm."
})
public final class DarkBladesLoadingPlugin implements IFMLLoadingPlugin {

    public DarkBladesLoadingPlugin() {
        com.darkworld.coremod.darkmixin.DarkMixinRegistry.register(
            new com.darkworld.coremod.darkmixin.DarkWorldHeightTransformer());
        MixinBootstrap.init();
        Mixins.addConfiguration("darkblades.mixins.json");
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[] {
            "com.darkworld.coremod.darkmixin.DarkMixinTransformer"
        };
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
        // No launch data is required by this bootstrap.
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
