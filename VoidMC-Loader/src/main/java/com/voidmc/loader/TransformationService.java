package com.voidmc.loader;

import com.voidmc.api.VoidTransformer;
import com.voidmc.util.VoidLogger;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Bridges the Java Instrumentation API with VoidMC's {@link VoidTransformer} interface.
 * Registers itself as a {@link ClassFileTransformer} and delegates to all mod-provided transformers.
 */
public class TransformationService implements ClassFileTransformer {

    private final VoidLogger logger = new VoidLogger("VoidMC/Transform");
    private final List<VoidTransformer> transformers = new CopyOnWriteArrayList<>();

    /**
     * Registers this service with the given Instrumentation instance.
     */
    public void register(Instrumentation inst) {
        inst.addTransformer(this, true);
        logger.info("Transformation service registered.");
    }

    /**
     * Adds a mod transformer to the pipeline.
     */
    public void addTransformer(VoidTransformer transformer) {
        transformers.add(transformer);
    }

    /**
     * Returns the number of registered transformers.
     */
    public int getTransformerCount() {
        return transformers.size();
    }

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
                            ProtectionDomain protectionDomain, byte[] classfileBuffer) {
        if (transformers.isEmpty()) {
            return null;
        }

        byte[] currentBytes = classfileBuffer;
        boolean modified = false;

        for (VoidTransformer t : transformers) {
            try {
                byte[] result = t.transform(className, currentBytes);
                if (result != null) {
                    currentBytes = result;
                    modified = true;
                }
            } catch (Exception e) {
                logger.error("Transformer " + t.getClass().getName() + " failed on " + className, e);
            }
        }

        return modified ? currentBytes : null;
    }
}
