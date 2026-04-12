package com.voidmc.api.event.player;

import com.voidmc.api.event.Event;
import com.voidmc.api.player.VoidPlayer;

/**
 * Base class for all player-related events.
 */
public abstract class PlayerEvent extends Event {

    private final VoidPlayer player;

    protected PlayerEvent(VoidPlayer player) {
        this.player = player;
    }

    public VoidPlayer getPlayer() {
        return player;
    }
}
