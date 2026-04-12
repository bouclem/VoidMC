package com.voidmc.api.event.player;

import com.voidmc.api.player.VoidPlayer;

/**
 * Fired when a player joins the server.
 */
public class PlayerJoinEvent extends PlayerEvent {

    private String joinMessage;

    public PlayerJoinEvent(VoidPlayer player, String joinMessage) {
        super(player);
        this.joinMessage = joinMessage;
    }

    public String getJoinMessage() { return joinMessage; }

    public void setJoinMessage(String joinMessage) { this.joinMessage = joinMessage; }
}
