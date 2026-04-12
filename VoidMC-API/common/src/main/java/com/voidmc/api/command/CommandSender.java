package com.voidmc.api.command;

/**
 * Represents something that can execute commands (player, console, etc.).
 */
public interface CommandSender {

    /** Returns the sender's name ("CONSOLE" for server console). */
    String getName();

    /** Sends a message to this sender. */
    void sendMessage(String message);

    /** Returns true if this sender has operator permissions. */
    boolean isOp();
}
