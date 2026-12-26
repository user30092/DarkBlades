package com.darkworld.coremod.darkmixin;
import org.objectweb.asm.Opcodes;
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

/** Exact-count integer constant replacement. */
public final class DarkConstantInjection {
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
        org.objectweb.asm.Type hook = org.objectweb.asm.Type.getMethodType(hookDescriptor);
        org.objectweb.asm.Type[] arguments = hook.getArgumentTypes();
        if (arguments.length != 1 || arguments[0].getSort() != org.objectweb.asm.Type.OBJECT
            || hook.getReturnType().getSort() != org.objectweb.asm.Type.INT) {
            throw new IllegalArgumentException("Invalid constant hook descriptor for " + id + ": " + hookDescriptor);
        }
        List<AbstractInsnNode> matches = new ArrayList<AbstractInsnNode>();
        for (AbstractInsnNode n = method.instructions.getFirst(); n != null; n = n.getNext()) {
            Integer candidate = integerValue(n);
            if (candidate != null && candidate.intValue() == value) matches.add(n);
        }
        if (matches.size() != 1) throw new IllegalStateException("DarkMixin expected one constant "
            + value + " for " + id + ", found " + matches.size());

        InsnList replacement = new InsnList();
        replacement.add(new VarInsnNode(Opcodes.ALOAD, 0));
        if (fieldName != null) {
            replacement.add(new FieldInsnNode(Opcodes.GETFIELD, targetOwner, fieldName, fieldDescriptor));
        }
        replacement.add(new MethodInsnNode(Opcodes.INVOKESTATIC, hookOwner, hookName, hookDescriptor, false));
        AbstractInsnNode original = matches.get(0);
        method.instructions.insertBefore(original, replacement);
        method.instructions.remove(original);
    }

    private static Integer integerValue(AbstractInsnNode instruction) {
        int opcode = instruction.getOpcode();
        if (opcode >= Opcodes.ICONST_M1 && opcode <= Opcodes.ICONST_5) {
            return Integer.valueOf(opcode - Opcodes.ICONST_0);
        }
        if (instruction instanceof IntInsnNode && (opcode == Opcodes.BIPUSH || opcode == Opcodes.SIPUSH)) {
            return Integer.valueOf(((IntInsnNode) instruction).operand);
        }
        if (instruction instanceof LdcInsnNode) {
            Object value = ((LdcInsnNode) instruction).cst;
            if (value instanceof Integer) return (Integer) value;
        }
        return null;
    }
}
