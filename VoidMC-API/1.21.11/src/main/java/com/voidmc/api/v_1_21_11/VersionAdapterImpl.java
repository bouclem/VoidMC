package com.voidmc.api.v_1_21_11;

import com.voidmc.api.VersionAdapter;
import com.voidmc.api.VoidTransformer;
import com.voidmc.api.scheduler.Scheduler;
import com.voidmc.api.v_1_21_11.transform.V_1_21_11_Transformer;
import com.voidmc.util.VoidLogger;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;

/**
 * Pilot {@link VersionAdapter} for Minecraft 1.21.11.
 *
 * <p>On {@link #init(Instrumentation)} this adapter registers a JVM
 * {@link ClassFileTransformer} that delegates to the per-version
 * {@link V_1_21_11_Transformer}. The adapter does not depend on
 * {@code com.voidmc.loader} — it talks to the Instrumentation API directly,
 * which keeps API modules cleanly above the loader in the dependency graph.
 *
 * <p>This is the reference implementation: every other adapter (for older
 * versions and for 26.1.2) follows the same shape, with version-specific
 * symbol names plugged into the transformer.
 */
public final class VersionAdapterImpl implements VersionAdapter {

    private static final VoidLogger LOGGER = new VoidLogger("VoidMC/Adapter/1.21.11");

    /** Kept around so {@link #shutdown()} can remove it from the JVM. */
    private InstrumentationBridge installedBridge;

    @Override
    public String getMinecraftVersion() {
        return "1.21.11";
    }

    @Override
    public void init(Instrumentation instrumentation) {
        if (instrumentation == null) {
            LOGGER.error("init() called with a null Instrumentation — adapter cannot register hooks.");
            return;
        }

        InstrumentationBridge bridge = new InstrumentationBridge(new V_1_21_11_Transformer());
        instrumentation.addTransformer(bridge, /* canRetransform = */ true);
        this.installedBridge = bridge;

        LOGGER.info("1.21.11 adapter ready — bytecode hooks armed.");
    }

    @Override
    public void shutdown() {
        // Per JVM contract we cannot fully unregister a ClassFileTransformer
        // mid-run, but we can flip a flag so it stops mutating bytes. That is
        // belt-and-braces — the JVM is shutting down anyway.
        if (installedBridge != null) {
            installedBridge.disabled = true;
            installedBridge = null;
        }
        Scheduler.get().cancelAll();
        LOGGER.info("1.21.11 adapter shut down.");
    }

    /**
     * Tiny shim that adapts a {@link VoidTransformer} to the JVM's
     * {@link ClassFileTransformer} contract. Kept inside the adapter on
     * purpose — this is the only place the two interfaces meet on the API
     * side.
     */
    private static final class InstrumentationBridge implements ClassFileTransformer {

        private final VoidTransformer delegate;
        volatile boolean disabled;

        InstrumentationBridge(VoidTransformer delegate) {
            this.delegate = delegate;
        }

        @Override
        public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
                                ProtectionDomain protectionDomain, byte[] classfileBuffer)
                throws IllegalClassFormatException {
            if (disabled || className == null) {
                return null;
            }
            try {
                return delegate.transform(className, classfileBuffer);
            } catch (Throwable t) {
                LOGGER.error("Transformer threw on " + className, t);
                return null;
            }
        }
    }
}
