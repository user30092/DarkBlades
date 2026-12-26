package com.darkworld.coremod.darkmixin;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;

public class DarkMixinRegistryTest {
    @Test
    public void appliesRegisteredTransformersInOrder() {
        final byte[] original = new byte[] { 1 };
        DarkMixinRegistry.register(new DarkClassTransformer() {
            @Override
            public byte[] transform(String name, String transformedName, byte[] input) {
                byte[] result = new byte[input.length + 1];
                System.arraycopy(input, 0, result, 0, input.length);
                result[result.length - 1] = 2;
                return result;
            }
        });
        DarkMixinRegistry.register(new DarkClassTransformer() {
            @Override
            public byte[] transform(String name, String transformedName, byte[] input) {
                byte[] result = new byte[input.length + 1];
                System.arraycopy(input, 0, result, 0, input.length);
                result[result.length - 1] = 3;
                return result;
            }
        });

        byte[] transformed = DarkMixinRegistry.transform("a", "example.Target", original);
        assertNotSame(original, transformed);
        assertArrayEquals(new byte[] { 1, 2, 3 }, transformed);
    }

    @Test
    public void nullInputIsIgnored() {
        org.junit.Assert.assertNull(DarkMixinRegistry.transform("a", "example.Target", null));
    }

    @Test
    public void auditCountsAppliedInjections() {
        DarkMixinAudit.expect("test.method", 2);
        DarkMixinAudit.applied("test.method");
        DarkMixinAudit.applied("test.method");
        DarkMixinAudit.verifyRequired();
        assertEquals(true, DarkMixinAudit.report().contains("2/2"));
    }
}
