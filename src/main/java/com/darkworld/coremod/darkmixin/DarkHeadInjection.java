package com.darkworld.coremod.darkmixin;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/** Injects an int-sentinel static hook at method entry and optionally returns early. */
public final class DarkHeadInjection {
    private DarkHeadInjection() { }

    public static void injectIntHook(MethodNode target, String hookOwner,
                                     String hookName, String hookDescriptor,
                                     String diagnosticId) {
        Type targetType = Type.getMethodType(target.desc);
        Type returnType = targetType.getReturnType();
        if (returnType.getSort() != Type.BOOLEAN && returnType.getSort() != Type.INT) {
            throw new IllegalArgumentException("DarkMixin HEAD hook requires boolean/int target: "
                + diagnosticId);
        }

        Type[] targetArgs = targetType.getArgumentTypes();
        Type[] hookArgs = Type.getArgumentTypes(hookDescriptor);
        if (hookArgs.length != targetArgs.length + 1
            || hookArgs[0].getSort() != Type.OBJECT
            || Type.getReturnType(hookDescriptor).getSort() != Type.INT) {
            throw new IllegalArgumentException("Invalid DarkMixin hook descriptor for "
                + diagnosticId + ": " + hookDescriptor);
        }

        for (int i = 0; i < targetArgs.length; i++) {
            if (!targetArgs[i].equals(hookArgs[i + 1])) {
                throw new IllegalArgumentException("DarkMixin hook argument " + i
                    + " does not match target method for " + diagnosticId);
            }
        }

        InsnList code = new InsnList();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        int local = 1;
        for (Type argument : targetArgs) {
            code.add(new VarInsnNode(argument.getOpcode(Opcodes.ILOAD), local));
            local += argument.getSize();
        }
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, hookOwner, hookName,
            hookDescriptor, false));
        code.add(new InsnNode(Opcodes.DUP));
        code.add(new InsnNode(Opcodes.ICONST_M1));
        LabelNode vanilla = new LabelNode();
        code.add(new JumpInsnNode(Opcodes.IF_ICMPEQ, vanilla));
        code.add(new InsnNode(Opcodes.IRETURN));
        code.add(vanilla);
        code.add(new FrameNode(Opcodes.F_SAME1, 0, null, 1,
            new Object[] { Integer.valueOf(Opcodes.INTEGER) }));
        code.add(new InsnNode(Opcodes.POP));
        target.instructions.insert(code);
    }
}
