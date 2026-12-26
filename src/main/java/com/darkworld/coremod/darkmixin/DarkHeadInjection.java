package com.darkworld.coremod.darkmixin;

import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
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

/**
 * HEAD injection primitives.
 * Integer hooks use -1 to delegate to vanilla. Reference hooks use null.
 * Void hooks return true to cancel the target method.
 */
public final class DarkHeadInjection {
    private static final FMLDeobfuscatingRemapper REMAPPER =
        FMLDeobfuscatingRemapper.INSTANCE;

    private DarkHeadInjection() { }

    public static void injectIntHook(MethodNode target, String targetOwner,
                                     String hookOwner, String hookName, String id) {
        String receiver = "L" + REMAPPER.mapType(targetOwner) + ";";
        String mappedTarget = REMAPPER.mapMethodDesc(target.desc);
        injectValueHook(target, targetOwner, null, null, hookOwner, hookName,
            prepend(receiver, mappedTarget, "I"), ValueKind.INT, id);
    }

    public static void injectIntHookFromField(MethodNode target, String targetOwner,
                                              String fieldName, String fieldDescriptor,
                                              String hookOwner, String hookName, String id) {
        String receiver = REMAPPER.mapDesc(fieldDescriptor);
        String mappedTarget = REMAPPER.mapMethodDesc(target.desc);
        injectValueHook(target, targetOwner, fieldName, fieldDescriptor, hookOwner, hookName,
            prepend(receiver, mappedTarget, "I"), ValueKind.INT, id);
    }

    public static void injectReferenceHook(MethodNode target, String targetOwner,
                                           String hookOwner, String hookName, String id) {
        String receiver = "L" + REMAPPER.mapType(targetOwner) + ";";
        String mappedTarget = REMAPPER.mapMethodDesc(target.desc);
        String result = Type.getReturnType(mappedTarget).getDescriptor();
        injectValueHook(target, targetOwner, null, null, hookOwner, hookName,
            prepend(receiver, mappedTarget, result), ValueKind.REFERENCE, id);
    }

    public static void injectReferenceHookFromField(MethodNode target, String targetOwner,
                                                    String fieldName, String fieldDescriptor,
                                                    String hookOwner, String hookName, String id) {
        String receiver = REMAPPER.mapDesc(fieldDescriptor);
        String mappedTarget = REMAPPER.mapMethodDesc(target.desc);
        String result = Type.getReturnType(mappedTarget).getDescriptor();
        injectValueHook(target, targetOwner, fieldName, fieldDescriptor, hookOwner, hookName,
            prepend(receiver, mappedTarget, result), ValueKind.REFERENCE, id);
    }

