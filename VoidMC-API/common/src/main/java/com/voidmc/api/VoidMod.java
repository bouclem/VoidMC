package com.voidmc.api;

/**
 * Base interface for all VoidMC mods.
 * Implement this in your mod's main class.
 */
public interface VoidMod {

    /**
     * Called early during mod loading, before any mod is enabled.
     * Use for registering events, commands, and other setup that
     * other mods might depend on.
     */
    default void onLoad() {}

    /** Called when the mod is enabled by VoidMC. */
    void onEnable();

    /**
     * Called when the mod is being disabled (server shutdown, reload, etc.).
     * Use for cleanup.
     */
    default void onDisable() {}

    /** Returns the mod name. */
    String getName();
}
