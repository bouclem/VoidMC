package com.voidmc.api.player;

import java.util.UUID;

/**
 * Version-agnostic player interface.
 * Version adapters implement this to wrap the actual Minecraft player object.
 * Mod developers code against this — it works the same on b1.7.3 and 1.21.11.
 */
public interface VoidPlayer {

    /** Player's username. */
    String getName();

    /** Player's UUID. */
    UUID getUUID();

    /** Sends a text message to the player. */
    void sendMessage(String message);

    /** Returns true if the player is an operator. */
    boolean isOp();

    /** Kicks the player with a reason. */
    void kick(String reason);

    /**
     * Returns the underlying Minecraft player object.
     * Use with caution — this is version-specific and breaks portability.
     */
    Object getHandle();
}