    public static void injectBooleanVoidHook(MethodNode target, String targetOwner,
                                             String hookOwner, String hookName,
                                             boolean includeTargetArguments, String id) {
        if ((target.access & Opcodes.ACC_STATIC) != 0) {
            throw new IllegalArgumentException("Void HEAD hooks require an instance method: " + id);
        }
        if (Type.getReturnType(REMAPPER.mapMethodDesc(target.desc)).getSort() != Type.VOID) {
            throw new IllegalArgumentException("Void HEAD hook cannot target a non-void method: " + id);
        }
        String mappedOwner = REMAPPER.mapType(targetOwner);
        String mappedTarget = REMAPPER.mapMethodDesc(target.desc);
        Type[] arguments = Type.getArgumentTypes(mappedTarget);
        StringBuilder descriptor = new StringBuilder("(L").append(mappedOwner).append(';');
        if (includeTargetArguments) {
            for (Type argument : arguments) descriptor.append(argument.getDescriptor());
        }
        descriptor.append(")Z");

        InsnList code = new InsnList();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        if (includeTargetArguments) appendArguments(code, target.desc);
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, hookOwner, hookName,
            descriptor.toString(), false));
        LabelNode vanilla = new LabelNode();
        code.add(new JumpInsnNode(Opcodes.IFEQ, vanilla));
        code.add(new InsnNode(Opcodes.RETURN));
        code.add(vanilla);
        code.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
        target.instructions.insert(code);
    }

    private enum ValueKind { INT, REFERENCE }

    private static void injectValueHook(MethodNode target, String targetOwner,
                                        String fieldName, String fieldDescriptor,
                                        String hookOwner, String hookName,
                                        String hookDescriptor, ValueKind kind, String id) {
        if ((target.access & Opcodes.ACC_STATIC) != 0) {
            throw new IllegalArgumentException("HEAD hooks require an instance method: " + id);
        }
        String mappedTarget = REMAPPER.mapMethodDesc(target.desc);
        Type targetType = Type.getMethodType(mappedTarget);
        Type hookType = Type.getMethodType(hookDescriptor);
        Type result = targetType.getReturnType();
        Type hookResult = hookType.getReturnType();

        if (kind == ValueKind.INT) {
            if ((result.getSort() != Type.INT && result.getSort() != Type.BOOLEAN)
                || hookResult.getSort() != Type.INT) {
                throw new IllegalArgumentException("Invalid integer hook result for "
                    + id + ": " + mappedTarget + " <- " + hookDescriptor);
            }
        } else if ((result.getSort() != Type.OBJECT && result.getSort() != Type.ARRAY)
                   || !result.equals(hookResult)) {
            throw new IllegalArgumentException("Invalid reference hook result for "
                + id + ": " + mappedTarget + " <- " + hookDescriptor);
        }

        Type[] targetArguments = targetType.getArgumentTypes();
        Type[] hookArguments = hookType.getArgumentTypes();
        String receiver = fieldName == null
            ? "L" + REMAPPER.mapType(targetOwner) + ";"
            : REMAPPER.mapDesc(fieldDescriptor);
        if (hookArguments.length != targetArguments.length + 1
            || !receiver.equals(hookArguments[0].getDescriptor())) {
            throw new IllegalArgumentException("Invalid hook receiver/argument count for "
                + id + ": " + hookDescriptor);
        }
        for (int i = 0; i < targetArguments.length; i++) {
            if (!targetArguments[i].equals(hookArguments[i + 1])) {
                throw new IllegalArgumentException("Hook argument " + i
                    + " does not match target method for " + id);
            }
        }

        InsnList code = new InsnList();
        code.add(new VarInsnNode(Opcodes.ALOAD, 0));
        if (fieldName != null) {
            code.add(new org.objectweb.asm.tree.FieldInsnNode(Opcodes.GETFIELD,
                targetOwner, fieldName, fieldDescriptor));
        }
        appendArguments(code, target.desc);
        code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, hookOwner, hookName,
            hookDescriptor, false));

        LabelNode vanilla = new LabelNode();
        if (kind == ValueKind.INT) {
            code.add(new InsnNode(Opcodes.DUP));
            code.add(new InsnNode(Opcodes.ICONST_M1));
            code.add(new JumpInsnNode(Opcodes.IF_ICMPEQ, vanilla));
            code.add(new InsnNode(Opcodes.IRETURN));
            code.add(vanilla);
            code.add(new FrameNode(Opcodes.F_SAME1, 0, null, 1,
                new Object[] { Integer.valueOf(Opcodes.INTEGER) }));
            code.add(new InsnNode(Opcodes.POP));
        } else {
            code.add(new InsnNode(Opcodes.DUP));
            code.add(new JumpInsnNode(Opcodes.IFNULL, vanilla));
            code.add(new InsnNode(Opcodes.ARETURN));
            code.add(vanilla);
            String frameType = result.getSort() == Type.ARRAY
                ? result.getDescriptor() : result.getInternalName();
            code.add(new FrameNode(Opcodes.F_SAME1, 0, null, 1,
                new Object[] { frameType }));
            code.add(new InsnNode(Opcodes.POP));
        }
        target.instructions.insert(code);
    }

    private static void appendArguments(InsnList code, String descriptor) {
        int local = 1;
        for (Type argument : Type.getArgumentTypes(descriptor)) {
            code.add(new VarInsnNode(argument.getOpcode(Opcodes.ILOAD), local));
            local += argument.getSize();
        }
    }

    private static String prepend(String receiver, String targetDescriptor, String result) {
        int close = targetDescriptor.indexOf(')');
        if (close < 0) throw new IllegalArgumentException("Invalid method descriptor");
        return "(" + receiver + targetDescriptor.substring(1, close + 1) + result;
    }
}
