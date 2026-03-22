package com.voidmc.testmod;

import com.voidmc.api.VoidMod;

/**
 * A simple test mod for VoidMC.
 */
public class TestMod implements VoidMod {

    @Override
    public void onEnable() {
        System.out.println("[TestMod/INFO] Hello from VoidMC mod!");
    }

    @Override
    public String getName() {
        return "TestMod";
    }
}
