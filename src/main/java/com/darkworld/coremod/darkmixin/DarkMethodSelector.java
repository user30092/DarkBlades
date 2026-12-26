package com.darkworld.coremod.darkmixin;
import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import java.util.ArrayList;
import java.util.List;

/** Exact method lookup across development MCP and production SRG/Notch names. */
public final class DarkMethodSelector {
    private static final FMLDeobfuscatingRemapper REMAPPER = FMLDeobfuscatingRemapper.INSTANCE;
    private DarkMethodSelector() { }
    public static String mappedOwner(ClassNode owner) { return REMAPPER.mapType(owner.name); }
    public static String mappedDescriptor(String descriptor) { return REMAPPER.mapMethodDesc(descriptor); }

    public static MethodNode requireUniqueByDescriptor(ClassNode owner, String descriptor, String id) {
        List<MethodNode> matches = new ArrayList<MethodNode>();
        String mapped = REMAPPER.mapMethodDesc(descriptor);
        for (MethodNode method : owner.methods) {
            if (descriptor.equals(method.desc) || mapped.equals(REMAPPER.mapMethodDesc(method.desc))) {
                matches.add(method);
            }
        }
        return requireOne(owner, matches, id, descriptor);
    }

    public static MethodNode requireUnique(ClassNode owner, String[] names, String descriptor, String id) {
        List<MethodNode> matches = new ArrayList<MethodNode>();
        String mappedDescriptor = REMAPPER.mapMethodDesc(descriptor);
        for (MethodNode method : owner.methods) {
            if (!descriptor.equals(method.desc)
                && !mappedDescriptor.equals(REMAPPER.mapMethodDesc(method.desc))) continue;
            String mappedName = REMAPPER.mapMethodName(owner.name, method.name, method.desc);
            for (String name : names) {
                if (name.equals(method.name) || name.equals(mappedName)) { matches.add(method); break; }
            }
        }
        return requireOne(owner, matches, id, descriptor);
    }

    private static MethodNode requireOne(ClassNode owner, List<MethodNode> matches,
                                         String id, String descriptor) {
        if (matches.size() != 1) throw new IllegalStateException("DarkMixin expected exactly one method for "
            + id + " in " + owner.name + " with descriptor " + descriptor + ", found " + matches.size());
        return matches.get(0);
    }
}
