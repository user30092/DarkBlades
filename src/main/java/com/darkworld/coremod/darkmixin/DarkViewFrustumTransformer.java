package com.darkworld.coremod.darkmixin;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

public final class DarkViewFrustumTransformer extends DarkAsmClassTransformer {
    public DarkViewFrustumTransformer() {
        super("net.minecraft.client.renderer.ViewFrustum");
        DarkMixinAudit.expect("ViewFrustum.setCountChunksXYZ.verticalSections", 1);
    }
    @Override protected boolean transformClass(ClassNode node) {
        FieldNode world = DarkFieldSelector.requireUnique(node,
            new String[] { "world", "field_178167_b" },
            "Lnet/minecraft/world/World;", "ViewFrustum.world");
        MethodNode method = DarkMethodSelector.requireUnique(node,
            new String[] { "setCountChunksXYZ", "func_178159_a" }, "(I)V",
            "ViewFrustum.setCountChunksXYZ");
        DarkConstantInjection.replaceWithFieldHook(method, node.name, world.name, world.desc,
            16, "com/darkworld/coremod/TallWorldHooks", "getVerticalRenderSectionCountForRender",
            "(Ljava/lang/Object;)I", "ViewFrustum.setCountChunksXYZ.verticalSections");
        DarkMixinAudit.applied("ViewFrustum.setCountChunksXYZ.verticalSections");
        DarkMixinAudit.verifyRequired("ViewFrustum.");
        return true;
    }
}
