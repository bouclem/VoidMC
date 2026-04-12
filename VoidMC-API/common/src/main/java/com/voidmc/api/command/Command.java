package com.voidmc.api.command;

/**
 * Interface for mod-registered commands.
 *
 * <pre>
 * CommandRegistry.get().register("hello", (sender, args) -> {
 *     sender.sendMessage("Hello from VoidMC!");
 *     return true;
 * });
 * </pre>
 */
@FunctionalInterface
public interface Command {

    /**
     * Executes the command.
     *
     * @param sender who executed the command
     * @param args   arguments after the command name
     * @return true if the command was handled successfully
     */
    boolean execute(CommandSender sender, String[] args);
}
