package com.darkworld.coremod.darkmixin;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;

/**
 * Base class for ASM-tree based DarkMixin patches. Forge 1.12.2 supplies ASM
 * through its LaunchWrapper runtime; no newer ModLauncher APIs are used.
 */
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

        ClassNode node = new ClassNode();
        new ClassReader(basicClass).accept(node, 0);
        if (!targetClass.replace('.', '/').equals(node.name)) {
            throw new IllegalStateException("DarkMixin target mismatch: expected "
                + targetClass + " but received " + node.name);
        }

        if (!transformClass(node)) return basicClass;
        ClassWriter writer = new ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }

    private boolean matches(String name, String transformedName) {
        return targetClass.equals(transformedName)
            || targetClass.equals(name)
            || targetClass.replace('.', '/').equals(name);
    }

    /**
     * @return true only when at least one instruction or class structure changed.
     */
    protected abstract boolean transformClass(ClassNode node);
}
