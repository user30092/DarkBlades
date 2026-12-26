package com.darkworld.coremod.darkmixin;
import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import java.util.ArrayList;
import java.util.List;

/** Exact, remapper-aware virtual invocation redirection. */
public final class DarkInvocationRedirect {
    private static final FMLDeobfuscatingRemapper REMAPPER = FMLDeobfuscatingRemapper.INSTANCE;
    private DarkInvocationRedirect() { }

    public static void redirectVirtualCall(MethodNode method, String[] owners, String[] names,
                                           String descriptor, String replacementOwner,
                                           String replacementName, String id) {
        List<MethodInsnNode> matches = new ArrayList<MethodInsnNode>();
        String mappedDescriptor = REMAPPER.mapMethodDesc(descriptor);
        for (AbstractInsnNode instruction = method.instructions.getFirst();
             instruction != null; instruction = instruction.getNext()) {
            if (!(instruction instanceof MethodInsnNode)) continue;
            MethodInsnNode call = (MethodInsnNode) instruction;
            int opcode = call.getOpcode();
            if (opcode != Opcodes.INVOKEVIRTUAL && opcode != Opcodes.INVOKEINTERFACE) continue;
            String mappedOwner = REMAPPER.mapType(call.owner);
            String mappedName = REMAPPER.mapMethodName(call.owner, call.name, call.desc);
            String mappedCallDescriptor = REMAPPER.mapMethodDesc(call.desc);
            boolean ownerMatch = false, nameMatch = false;
            for (String owner : owners) {
                if (owner.equals(call.owner) || owner.replace('.', '/').equals(mappedOwner)) ownerMatch = true;
            }
            for (String name : names) {
                if (name.equals(call.name) || name.equals(mappedName)) nameMatch = true;
            }
            if (ownerMatch && nameMatch
                && (descriptor.equals(call.desc) || mappedDescriptor.equals(mappedCallDescriptor))) {
                matches.add(call);
            }
        }
        if (matches.size() != 1) throw new IllegalStateException("DarkMixin expected one invocation for "
            + id + ", found " + matches.size());
        MethodInsnNode original = matches.get(0);
        String owner = REMAPPER.mapType(original.owner);
        String desc = REMAPPER.mapMethodDesc(original.desc);
        String replacementDescriptor = "(L" + owner + ";" + desc.substring(1);
        method.instructions.set(original, new MethodInsnNode(Opcodes.INVOKESTATIC,
            replacementOwner, replacementName, replacementDescriptor, false));
    }
}
