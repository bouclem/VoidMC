package com.voidmc.api.event.server;

import com.voidmc.api.event.Event;

/**
 * Fired once per server tick (approximately 20 times per second).
 */
public class ServerTickEvent extends Event {

    private final long tick;

    public ServerTickEvent(long tick) {
        this.tick = tick;
    }

    /** Returns the current tick number since server start. */
    public long getTick() {
        return tick;
    }
}
