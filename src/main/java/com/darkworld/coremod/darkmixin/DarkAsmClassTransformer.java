package com.darkworld.coremod.darkmixin;

import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;

/** Base class for explicit ASM-tree patches on Forge 1.12.2 LaunchWrapper. */
public abstract class DarkAsmClassTransformer implements DarkClassTransformer {
    private final String targetClass;

    protected DarkAsmClassTransformer(String targetClass) {
        if (targetClass == null || targetClass.length() == 0) {
            throw new IllegalArgumentException("Target class is required");
        }
        this.targetClass = targetClass;
    }

    @Override
    public final byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null || !matches(name, transformedName)) return basicClass;
        try {
            ClassNode node = new ClassNode();
            new ClassReader(basicClass).accept(node, 0);
            String mappedNodeName = FMLDeobfuscatingRemapper.INSTANCE.mapType(node.name);
            if (!targetClass.replace('.', '/').equals(mappedNodeName)) {
                throw new IllegalStateException("Target identity mismatch: expected "
                    + targetClass + ", bytecode is " + node.name + " (mapped " + mappedNodeName + ")");
            }
            if (!transformClass(node)) return basicClass;
            ClassWriter writer = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(writer);
            return writer.toByteArray();
        } catch (RuntimeException exception) {
            throw new IllegalStateException("DarkMixin failed transforming " + targetClass
                + " (name=" + name + ", transformedName=" + transformedName + ")", exception);
        }
    }

    private boolean matches(String name, String transformedName) {
        return targetClass.equals(transformedName)
            || targetClass.replace('.', '/').equals(transformedName)
            || targetClass.equals(name)
            || targetClass.replace('.', '/').equals(name);
    }

    protected abstract boolean transformClass(ClassNode node);
}
