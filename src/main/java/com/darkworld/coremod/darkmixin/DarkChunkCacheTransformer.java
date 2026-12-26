package com.darkworld.coremod.darkmixin;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

public final class DarkChunkCacheTransformer extends DarkAsmClassTransformer {
    private static final String HOOK = "com/darkworld/coremod/TallWorldHooks";
    public DarkChunkCacheTransformer() {
        super("net.minecraft.world.ChunkCache");
        DarkMixinAudit.expect("ChunkCache.getBlockState", 1);
        DarkMixinAudit.expect("ChunkCache.getLightForExt", 1);
        DarkMixinAudit.expect("ChunkCache.getLightFor", 1);
    }
    @Override protected boolean transformClass(ClassNode node) {
        FieldNode world = DarkFieldSelector.requireUnique(node,
            new String[] { "world", "field_72815_e" },
            "Lnet/minecraft/world/World;", "ChunkCache.world");
        MethodNode blockState = DarkMethodSelector.requireUnique(node,
            new String[] { "getBlockState", "func_180495_p" },
            "(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;",
            "ChunkCache.getBlockState");
        DarkHeadInjection.injectReferenceHookFromField(blockState, node.name,
            world.name, world.desc, HOOK, "getWorldBlockState", "ChunkCache.getBlockState");
        DarkMixinAudit.applied("ChunkCache.getBlockState");

        MethodNode lightExt = DarkMethodSelector.requireUnique(node,
            new String[] { "getLightForExt", "func_175629_a" },
            "(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;)I",
            "ChunkCache.getLightForExt");
        DarkHeadInjection.injectIntHookFromField(lightExt, node.name,
            world.name, world.desc, HOOK, "getLightForExt", "ChunkCache.getLightForExt");
        DarkMixinAudit.applied("ChunkCache.getLightForExt");

        MethodNode light = DarkMethodSelector.requireUnique(node,
            new String[] { "getLightFor", "func_175628_b" },
            "(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;)I",
            "ChunkCache.getLightFor");
        DarkHeadInjection.injectIntHookFromField(light, node.name,
            world.name, world.desc, HOOK, "getLightFor", "ChunkCache.getLightFor");
        DarkMixinAudit.applied("ChunkCache.getLightFor");
        DarkMixinAudit.verifyRequired("ChunkCache.");
        return true;
    }
}
