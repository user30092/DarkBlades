package com.darkworld.coremod.darkmixin;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class DarkWorldHeightTransformer extends DarkAsmClassTransformer {
    private static final String HOOK = "com/darkworld/coremod/TallWorldHooks";
    public DarkWorldHeightTransformer() {
        super("net.minecraft.world.World");
        String[] ids = { "World.isValid", "World.isOutsideBuildHeight", "World.checkLight",
            "World.checkLightFor", "World.getLight", "World.getLightWithNeighbors",
            "World.canSeeSky", "World.getCombinedLight", "World.getActualHeight", "World.isAreaLoaded", "World.setBlockState.trace" };
        for (String id : ids) DarkMixinAudit.expect(id, 1);
    }
    @Override protected boolean transformClass(ClassNode node) {
        MethodNode setBlockState = DarkMethodSelector.requireUnique(node,
            new String[] { "setBlockState", "func_180501_a" },
            "(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z",
            "World.setBlockState");
        InsnList trace = new InsnList();
        trace.add(new VarInsnNode(Opcodes.ALOAD, 0));
        trace.add(new VarInsnNode(Opcodes.ALOAD, 1));
        trace.add(new VarInsnNode(Opcodes.ALOAD, 2));
        trace.add(new VarInsnNode(Opcodes.ILOAD, 3));
        trace.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK,
            "traceWorldSetBlockState",
            "(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;"
                + "Lnet/minecraft/block/state/IBlockState;I)V", false));
        setBlockState.instructions.insert(trace);
        DarkMixinAudit.applied("World.setBlockState.trace");
        inject(node, new String[] { "isValid", "func_175701_a" },
            "(Lnet/minecraft/util/math/BlockPos;)Z", "isValidBlockPosition", "World.isValid");
        inject(node, new String[] { "isOutsideBuildHeight", "func_189509_E" },
            "(Lnet/minecraft/util/math/BlockPos;)Z", "isOutsideBuildHeight", "World.isOutsideBuildHeight");
        inject(node, new String[] { "checkLight", "func_175664_x" },
            "(Lnet/minecraft/util/math/BlockPos;)Z", "checkLight", "World.checkLight");
        inject(node, new String[] { "checkLightFor", "func_180500_c" },
            "(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;)Z",
            "checkLightFor", "World.checkLightFor");
        inject(node, new String[] { "getLight", "func_175671_l" },
            "(Lnet/minecraft/util/math/BlockPos;)I", "getLight", "World.getLight");
        inject(node, new String[] { "getLight", "func_175721_c" },
            "(Lnet/minecraft/util/math/BlockPos;Z)I", "getLightWithNeighbors", "World.getLightWithNeighbors");
        inject(node, new String[] { "canSeeSky", "func_175675_v" },
            "(Lnet/minecraft/util/math/BlockPos;)Z", "canSeeSky", "World.canSeeSky");
        inject(node, new String[] { "getCombinedLight", "func_175626_b" },
            "(Lnet/minecraft/util/math/BlockPos;I)I", "getCombinedLight", "World.getCombinedLight");
        inject(node, new String[] { "getActualHeight", "func_72940_L" },
            "()I", "getActualHeight", "World.getActualHeight");
        MethodNode areaLoaded = DarkMethodSelector.requireUnique(node,
            new String[] { "isAreaLoaded", "func_175663_a" }, "(IIIIIIZ)Z", "World.isAreaLoaded");
        DarkConstantInjection.replaceWithThisHook(areaLoaded, 256, HOOK,
            "getVerticalBuildHeight", "(Lnet/minecraft/world/World;)I", "World.isAreaLoaded");
        DarkMixinAudit.applied("World.isAreaLoaded");
        DarkMixinAudit.verifyRequired("World.");
        return true;
    }
    private static void inject(ClassNode owner, String[] names, String descriptor,
                               String hook, String id) {
        MethodNode method = DarkMethodSelector.requireUnique(owner, names, descriptor, id);
        DarkHeadInjection.injectIntHook(method, owner.name, HOOK, hook, id);
        DarkMixinAudit.applied(id);
    }
}
