package com.voidmc.api.event.chat;

import com.voidmc.api.event.Cancellable;
import com.voidmc.api.event.player.PlayerEvent;
import com.voidmc.api.player.VoidPlayer;

/**
 * Fired when a player sends a chat message. Cancellable.
 */
public class ChatEvent extends PlayerEvent implements Cancellable {

    private String message;
    private boolean cancelled;

    public ChatEvent(VoidPlayer player, String message) {
        super(player);
        this.message = message;
    }

    public String getMessage() { return message; }

    public void setMessage(String message) { this.message = message; }

    @Override
    public boolean isCancelled() { return cancelled; }

    @Override
    public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
}
