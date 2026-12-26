package com.darkworld.coremod.darkmixin;

import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.ArrayList;
import java.util.List;

/** Exact descriptor-based method selection with MCP/SRG/Notch remapping. */
public final class DarkMethodSelector {
    private DarkMethodSelector() { }

    public static MethodNode requireUnique(ClassNode owner, String[] acceptedNames,
                                           String descriptor, String diagnosticId) {
        List<MethodNode> matches = find(owner, acceptedNames, descriptor);
        if (matches.size() != 1) {
            throw new IllegalStateException("DarkMixin expected exactly one method for "
                + diagnosticId + " in " + owner.name + " with descriptor " + descriptor
                + ", found " + matches.size());
        }
        return matches.get(0);
    }

    /**
     * Select by a full, deobfuscated JVM descriptor. This is useful when a
     * target class has a unique signature and avoids depending on MCP names
     * being present in a production runtime.
     */
    public static MethodNode requireUniqueByDescriptor(ClassNode owner, String descriptor,
                                                        String diagnosticId) {
        List<MethodNode> matches = new ArrayList<MethodNode>();
        for (MethodNode method : owner.methods) {
            String mapped = FMLDeobfuscatingRemapper.INSTANCE.mapMethodDesc(method.desc);
            if (descriptor.equals(method.desc) || descriptor.equals(mapped)) {
                matches.add(method);
            }
        }
        if (matches.size() != 1) {
            throw new IllegalStateException("DarkMixin expected exactly one descriptor match for "
                + diagnosticId + " in " + owner.name + " with descriptor " + descriptor
                + ", found " + matches.size());
        }
        return matches.get(0);
    }

    public static List<MethodNode> find(ClassNode owner, String[] acceptedNames,
                                        String descriptor) {
        List<MethodNode> matches = new ArrayList<MethodNode>();
        for (MethodNode method : owner.methods) {
            String mappedName = FMLDeobfuscatingRemapper.INSTANCE.mapMethodName(
                owner.name, method.name, method.desc);
            String mappedDescriptor = FMLDeobfuscatingRemapper.INSTANCE.mapMethodDesc(method.desc);
            if (descriptor != null && !descriptor.equals(method.desc)
                && !descriptor.equals(mappedDescriptor)) continue;
            for (String acceptedName : acceptedNames) {
                if (acceptedName.equals(method.name) || acceptedName.equals(mappedName)) {
                    matches.add(method);
                    break;
                }
            }
        }
        return matches;
    }
}
