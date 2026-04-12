package com.voidmc.api.event;

/**
 * Determines the order in which event handlers are called.
 * LOWEST runs first, MONITOR runs last (observe only, don't modify).
 */
public enum EventPriority {

    LOWEST,
    LOW,
    NORMAL,
    HIGH,
    HIGHEST,
    /** For read-only monitoring. Do not modify the event here. */
    MONITOR
}
