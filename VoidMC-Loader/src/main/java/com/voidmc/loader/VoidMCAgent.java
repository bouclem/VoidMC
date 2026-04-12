package com.voidmc.loader;

import java.lang.instrument.Instrumentation;

/**
 * VoidMC Java Agent entry point.
 * Injected via -javaagent before Minecraft's main class runs.
 */
public class VoidMCAgent {

    private static Instrumentation instrumentation;

    public static void premain(String agentArgs, Instrumentation inst) {
        instrumentation = inst;

        VoidLogger logger = new VoidLogger("VoidMC");
        logger.info("VoidMC loaded \uD83D\uDD25 (v" + ModLoader.LOADER_VERSION + ")");

        // Set up bytecode transformation pipeline
        TransformationService transformationService = new TransformationService();
        transformationService.register(inst);

        // Load mods from the mods/ directory
        ModLoader modLoader = new ModLoader(transformationService);
        modLoader.loadMods();
    }

    /**
     * Returns the Instrumentation instance, or null if the agent hasn't been loaded.
     */
    public static Instrumentation getInstrumentation() {
        return instrumentation;
    }
}
