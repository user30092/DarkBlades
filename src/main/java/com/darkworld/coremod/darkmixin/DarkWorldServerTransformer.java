package com.darkworld.coremod.darkmixin;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

public final class DarkWorldServerTransformer extends DarkAsmClassTransformer {
    public DarkWorldServerTransformer() {
        super("net.minecraft.world.WorldServer");
        DarkMixinAudit.expect("WorldServer.updateBlocks.getBlockStorageArray", 1);
    }
    @Override protected boolean transformClass(ClassNode node) {
        MethodNode update = DarkMethodSelector.requireUnique(node,
            new String[] { "updateBlocks", "func_147456_g" }, "()V", "WorldServer.updateBlocks");
        DarkInvocationRedirect.redirectVirtualCall(update,
            new String[] { "net/minecraft/world/chunk/Chunk" },
            new String[] { "getBlockStorageArray", "func_76587_i" },
            "()[Lnet/minecraft/world/chunk/storage/ExtendedBlockStorage;",
            "com/darkworld/coremod/TallWorldHooks", "getTickStorageArray",
            "WorldServer.updateBlocks.getBlockStorageArray");
        DarkMixinAudit.applied("WorldServer.updateBlocks.getBlockStorageArray");
        DarkMixinAudit.verifyRequired("WorldServer.");
        return true;
    }
}
