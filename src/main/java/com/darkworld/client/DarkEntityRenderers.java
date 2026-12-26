package com.darkworld.client;

import com.darkworld.entity.EntityAshling;
import com.darkworld.entity.EntityMarshVermin;
import com.darkworld.entity.EntityScavenger;
import com.darkworld.entity.EntitySettlementNPC;
import com.darkworld.entity.EntityTrialWarden;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public final class DarkEntityRenderers {
    private static final ResourceLocation TEMPORARY_TEXTURE =
            new ResourceLocation("textures/entity/zombie/zombie.png");
    private static final ResourceLocation STEVE_TEXTURE =
            new ResourceLocation("textures/entity/steve.png");
    private DarkEntityRenderers() { }

    public static void register() {
        RenderingRegistry.registerEntityRenderingHandler(EntityScavenger.class,
                (RenderManager manager) -> new RenderBiped<EntityScavenger>(manager, new ModelZombie(), 0.5F) {
                    @Override protected ResourceLocation getEntityTexture(EntityScavenger entity) { return TEMPORARY_TEXTURE; }
                });
        RenderingRegistry.registerEntityRenderingHandler(EntityAshling.class,
                (RenderManager manager) -> new RenderBiped<EntityAshling>(manager, new ModelZombie(), 0.35F) {
                    @Override protected ResourceLocation getEntityTexture(EntityAshling entity) { return TEMPORARY_TEXTURE; }
                });
        RenderingRegistry.registerEntityRenderingHandler(EntityMarshVermin.class,
                (RenderManager manager) -> new RenderBiped<EntityMarshVermin>(manager, new ModelZombie(), 0.3F) {
                    @Override protected ResourceLocation getEntityTexture(EntityMarshVermin entity) { return TEMPORARY_TEXTURE; }
                });
        RenderingRegistry.registerEntityRenderingHandler(EntitySettlementNPC.class,
                (RenderManager manager) -> new RenderBiped<EntitySettlementNPC>(
                        manager, new ModelPlayer(0.0F, false), 0.5F) {
                    @Override protected ResourceLocation getEntityTexture(EntitySettlementNPC entity) { return STEVE_TEXTURE; }
                });
        // Temporary silhouette until the dedicated Warden model/texture package lands.
        RenderingRegistry.registerEntityRenderingHandler(EntityTrialWarden.class,
                (RenderManager manager) -> new RenderBiped<EntityTrialWarden>(
                        manager, new ModelZombie(), 0.9F) {
                    @Override protected ResourceLocation getEntityTexture(EntityTrialWarden entity) { return TEMPORARY_TEXTURE; }
                });
    }
}
