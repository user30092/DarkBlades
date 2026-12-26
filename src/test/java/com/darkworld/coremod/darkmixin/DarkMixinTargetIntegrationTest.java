package com.darkworld.coremod.darkmixin;

import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Runs every production transformer against actual Minecraft 1.12.2 bytecode.
 * Also verifies every injected static hook call against TallWorldHooks' real
 * mapped method descriptor before any game class is launched.
 */
public class DarkMixinTargetIntegrationTest {
    private static final String HOOK_OWNER = "com/darkworld/coremod/TallWorldHooks";

    @Test
    public void allSixTallWorldTargetsAreTransformedAndHookCallsLink() throws Exception {
        byte[] hooksBytes = readResource(HOOK_OWNER + ".class");
        ClassNode hooks = readClass(hooksBytes);

        assertTransformed(new DarkWorldHeightTransformer(),
            "net.minecraft.world.World", hooks);
        assertTransformed(new DarkChunkTransformer(),
            "net.minecraft.world.chunk.Chunk", hooks);
        assertTransformed(new DarkChunkCacheTransformer(),
            "net.minecraft.world.ChunkCache", hooks);
        assertTransformed(new DarkWorldServerTransformer(),
            "net.minecraft.world.WorldServer", hooks);
        assertTransformed(new DarkViewFrustumTransformer(),
            "net.minecraft.client.renderer.ViewFrustum", hooks);
        assertTransformed(new DarkRenderGlobalTransformer(),
            "net.minecraft.client.renderer.RenderGlobal", hooks);
    }

    private static void assertTransformed(DarkClassTransformer transformer,
                                          String className, ClassNode hooks) throws Exception {
        String resource = className.replace('.', '/') + ".class";
        byte[] original = readResource(resource);
        byte[] transformed = transformer.transform(className, className, original);
        assertNotNull("Transformer returned null for " + className, transformed);
        assertTrue("Transformer did not rewrite " + className,
            transformed != original && transformed.length > 0);

        ClassNode node = readClass(transformed);
        assertTrue("Unexpected transformed owner for " + className,
            className.replace('.', '/').equals(node.name));
        assertHookCallsLink(node, hooks, className);
        if ("net.minecraft.world.World".equals(className)) {
            assertTargetMethodCallsHook(node, "isOutsideBuildHeight",
                "(Lnet/minecraft/util/math/BlockPos;)Z", "isOutsideBuildHeight", className);
            assertTargetMethodCallsHook(node, "setBlockState",
                "(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z",
                "traceWorldSetBlockState", className);
        } else if ("net.minecraft.world.chunk.Chunk".equals(className)) {
            assertTargetMethodCallsHook(node, "setBlockState",
                "(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)Lnet/minecraft/block/state/IBlockState;",
                "setBlockState", className);
        }
    }

    private static void assertTargetMethodCallsHook(ClassNode target, String methodName,
                                                    String descriptor, String hookName,
                                                    String targetName) {
        MethodNode selected = null;
        for (MethodNode method : target.methods) {
            if (methodName.equals(method.name) && descriptor.equals(method.desc)) {
                if (selected != null) {
                    throw new AssertionError("Duplicate target method " + targetName + "." + methodName);
                }
                selected = method;
            }
        }
        assertNotNull("Missing critical target method " + targetName + "." + methodName, selected);
        for (AbstractInsnNode instruction = selected.instructions.getFirst();
             instruction != null; instruction = instruction.getNext()) {
            if (instruction instanceof MethodInsnNode) {
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (call.getOpcode() == org.objectweb.asm.Opcodes.INVOKESTATIC
                    && HOOK_OWNER.equals(call.owner) && hookName.equals(call.name)) {
                    return;
                }
            }
        }
        throw new AssertionError("Critical placement hook not injected: "
            + targetName + "." + methodName + " -> " + hookName);
    }

    private static void assertHookCallsLink(ClassNode target, ClassNode hooks,
                                            String targetName) {
        Set<String> hookSignatures = new HashSet<String>();
        for (MethodNode method : hooks.methods) {
            hookSignatures.add(method.name + method.desc);
            hookSignatures.add(method.name
                + FMLDeobfuscatingRemapper.INSTANCE.mapMethodDesc(method.desc));
        }

        for (MethodNode method : target.methods) {
            for (AbstractInsnNode instruction = method.instructions.getFirst();
                 instruction != null; instruction = instruction.getNext()) {
                if (!(instruction instanceof MethodInsnNode)) continue;
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (call.getOpcode() != org.objectweb.asm.Opcodes.INVOKESTATIC
                    || !HOOK_OWNER.equals(call.owner)) continue;
                String signature = call.name + call.desc;
                assertTrue("Injected hook does not exist: " + targetName + "."
                    + method.name + " -> " + signature, hookSignatures.contains(signature));
            }
        }
    }

    private static ClassNode readClass(byte[] bytes) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        return node;
    }

    private static byte[] readResource(String resource) throws Exception {
        InputStream input = DarkMixinTargetIntegrationTest.class
            .getClassLoader().getResourceAsStream(resource);
        if (input == null) {
            throw new AssertionError("Required class is missing from test classpath: " + resource);
        }
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            return output.toByteArray();
        } finally {
            input.close();
        }
    }
}
