package com.darkworld.coremod.darkmixin;
import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class DarkChunkTransformer extends DarkAsmClassTransformer {
    private static final String HOOK = "com/darkworld/coremod/TallWorldHooks";
    private static final FMLDeobfuscatingRemapper REMAPPER = FMLDeobfuscatingRemapper.INSTANCE;
    public DarkChunkTransformer() {
        super("net.minecraft.world.chunk.Chunk");
        String[] ids = { "Chunk.constructor.entitySections", "Chunk.enqueueRelightChecks",
            "Chunk.checkLight", "Chunk.recheckGaps", "Chunk.getBlockState", "Chunk.setBlockState",
            "Chunk.getHeightValue", "Chunk.getLowestHeight", "Chunk.getPrecipitationHeight",
            "Chunk.getLightSubtracted", "Chunk.canSeeSky", "Chunk.getTopFilledSegment",
            "Chunk.isEmptyBetween", "Chunk.getLightFor" };
        for (String id : ids) DarkMixinAudit.expect(id, 1);
    }
    @Override protected boolean transformClass(ClassNode node) {
        expandEntitySections(node);
        injectVoid(node, new String[] { "enqueueRelightChecks", "func_76594_o" }, "()V",
            "skipVanillaRelightChecks", "Chunk.enqueueRelightChecks");
        injectVoid(node, new String[] { "checkLight", "func_150809_p" }, "()V",
            "handleTallChunkLightPopulation", "Chunk.checkLight");
        injectVoid(node, new String[] { "recheckGaps", "func_150803_c" }, "(Z)V",
            "skipVanillaRelightChecks", "Chunk.recheckGaps");
        injectRef(node, new String[] { "getBlockState", "func_177435_g" },
            "(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;",
            "getBlockState", "Chunk.getBlockState");
        injectRef(node, new String[] { "setBlockState", "func_177436_a" },
            "(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)Lnet/minecraft/block/state/IBlockState;",
            "setBlockState", "Chunk.setBlockState");
        injectInt(node, new String[] { "getHeightValue", "func_76611_b" }, "(II)I",
            "getHeightValue", "Chunk.getHeightValue");
        injectInt(node, new String[] { "getLowestHeight", "func_177442_v" }, "()I",
            "getLowestHeight", "Chunk.getLowestHeight");
        injectRef(node, new String[] { "getPrecipitationHeight", "func_177440_h" },
            "(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/BlockPos;",
            "getPrecipitationHeight", "Chunk.getPrecipitationHeight");
        injectInt(node, new String[] { "getLightSubtracted", "func_177443_a" },
            "(Lnet/minecraft/util/math/BlockPos;I)I", "getChunkLightSubtracted", "Chunk.getLightSubtracted");
        injectInt(node, new String[] { "canSeeSky", "func_177444_d" },
            "(Lnet/minecraft/util/math/BlockPos;)Z", "canChunkSeeSky", "Chunk.canSeeSky");
        injectInt(node, new String[] { "getTopFilledSegment", "func_76625_h" }, "()I",
            "getTopFilledSegment", "Chunk.getTopFilledSegment");
        injectInt(node, new String[] { "isEmptyBetween", "func_76606_c" }, "(II)Z",
            "isEmptyBetween", "Chunk.isEmptyBetween");
        injectInt(node, new String[] { "getLightFor", "func_177413_a" },
            "(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;)I",
            "getChunkLightFor", "Chunk.getLightFor");
        DarkMixinAudit.verifyRequired("Chunk.");
        return true;
    }
    private void expandEntitySections(ClassNode owner) {
        FieldNode field = DarkFieldSelector.requireUnique(owner,
            new String[] { "entityLists", "field_76645_j" },
            "[Lnet/minecraft/util/ClassInheritanceMultiMap;", "Chunk.entityLists");
        MethodNode constructor = DarkMethodSelector.requireUniqueByDescriptor(owner,
            "(Lnet/minecraft/world/World;II)V", "Chunk.<init>(World,int,int)");
        int returns = 0;
        org.objectweb.asm.tree.AbstractInsnNode returnNode = null;
        for (org.objectweb.asm.tree.AbstractInsnNode n = constructor.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n.getOpcode() == Opcodes.RETURN) { returns++; returnNode = n; }
        }
        if (returns != 1) throw new IllegalStateException(
            "DarkMixin expected one normal return in Chunk constructor, found " + returns);

        String fieldDescriptor = REMAPPER.mapDesc(field.desc);
        String ownerDescriptor = "L" + REMAPPER.mapType(owner.name) + ";";
        String hookDescriptor = "(" + ownerDescriptor + "Lnet/minecraft/world/World;"
            + fieldDescriptor + ")" + fieldDescriptor;

        InsnList code = new InsnList();
        // Keep the receiver for PUTFIELD below the helper arguments.
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new VarInsnNode(Opcodes.ALOAD, 1));
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        code.add(new FieldInsnNode(Opcodes.GETFIELD, owner.name, field.name, field.desc));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOK,
            "expandEntitySections", hookDescriptor, false));
        code.add(new FieldInsnNode(Opcodes.PUTFIELD, owner.name, field.name, field.desc));
        constructor.instructions.insertBefore(returnNode, code);
        DarkMixinAudit.applied("Chunk.constructor.entitySections");
    }
    private static void injectVoid(ClassNode owner, String[] names, String desc, String hook, String id) {
        MethodNode method = DarkMethodSelector.requireUnique(owner, names, desc, id);
        DarkHeadInjection.injectBooleanVoidHook(method, owner.name, HOOK, hook, false, id);
        DarkMixinAudit.applied(id);
    }
    private static void injectInt(ClassNode owner, String[] names, String desc, String hook, String id) {
        MethodNode method = DarkMethodSelector.requireUnique(owner, names, desc, id);
        DarkHeadInjection.injectIntHook(method, owner.name, HOOK, hook, id);
        DarkMixinAudit.applied(id);
    }
    private static void injectRef(ClassNode owner, String[] names, String desc, String hook, String id) {
        MethodNode method = DarkMethodSelector.requireUnique(owner, names, desc, id);
        DarkHeadInjection.injectReferenceHook(method, owner.name, HOOK, hook, id);
        DarkMixinAudit.applied(id);
    }
}
