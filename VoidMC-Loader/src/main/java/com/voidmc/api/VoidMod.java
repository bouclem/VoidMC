package com.voidmc.api;

/**
 * Base interface for all VoidMC mods.
 * Implement this in your mod's main class.
 */
public interface VoidMod {

    /** Called when the mod is loaded by VoidMC. */
    void onEnable();

    /** Returns the mod name. */
    String getName();
}
