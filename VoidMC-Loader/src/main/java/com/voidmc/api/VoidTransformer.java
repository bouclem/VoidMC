package com.voidmc.api;

/**
 * Interface for bytecode transformers.
 * Implement this to modify class bytecode at load time.
 *
 * <p>Register your transformer in {@code voidmc.mod.json}:
 * <pre>
 * {
 *   "transformers": ["com.example.MyTransformer"]
 * }
 * </pre>
 */
public interface VoidTransformer {

    /**
     * Called when a class is being loaded or retransformed.
     *
     * @param className    the internal name of the class (e.g. "net/minecraft/server/MinecraftServer")
     * @param classBytes   the original bytecode
     * @return modified bytecode, or {@code null} to leave the class unchanged
     */
    byte[] transform(String className, byte[] classBytes);
}
