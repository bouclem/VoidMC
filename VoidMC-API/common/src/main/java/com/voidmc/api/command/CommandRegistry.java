package com.voidmc.api.command;

import com.voidmc.util.VoidLogger;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central registry for mod commands.
 * Version adapters hook into this to intercept command execution
 * and route to registered handlers.
 */
public final class CommandRegistry {

    private static final CommandRegistry INSTANCE = new CommandRegistry();

    public static CommandRegistry get() { return INSTANCE; }

    private final VoidLogger logger = new VoidLogger("VoidMC/Commands");
    private final Map<String, Command> commands = new ConcurrentHashMap<>();

    private CommandRegistry() {}

    /** Registers a command. Name is case-insensitive. */
    public void register(String name, Command command) {
        String key = name.toLowerCase();
        if (commands.containsKey(key)) {
            logger.warn("Command '" + name + "' is already registered — overwriting.");
        }
        commands.put(key, command);
    }

    /** Unregisters a command by name. */
    public void unregister(String name) {
        commands.remove(name.toLowerCase());
    }

    /**
     * Dispatches a command. Called by version adapters.
     *
     * @return true if the command was found and executed, false if unknown
     */
    public boolean dispatch(CommandSender sender, String name, String[] args) {
        Command command = commands.get(name.toLowerCase());
        if (command == null) return false;

        try {
            return command.execute(sender, args);
        } catch (Exception e) {
            logger.error("Error executing command '" + name + "'", e);
            sender.sendMessage("§cInternal error executing command.");
            return true;
        }
    }

    /** Returns true if a command with this name is registered. */
    public boolean isRegistered(String name) {
        return commands.containsKey(name.toLowerCase());
    }

    /** Removes all registered commands. Called on shutdown. */
    public void unregisterAll() {
        commands.clear();
    }
}
