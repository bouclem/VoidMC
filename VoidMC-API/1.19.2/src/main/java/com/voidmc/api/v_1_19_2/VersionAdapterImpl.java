package com.voidmc.api.v_1_19_2;

import com.voidmc.api.VersionAdapter;
import com.voidmc.util.VoidLogger;

import java.lang.instrument.Instrumentation;

/**
 * Skeleton adapter for Minecraft 1.19.2.
 *
 * <p>Not yet implemented. The pilot adapter is {@code 1.21.11}; once that
 * pattern is validated, this module will follow it.
 */
public final class VersionAdapterImpl implements VersionAdapter {

    private static final VoidLogger LOGGER = new VoidLogger("VoidMC/Adapter/1.19.2");

    @Override
    public String getMinecraftVersion() {
        return "1.19.2";
    }

    @Override
    public void init(Instrumentation instrumentation) {
        LOGGER.warn("Adapter for 1.19.2 is not yet implemented — events, commands and scheduler will not fire on this version.");
    }
}
