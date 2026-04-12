package com.voidmc.api.event;

/**
 * Events implementing this interface can be cancelled by listeners.
 * A cancelled event will still be passed to remaining listeners,
 * but the action it represents will not occur.
 */
public interface Cancellable {

    boolean isCancelled();

    void setCancelled(boolean cancelled);
}
