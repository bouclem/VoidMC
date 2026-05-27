package com.voidmc.api.v_26_1_2;

import com.voidmc.api.VersionAdapter;
import com.voidmc.util.VoidLogger;

import java.lang.instrument.Instrumentation;

/**
 * Skeleton adapter for Minecraft 26.1.2 (first release on the new {@code YY.D.H}
 * versioning scheme; first version shipped without obfuscation).
 *
 * <p>Not yet implemented. The pilot adapter is {@code 1.21.11}; once that
 * pattern is validated this module will follow it. 26.1.2 ships with real
 * names by default, so its adapter should be a near-trivial simplification
 * of the 1.21.x adapters.
 */
public final class VersionAdapterImpl implements VersionAdapter {

    private static final VoidLogger LOGGER = new VoidLogger("VoidMC/Adapter/26.1.2");

    @Override
    public String getMinecraftVersion() {
        return "26.1.2";
    }

    @Override
    public void init(Instrumentation instrumentation) {
        LOGGER.warn("Adapter for 26.1.2 is not yet implemented — events, commands and scheduler will not fire on this version.");
    }
}
