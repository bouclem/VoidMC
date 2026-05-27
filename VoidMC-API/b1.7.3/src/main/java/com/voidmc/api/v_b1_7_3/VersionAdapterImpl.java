package com.voidmc.api.v_b1_7_3;

import com.voidmc.api.VersionAdapter;
import com.voidmc.util.VoidLogger;

import java.lang.instrument.Instrumentation;

/**
 * Skeleton adapter for Minecraft Beta 1.7.3.
 *
 * <p>Not yet implemented. The pilot adapter is {@code 1.21.11}; once that
 * pattern is validated, this module will follow it. Beta 1.7.3 has no official
 * Mojang mappings, so the implementation will rely on shape-based reflection
 * (matching by descriptor signature) rather than copying community symbol
 * tables.
 */
public final class VersionAdapterImpl implements VersionAdapter {

    private static final VoidLogger LOGGER = new VoidLogger("VoidMC/Adapter/b1.7.3");

    @Override
    public String getMinecraftVersion() {
        return "b1.7.3";
    }

    @Override
    public void init(Instrumentation instrumentation) {
        LOGGER.warn("Adapter for b1.7.3 is not yet implemented — events, commands and scheduler will not fire on this version.");
    }
}
