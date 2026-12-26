package com.darkworld.coremod;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.Type;

/** Dimension-scoped 1.12.2 World/Chunk access transformer. */
public final class TallWorldTransformer implements IClassTransformer {
    private static final String WORLD = "net.minecraft.world.World";
    private static final String CHUNK = "net.minecraft.world.chunk.Chunk";
    private static final String POS = "net.minecraft.util.math.BlockPos";
    private static final String STATE = "net.minecraft.block.state.IBlockState";
    private static final String SKY = "net.minecraft.world.EnumSkyBlock";
    private static final String HOOKS = "com/darkworld/coremod/TallWorldHooks";

    @Override public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || (!WORLD.equals(transformedName) && !CHUNK.equals(transformedName))) {
            return basicClass;
        }
        try {
            ClassReader reader = new ClassReader(basicClass);
            ClassNode node = new ClassNode(Opcodes.ASM5);
            reader.accept(node, 0);
            boolean changed = WORLD.equals(transformedName)
                ? patchWorld(node, name) : patchChunk(node, name);
            if (!changed) return basicClass;
            ClassWriter writer = new ClassWriter(reader,
                ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS);
            node.accept(writer);
            return writer.toByteArray();
        } catch (Throwable failure) {
            throw new IllegalStateException("DarkBlades could not safely transform "
                + transformedName + " (" + name + ")", failure);
        }
    }

    private boolean patchWorld(ClassNode node, String owner) {
        boolean changed = false;
        for (MethodNode method : node.methods) {
            String mapped = mapName(owner, method);
            String desc = mapDesc(method.desc);
            if ("isOutsideBuildHeight".equals(mapped) && desc.equals("(L" + POS + ";)Z")) {
                injectIntOverride(method, new int[] {0}, "isOutsideBuildHeight",
                    "(Lnet/minecraft/world/World;L" + POS + ";)I");
                changed = true;
            } else if ("checkLight".equals(mapped) && desc.equals("(L" + POS + ";)Z")) {
                injectIntOverride(method, new int[] {0}, "checkLight",
                    "(Lnet/minecraft/world/World;L" + POS + ";)I");
                changed = true;
            } else if ("checkLightFor".equals(mapped) && desc.equals("(L" + SKY + ";L" + POS + ";)Z")) {
                injectIntOverride(method, new int[] {0, 1}, "checkLightFor",
                    "(Lnet/minecraft/world/World;L" + SKY + ";L" + POS + ";)I");
                changed = true;
            } else if ("getLight".equals(mapped) && desc.equals("(L" + POS + ";)I")) {
                injectIntOverride(method, new int[] {0}, "getLight",
                    "(Lnet/minecraft/world/World;L" + POS + ";)I");
                changed = true;
            } else if ("getLight".equals(mapped) && desc.equals("(L" + POS + ";Z)I")) {
                injectIntOverride(method, new int[] {0, 1}, "getLightWithNeighbors",
                    "(Lnet/minecraft/world/World;L" + POS + ";Z)I");
                changed = true;
            } else if ("canSeeSky".equals(mapped) && desc.equals("(L" + POS + ";)Z")) {
                injectIntOverride(method, new int[] {0}, "canSeeSky",
                    "(Lnet/minecraft/world/World;L" + POS + ";)I");
                changed = true;
            } else if ("getLightFor".equals(mapped) && desc.equals("(L" + SKY + ";L" + POS + ";)I")) {
                injectIntOverride(method, new int[] {0, 1}, "getLightFor",
                    "(Lnet/minecraft/world/World;L" + SKY + ";L" + POS + ";)I");
                changed = true;
            } else if ("getCombinedLight".equals(mapped) && desc.equals("(L" + POS + ";I)I")) {
                injectIntOverride(method, new int[] {0, 1}, "getCombinedLight",
                    "(Lnet/minecraft/world/World;L" + POS + ";I)I");
                changed = true;
            } else if ("getActualHeight".equals(mapped) && desc.equals("()I")) {
                injectIntOverride(method, new int[] {}, "getActualHeight",
                    "(Lnet/minecraft/world/World;)I");
                changed = true;
            } else if ("isAreaLoaded".equals(mapped) && desc.equals("(IIIIIIZ)Z")) {
                changed |= expandAreaLoadedHeight(method);
            }
        }
        return changed;
    }

    private boolean patchChunk(ClassNode node, String owner) {
        boolean changed = false;
        for (MethodNode method : node.methods) {
            String mapped = mapName(owner, method);
            String desc = mapDesc(method.desc);
            if ("getBlockState".equals(mapped) && desc.equals("(L" + POS + ";)L" + STATE + ";")) {
                injectObjectOverride(method, new int[] {0}, "getBlockState",
                    "(Lnet/minecraft/world/chunk/Chunk;L" + POS + ";)L" + STATE + ";");
                changed = true;
            } else if ("setBlockState".equals(mapped)
                && desc.equals("(L" + POS + ";L" + STATE + ";)L" + STATE + ";")) {
                injectObjectOverride(method, new int[] {0, 1}, "setBlockState",
                    "(Lnet/minecraft/world/chunk/Chunk;L" + POS + ";L" + STATE + ";)L" + STATE + ";");
                changed = true;
            } else if ("getHeightValue".equals(mapped) && desc.equals("(II)I")) {
                injectIntOverride(method, new int[] {0, 1}, "getHeightValue",
                    "(Lnet/minecraft/world/chunk/Chunk;II)I");
                changed = true;
            } else if ("getLightSubtracted".equals(mapped) && desc.equals("(L" + POS + ";I)I")) {
                injectIntOverride(method, new int[] {0, 1}, "getChunkLightSubtracted",
                    "(Lnet/minecraft/world/chunk/Chunk;L" + POS + ";I)I");
                changed = true;
            } else if ("canSeeSky".equals(mapped) && desc.equals("(L" + POS + ";)Z")) {
                injectIntOverride(method, new int[] {0}, "canChunkSeeSky",
                    "(Lnet/minecraft/world/chunk/Chunk;L" + POS + ";)I");
                changed = true;
            } else if ("getTopFilledSegment".equals(mapped) && desc.equals("()I")) {
                injectIntOverride(method, new int[] {}, "getTopFilledSegment",
                    "(Lnet/minecraft/world/chunk/Chunk;)I");
                changed = true;
            } else if ("getLightFor".equals(mapped) && desc.equals("(L" + SKY + ";L" + POS + ";)I")) {
                injectIntOverride(method, new int[] {0, 1}, "getChunkLightFor",
                    "(Lnet/minecraft/world/chunk/Chunk;L" + SKY + ";L" + POS + ";)I");
                changed = true;
            }
        }
        return changed;
    }

    private static String mapName(String owner, MethodNode method) {
        return FMLDeobfuscatingRemapper.INSTANCE.mapMethodName(
            owner.replace('.', '/'), method.name, method.desc);
    }
    private static String mapDesc(String desc) {
        return FMLDeobfuscatingRemapper.INSTANCE.mapMethodDesc(desc);
    }

    private static void injectObjectOverride(MethodNode method, int[] args,
                                             String hook, String descriptor) {
        InsnList code = new InsnList();
        LabelNode fallback = new LabelNode();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        for (int i = 0; i < args.length; i++) code.add(new VarInsnNode(Opcodes.ALOAD, args[i] + 1));
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, hook, descriptor, false));
        code.add(new InsnNode(Opcodes.DUP));
        code.add(new JumpInsnNode(Opcodes.IFNULL, fallback));
        code.add(new InsnNode(Opcodes.ARETURN));
        code.add(fallback);
        code.add(new InsnNode(Opcodes.POP));
        method.instructions.insert(code);
    }

    /** Hook returns -1 to continue vanilla, otherwise the integer/boolean result. */
    private static void injectIntOverride(MethodNode method, int[] args,
                                          String hook, String descriptor) {
        InsnList code = new InsnList();
        LabelNode fallback = new LabelNode();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        for (int i = 0; i < args.length; i++) {
            int local = args[i] + 1;
            Type[] hookArguments = Type.getArgumentTypes(descriptor);
            int sort = hookArguments[i + 1].getSort();
            int opcode = (sort == Type.INT || sort == Type.BOOLEAN || sort == Type.BYTE
                || sort == Type.CHAR || sort == Type.SHORT) ? Opcodes.ILOAD : Opcodes.ALOAD;
            code.add(new VarInsnNode(opcode, local));
        }
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, hook, descriptor, false));
        code.add(new InsnNode(Opcodes.DUP));
        code.add(new InsnNode(Opcodes.ICONST_M1));
        code.add(new JumpInsnNode(Opcodes.IF_ICMPEQ, fallback));
        code.add(new InsnNode(Opcodes.IRETURN));
        code.add(fallback);
        code.add(new InsnNode(Opcodes.POP));
        method.instructions.insert(code);
    }

    private static boolean expandAreaLoadedHeight(MethodNode method) {
        boolean changed = false;
        for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
            if (insn instanceof IntInsnNode && ((IntInsnNode) insn).operand == 256) {
                ((IntInsnNode) insn).operand = 384;
                changed = true;
            }
        }
        return changed;
    }
}
