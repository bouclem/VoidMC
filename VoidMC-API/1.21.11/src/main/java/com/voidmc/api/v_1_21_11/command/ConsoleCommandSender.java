package com.voidmc.api.v_1_21_11.command;

import com.voidmc.api.command.CommandSender;

/**
 * Represents the server console as a {@link CommandSender}.
 *
 * <p>Prints messages straight to {@code System.out} (with ANSI colour codes
 * stripped, since the vanilla console does not render them). Always returns
 * {@code true} from {@link #isOp()} — the console is implicitly an operator.
 */
public final class ConsoleCommandSender implements CommandSender {

    /** Strips Minecraft section-sign colour codes (e.g. {@code §c}). */
    private static String stripColours(String message) {
        if (message == null) return "";
        // Minecraft formatting codes are §X where X is a single character.
        return message.replaceAll("\u00A7.", "");
    }

    @Override
    public String getName() {
        return "CONSOLE";
    }

    @Override
    public void sendMessage(String message) {
        System.out.println(stripColours(message));
    }

    @Override
    public boolean isOp() {
        return true;
    }
}
