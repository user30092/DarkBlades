package com.darkworld.coremod;

import java.util.Map;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.Mixins;

@IFMLLoadingPlugin.Name("DarkBladesTallWorld")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.TransformerExclusions({
    // Mixin's own classes must be loaded as an untransformed library.
    // Transforming Mixin internals during early coremod bootstrap can break
    // resolution of nested service classes such as MixinService.LogBuffer.
    "org.spongepowered.asm.",
    "com.darkworld.coremod."
})
@IFMLLoadingPlugin.SortingIndex(5000)
public final class DarkBladesLoadingPlugin implements IFMLLoadingPlugin {
    public DarkBladesLoadingPlugin() {
        MixinBootstrap.init();
        Mixins.addConfiguration("darkblades.mixins.json");
    }

    @Override public String[] getASMTransformerClass() {
        return new String[0];
    }
    @Override public String getModContainerClass() { return null; }
    @Override public String getSetupClass() { return null; }
    @Override public void injectData(Map<String, Object> data) { }
    @Override public String getAccessTransformerClass() { return null; }
}
