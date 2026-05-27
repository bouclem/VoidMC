package com.voidmc.api;

import java.lang.instrument.Instrumentation;

/**
 * Per-version bridge between VoidMC's common API and Minecraft internals.
 *
 * <p>Each supported Minecraft version ships an implementation of this interface.
 * The loader detects the running Minecraft version, locates the matching adapter
 * via {@link java.util.ServiceLoader}, and calls {@link #init(Instrumentation)}
 * before any Minecraft class is loaded.
 *
 * <p>Adapters typically:
 * <ul>
 *   <li>register one or more {@link VoidTransformer} instances with the loader's
 *       transformation pipeline so they inject hook calls into Minecraft classes;</li>
 *   <li>resolve reflective handles to per-version Minecraft methods used by the
 *       adapter's {@code VoidPlayer} / {@code CommandSender} wrappers;</li>
 *   <li>release any held resources in {@link #shutdown()}.</li>
 * </ul>
 *
 * <p>Implementations must have a public no-arg constructor (required by
 * {@link java.util.ServiceLoader}). They are registered through a service
 * descriptor file at {@code META-INF/services/com.voidmc.api.VersionAdapter}.
 */
public interface VersionAdapter {

    /**
     * Returns the Minecraft version this adapter targets, exactly as it appears
     * in the launcher (e.g. {@code "1.21.11"}, {@code "26.1.2"}, {@code "b1.7.3"}).
     *
     * <p>The loader uses this string to match the running game against the right
     * adapter, so it must be stable and equal to Minecraft's own version id.
     */
    String getMinecraftVersion();

    /**
     * Initializes the adapter. Called by the loader once, before any Minecraft
     * class is loaded.
     *
     * @param instrumentation the JVM Instrumentation instance handed to the agent
     * @throws Exception if the adapter cannot initialize (the loader will log
     *                   the failure and continue without VoidMC features)
     */
    void init(Instrumentation instrumentation) throws Exception;

    /**
     * Releases any resources held by the adapter. Called by the loader's
     * shutdown hook in reverse load order.
     *
     * <p>Default is a no-op so simple adapters do not need to override this.
     */
    default void shutdown() {
        // no-op by default
    }
}
