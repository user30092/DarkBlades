package com.darkworld.coremod.darkmixin;

/**
 * One deterministic bytecode transformation step.
 *
 * Implementations must only use APIs available in the Forge 1.12.2
 * LaunchWrapper/ASM environment and must return the original byte array when
 * the target class is not changed.
 */
public interface DarkClassTransformer {
    byte[] transform(String name, String transformedName, byte[] basicClass);
}
