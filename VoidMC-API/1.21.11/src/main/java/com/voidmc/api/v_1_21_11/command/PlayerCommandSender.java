package com.voidmc.api.v_1_21_11.command;

import com.voidmc.api.command.CommandSender;
import com.voidmc.api.player.VoidPlayer;

import java.util.Objects;

/**
 * Adapts a {@link VoidPlayer} into a {@link CommandSender}.
 *
 * <p>This is a thin pass-through. The underlying reflective work
 * (sending messages, checking op status) lives on the {@code VoidPlayer}
 * implementation, so this class stays the same shape on every Minecraft
 * version.
 */
public final class PlayerCommandSender implements CommandSender {

    private final VoidPlayer player;

    public PlayerCommandSender(VoidPlayer player) {
        this.player = Objects.requireNonNull(player, "player");
    }

    @Override
    public String getName() {
        return player.getName();
    }

    @Override
    public void sendMessage(String message) {
        player.sendMessage(message);
    }

    @Override
    public boolean isOp() {
        return player.isOp();
    }

    /** Returns the wrapped player. */
    public VoidPlayer getPlayer() {
        return player;
    }
}
