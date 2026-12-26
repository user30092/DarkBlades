package com.darkworld.coremod.darkmixin;

import com.darkworld.coremod.TallWorldHooks;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * First migrated Tall World patch group. It covers the unique-signature World
 * light-query methods; ambiguous signatures stay on the Sponge handlers until
 * their MCP/SRG aliases are explicitly resolved.
 */
public final class DarkWorldHeightTransformer extends DarkAsmClassTransformer {
    private static final String HOOK_OWNER = "com/darkworld/coremod/TallWorldHooks";

    public DarkWorldHeightTransformer() {
        super("net.minecraft.world.World");
        DarkMixinAudit.expect("World.getLight(BlockPos)", 1);
        DarkMixinAudit.expect("World.getLight(BlockPos,boolean)", 1);
        DarkMixinAudit.expect("World.canSeeSky(BlockPos)", 1);
        DarkMixinAudit.expect("World.getCombinedLight(BlockPos,int)", 1);
        DarkMixinAudit.expect("World.checkLightFor(EnumSkyBlock,BlockPos)", 1);
    }

    @Override
    protected boolean transformClass(ClassNode node) {
        inject(node, "(Lnet/minecraft/util/math/BlockPos;)I",
            "getLight", "World.getLight(BlockPos)");
        inject(node, "(Lnet/minecraft/util/math/BlockPos;Z)I",
            "getLightWithNeighbors", "World.getLight(BlockPos,boolean)");
        inject(node, "(Lnet/minecraft/util/math/BlockPos;)Z",
            "canSeeSky", "World.canSeeSky(BlockPos)");
        inject(node, "(Lnet/minecraft/util/math/BlockPos;I)I",
            "getCombinedLight", "World.getCombinedLight(BlockPos,int)");
        inject(node, "(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;)Z",
            "checkLightFor", "World.checkLightFor(EnumSkyBlock,BlockPos)");
        DarkMixinAudit.verifyRequired();
        return true;
    }

    private void inject(ClassNode owner, String descriptor, String hookName, String auditId) {
        MethodNode method = DarkMethodSelector.requireUniqueByDescriptor(owner, descriptor, auditId);
        String hookDescriptor = createHookDescriptor(owner.name, method.desc);
        DarkHeadInjection.injectIntHook(method, HOOK_OWNER, hookName, hookDescriptor, auditId);
        DarkMixinAudit.applied(auditId);
    }

    private static String createHookDescriptor(String owner, String targetDescriptor) {
        int close = targetDescriptor.indexOf(')');
        if (close < 0) throw new IllegalArgumentException("Invalid target method descriptor");
        return "(L" + owner + ";" + targetDescriptor.substring(1, close + 1) + "I";
    }
}
