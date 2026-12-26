package com.darkworld.coremod.darkmixin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Ordered registry for DarkMixin transformations.
 *
 * Registration is deliberately explicit: loading a class must never trigger
 * scanning of arbitrary mod packages or reflective discovery during the
 * LaunchWrapper bootstrap.
 */
public final class DarkMixinRegistry {
    private static final List<DarkClassTransformer> TRANSFORMERS =
        new ArrayList<DarkClassTransformer>();

    private DarkMixinRegistry() { }

    public static synchronized void register(DarkClassTransformer transformer) {
        if (transformer == null) {
            throw new IllegalArgumentException("DarkMixin transformer cannot be null");
        }
        if (!TRANSFORMERS.contains(transformer)) {
            TRANSFORMERS.add(transformer);
        }
    }

    public static synchronized List<DarkClassTransformer> snapshot() {
        return Collections.unmodifiableList(
            new ArrayList<DarkClassTransformer>(TRANSFORMERS));
    }

    public static byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null) return null;
        byte[] current = basicClass;
        for (DarkClassTransformer transformer : snapshot()) {
            byte[] next = transformer.transform(name, transformedName, current);
            if (next != null) current = next;
        }
        return current;
    }
}
