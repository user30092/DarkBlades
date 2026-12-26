package com.darkworld.coremod.darkmixin;

import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.util.ArrayList;
import java.util.List;

/** Exact-count integer constant replacement with runtime-mapped hook descriptors. */
public final class DarkConstantInjection {
    private static final FMLDeobfuscatingRemapper REMAPPER =
        FMLDeobfuscatingRemapper.INSTANCE;

    private DarkConstantInjection() { }

    public static void replaceWithThisHook(MethodNode method, int value, String hookOwner,
                                           String hookName, String hookDescriptor, String id) {
        replace(method, null, null, null, value, hookOwner, hookName, hookDescriptor, id);
    }

    public static void replaceWithFieldHook(MethodNode method, String targetOwner,
                                            String fieldName, String fieldDescriptor, int value,
                                            String hookOwner, String hookName,
                                            String hookDescriptor, String id) {
        replace(method, targetOwner, fieldName, fieldDescriptor, value,
            hookOwner, hookName, hookDescriptor, id);
    }

    private static void replace(MethodNode method, String targetOwner, String fieldName,
                                String fieldDescriptor, int value, String hookOwner,
                                String hookName, String hookDescriptor, String id) {
        Type hookType = Type.getMethodType(hookDescriptor);
        Type[] hookArguments = hookType.getArgumentTypes();
        if (hookArguments.length != 1
            || (hookArguments[0].getSort() != Type.OBJECT
                && hookArguments[0].getSort() != Type.ARRAY)
            || hookType.getReturnType().getSort() != Type.INT) {
            throw new IllegalArgumentException("Invalid constant hook descriptor for "
                + id + ": " + hookDescriptor);
        }

        List<AbstractInsnNode> matches = new ArrayList<AbstractInsnNode>();
        for (AbstractInsnNode instruction = method.instructions.getFirst();
             instruction != null; instruction = instruction.getNext()) {
            Integer candidate = integerValue(instruction);
            if (candidate != null && candidate.intValue() == value) matches.add(instruction);
        }
        if (matches.size() != 1) {
            throw new IllegalStateException("DarkMixin expected one constant "
                + value + " for " + id + ", found " + matches.size());
        }

        InsnList replacement = new InsnList();
        if (fieldName == null) {
            replacement.add(new VarInsnNode(Opcodes.ALOAD, 0));
        } else {
            replacement.add(new VarInsnNode(Opcodes.ALOAD, 0));
            replacement.add(new FieldInsnNode(Opcodes.GETFIELD, targetOwner,
                fieldName, fieldDescriptor));
        }

        // Descriptor strings are not remapped by SpecialSource. Resolve the
        // hook descriptor in the active LaunchWrapper namespace at runtime.
        String runtimeHookDescriptor = REMAPPER.mapMethodDesc(hookDescriptor);
        replacement.add(new MethodInsnNode(Opcodes.INVOKESTATIC, hookOwner, hookName,
            runtimeHookDescriptor, false));

        AbstractInsnNode original = matches.get(0);
        method.instructions.insertBefore(original, replacement);
        method.instructions.remove(original);
    }

    private static Integer integerValue(AbstractInsnNode instruction) {
        int opcode = instruction.getOpcode();
        if (opcode >= Opcodes.ICONST_M1 && opcode <= Opcodes.ICONST_5) {
            return Integer.valueOf(opcode - Opcodes.ICONST_0);
        }
        if (instruction instanceof IntInsnNode
            && (opcode == Opcodes.BIPUSH || opcode == Opcodes.SIPUSH)) {
            return Integer.valueOf(((IntInsnNode) instruction).operand);
        }
        if (instruction instanceof LdcInsnNode) {
            Object value = ((LdcInsnNode) instruction).cst;
            if (value instanceof Integer) return (Integer) value;
        }
        return null;
    }
}
