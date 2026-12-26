package com.darkworld.coremod.darkmixin;
import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import java.util.ArrayList;
import java.util.List;

public final class DarkFieldSelector {
    private static final FMLDeobfuscatingRemapper REMAPPER = FMLDeobfuscatingRemapper.INSTANCE;
    private DarkFieldSelector() { }
    public static FieldNode requireUnique(ClassNode owner, String[] names, String descriptor, String id) {
        List<FieldNode> matches = new ArrayList<FieldNode>();
        String mappedDescriptor = REMAPPER.mapDesc(descriptor);
        for (FieldNode field : owner.fields) {
            if (!descriptor.equals(field.desc) && !mappedDescriptor.equals(REMAPPER.mapDesc(field.desc))) continue;
            String mappedName = REMAPPER.mapFieldName(owner.name, field.name, field.desc);
            for (String name : names) {
                if (name.equals(field.name) || name.equals(mappedName)) { matches.add(field); break; }
            }
        }
        if (matches.size() != 1) throw new IllegalStateException("DarkMixin expected one field for "
            + id + " in " + owner.name + " with descriptor " + descriptor + ", found " + matches.size());
        return matches.get(0);
    }
}
