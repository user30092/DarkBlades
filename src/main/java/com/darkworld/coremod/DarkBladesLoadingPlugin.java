package com.darkworld.coremod;

import java.util.Map;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.Mixins;

@IFMLLoadingPlugin.Name("DarkBladesTallWorld")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.TransformerExclusions({
    "com.darkworld.coremod.DarkBladesLoadingPlugin",
    "com.darkworld.coremod.TallWorldTransformer"
})
@IFMLLoadingPlugin.SortingIndex(5000)
public final class DarkBladesLoadingPlugin implements IFMLLoadingPlugin {
    public DarkBladesLoadingPlugin() {
        MixinBootstrap.init();
        Mixins.addConfiguration("darkblades.mixins.json");
    }

    @Override public String[] getASMTransformerClass() {
        return new String[] { "com.darkworld.coremod.TallWorldTransformer" };
    }
    @Override public String getModContainerClass() { return null; }
    @Override public String getSetupClass() { return null; }
    @Override public void injectData(Map<String, Object> data) { }
    @Override public String getAccessTransformerClass() { return null; }
}
