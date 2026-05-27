package com.voidmc.api.v_1_16_5;

import com.voidmc.api.VersionAdapter;
import com.voidmc.util.VoidLogger;

import java.lang.instrument.Instrumentation;

/**
 * Skeleton adapter for Minecraft 1.16.5.
 *
 * <p>Not yet implemented. The pilot adapter is {@code 1.21.11}; once that
 * pattern is validated, this module will follow it. 1.16.5 has official
 * Mojang mappings, so the implementation will resolve real names from those
 * mappings at build time.
 */
public final class VersionAdapterImpl implements VersionAdapter {

    private static final VoidLogger LOGGER = new VoidLogger("VoidMC/Adapter/1.16.5");

    @Override
    public String getMinecraftVersion() {
        return "1.16.5";
    }

    @Override
    public void init(Instrumentation instrumentation) {
        LOGGER.warn("Adapter for 1.16.5 is not yet implemented — events, commands and scheduler will not fire on this version.");
    }
}
