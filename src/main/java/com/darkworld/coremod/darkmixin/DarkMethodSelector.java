package com.darkworld.coremod.darkmixin;

import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.ArrayList;
import java.util.List;

/** Exact descriptor-based method selection with explicit MCP/SRG name aliases. */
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

    public static List<MethodNode> find(ClassNode owner, String[] acceptedNames,
                                        String descriptor) {
        List<MethodNode> matches = new ArrayList<MethodNode>();
        for (MethodNode method : owner.methods) {
            if (descriptor != null && !descriptor.equals(method.desc)) continue;
            for (String acceptedName : acceptedNames) {
                if (acceptedName.equals(method.name)) {
                    matches.add(method);
                    break;
                }
            }
        }
        return matches;
    }
}
