package com.voidmc.loader;

import java.lang.instrument.Instrumentation;

/**
 * VoidMC Java Agent entry point.
 * Injected via -javaagent before Minecraft's main class runs.
 */
public class VoidMCAgent {

    public static void premain(String agentArgs, Instrumentation inst) {
        VoidLogger logger = new VoidLogger("VoidMC");
        logger.info("VoidMC loaded \uD83D\uDD25 (v" + ModLoader.LOADER_VERSION + ")");

        // Load mods from the mods/ directory
        ModLoader modLoader = new ModLoader();
        modLoader.loadMods();
    }
}
