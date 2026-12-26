package com.darkworld.coremod;

import com.darkworld.coremod.darkmixin.DarkChunkCacheTransformer;
import com.darkworld.coremod.darkmixin.DarkChunkTransformer;
import com.darkworld.coremod.darkmixin.DarkMixinRegistry;
import com.darkworld.coremod.darkmixin.DarkMixinTransformer;
import com.darkworld.coremod.darkmixin.DarkRenderGlobalTransformer;
import com.darkworld.coremod.darkmixin.DarkViewFrustumTransformer;
import com.darkworld.coremod.darkmixin.DarkWorldHeightTransformer;
import com.darkworld.coremod.darkmixin.DarkWorldServerTransformer;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

import java.util.Map;

/** FML bootstrap for the native DarkMixin LaunchWrapper transformer set. */
@IFMLLoadingPlugin.Name("DarkBladesCore")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.TransformerExclusions({
    "com.darkworld.coremod.DarkBladesLoadingPlugin",
    "com.darkworld.coremod.darkmixin."
})
public final class DarkBladesLoadingPlugin implements IFMLLoadingPlugin {
    public DarkBladesLoadingPlugin() {
        DarkMixinRegistry.register(new DarkWorldHeightTransformer());
        DarkMixinRegistry.register(new DarkChunkTransformer());
        DarkMixinRegistry.register(new DarkChunkCacheTransformer());
        DarkMixinRegistry.register(new DarkWorldServerTransformer());
        DarkMixinRegistry.register(new DarkViewFrustumTransformer());
        DarkMixinRegistry.register(new DarkRenderGlobalTransformer());
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[] { DarkMixinTransformer.class.getName() };
    }

    @Override public String getModContainerClass() { return null; }
    @Override public String getSetupClass() { return null; }
    @Override public void injectData(Map<String, Object> data) { }
    @Override public String getAccessTransformerClass() { return null; }
}
