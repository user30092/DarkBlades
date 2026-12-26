package com.darkworld.coremod.darkmixin;

import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Runs every production transformer against the actual Minecraft 1.12.2
 * classes on ForgeGradle's test classpath. This catches MCP/SRG descriptor drift
 * before the game is launched.
 */
public class DarkMixinTargetIntegrationTest {
    @Test
    public void allSixTallWorldTargetsAreTransformed() throws Exception {
        assertTransformed(new DarkWorldHeightTransformer(),
            "net.minecraft.world.World");
        assertTransformed(new DarkChunkTransformer(),
            "net.minecraft.world.chunk.Chunk");
        assertTransformed(new DarkChunkCacheTransformer(),
            "net.minecraft.world.ChunkCache");
        assertTransformed(new DarkWorldServerTransformer(),
            "net.minecraft.world.WorldServer");
        assertTransformed(new DarkViewFrustumTransformer(),
            "net.minecraft.client.renderer.ViewFrustum");
        assertTransformed(new DarkRenderGlobalTransformer(),
            "net.minecraft.client.renderer.RenderGlobal");
    }

    private static void assertTransformed(DarkClassTransformer transformer,
                                          String className) throws Exception {
        String resource = className.replace('.', '/') + ".class";
        byte[] original = readResource(resource);
        byte[] transformed = transformer.transform(className, className, original);
        assertNotNull("Transformer returned null for " + className, transformed);
        assertTrue("Transformer did not rewrite " + className,
            transformed != original && transformed.length > 0);

        // A second ASM parse catches malformed classfile structure after emission.
        ClassNode node = new ClassNode();
        new ClassReader(transformed).accept(node, 0);
        assertTrue("Unexpected transformed owner for " + className,
            className.replace('.', '/').equals(node.name));
    }

    private static byte[] readResource(String resource) throws Exception {
        InputStream input = DarkMixinTargetIntegrationTest.class
            .getClassLoader().getResourceAsStream(resource);
        if (input == null) {
            throw new AssertionError("Minecraft target class is missing from test classpath: "
                + resource);
        }
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            return output.toByteArray();
        } finally {
            input.close();
        }
    }
}
