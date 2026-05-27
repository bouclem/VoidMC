package com.voidmc.api.v_1_12_2;

import com.voidmc.api.VersionAdapter;
import com.voidmc.util.VoidLogger;

import java.lang.instrument.Instrumentation;

/**
 * Skeleton adapter for Minecraft 1.12.2.
 *
 * <p>Not yet implemented. The pilot adapter is {@code 1.21.11}; once that
 * pattern is validated, this module will follow it. 1.12.2 predates official
 * Mojang mappings (which started at snapshot 19w36a / 1.14.4), so the
 * implementation will use shape-based reflection.
 */
public final class VersionAdapterImpl implements VersionAdapter {

    private static final VoidLogger LOGGER = new VoidLogger("VoidMC/Adapter/1.12.2");

    @Override
    public String getMinecraftVersion() {
        return "1.12.2";
    }

    @Override
    public void init(Instrumentation instrumentation) {
        LOGGER.warn("Adapter for 1.12.2 is not yet implemented — events, commands and scheduler will not fire on this version.");
    }
}
