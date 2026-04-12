package com.voidmc.api.event.player;

import com.voidmc.api.player.VoidPlayer;

/**
 * Fired when a player leaves the server.
 */
public class PlayerQuitEvent extends PlayerEvent {

    private String quitMessage;

    public PlayerQuitEvent(VoidPlayer player, String quitMessage) {
        super(player);
        this.quitMessage = quitMessage;
    }

    public String getQuitMessage() { return quitMessage; }

    public void setQuitMessage(String quitMessage) { this.quitMessage = quitMessage; }
}
