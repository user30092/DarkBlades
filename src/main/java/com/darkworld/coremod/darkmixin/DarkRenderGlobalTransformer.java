package com.darkworld.coremod.darkmixin;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

public final class DarkRenderGlobalTransformer extends DarkAsmClassTransformer {
    public DarkRenderGlobalTransformer() {
        super("net.minecraft.client.renderer.RenderGlobal");
        DarkMixinAudit.expect("RenderGlobal.getRenderChunkOffset.buildHeight", 1);
    }
    @Override protected boolean transformClass(ClassNode node) {
        FieldNode world = DarkFieldSelector.requireUnique(node,
            new String[] { "world", "field_72769_h" },
            "Lnet/minecraft/client/multiplayer/WorldClient;", "RenderGlobal.world");
        MethodNode method = DarkMethodSelector.requireUnique(node,
            new String[] { "getRenderChunkOffset", "func_181562_a" },
            "(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/client/renderer/chunk/RenderChunk;Lnet/minecraft/util/EnumFacing;)Lnet/minecraft/client/renderer/chunk/RenderChunk;",
            "RenderGlobal.getRenderChunkOffset");
        DarkConstantInjection.replaceWithFieldHook(method, node.name, world.name, world.desc,
            256, "com/darkworld/coremod/TallWorldHooks", "getVerticalBuildHeightForRender",
            "(Ljava/lang/Object;)I", "RenderGlobal.getRenderChunkOffset.buildHeight");
        DarkMixinAudit.applied("RenderGlobal.getRenderChunkOffset.buildHeight");
        DarkMixinAudit.verifyRequired("RenderGlobal.");
        return true;
    }
}
