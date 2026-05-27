package com.voidmc.api.v_1_21_11.hook;

import com.voidmc.api.command.CommandRegistry;
import com.voidmc.api.command.CommandSender;
import com.voidmc.api.event.EventBus;
import com.voidmc.api.event.chat.ChatEvent;
import com.voidmc.api.event.player.PlayerJoinEvent;
import com.voidmc.api.event.player.PlayerQuitEvent;
import com.voidmc.api.event.server.ServerTickEvent;
import com.voidmc.api.player.VoidPlayer;
import com.voidmc.api.scheduler.Scheduler;
import com.voidmc.api.v_1_21_11.command.ConsoleCommandSender;
import com.voidmc.api.v_1_21_11.command.PlayerCommandSender;
import com.voidmc.api.v_1_21_11.player.VoidPlayerImpl;
import com.voidmc.util.VoidLogger;

/**
 * Static entry points called by bytecode that the
 * {@link com.voidmc.api.v_1_21_11.transform.V_1_21_11_Transformer} injects
 * into Minecraft classes.
 *
 * <p>Every method is {@code public static} on purpose: that lets the
 * transformer emit a single {@code INVOKESTATIC} instruction with a stable
 * signature, which is much easier to reason about than instance dispatch.
 *
 * <p>None of these methods is allowed to throw — a thrown exception here
 * would unwind through Minecraft's own code paths. Any failure is logged and
 * swallowed so the game keeps running even if VoidMC misbehaves.
 */
public final class EventHooks {

    private static final VoidLogger LOGGER = new VoidLogger("VoidMC/Hooks/1.21.11");

    private EventHooks() {
        // utility class
    }

    // -- player lifecycle ---------------------------------------------------

    /**
     * Fires {@link PlayerJoinEvent}.
     *
     * @param nmsPlayer the {@code ServerPlayer} instance the server just placed
     */
    public static void onPlayerJoin(Object nmsPlayer) {
        if (nmsPlayer == null) return;
        try {
            VoidPlayer p = new VoidPlayerImpl(nmsPlayer);
            EventBus.get().fire(new PlayerJoinEvent(p, ""));
        } catch (Throwable t) {
            LOGGER.error("onPlayerJoin hook failed", t);
        }
    }

    /**
     * Fires {@link PlayerQuitEvent}.
     */
    public static void onPlayerQuit(Object nmsPlayer) {
        if (nmsPlayer == null) return;
        try {
            VoidPlayer p = new VoidPlayerImpl(nmsPlayer);
            EventBus.get().fire(new PlayerQuitEvent(p, ""));
        } catch (Throwable t) {
            LOGGER.error("onPlayerQuit hook failed", t);
        }
    }

    // -- chat ---------------------------------------------------------------

    /**
     * Fires {@link ChatEvent}. Returns the (possibly rewritten) message, or
     * {@code null} when the event was cancelled — in which case the injected
     * code at the call site must skip the original chat broadcast.
     */
    public static String onChat(Object nmsPlayer, String message) {
        if (nmsPlayer == null || message == null) return message;
        try {
            VoidPlayer p = new VoidPlayerImpl(nmsPlayer);
            ChatEvent ev = EventBus.get().fire(new ChatEvent(p, message));
            return ev.isCancelled() ? null : ev.getMessage();
        } catch (Throwable t) {
            LOGGER.error("onChat hook failed", t);
            return message; // pass through on error
        }
    }

    // -- server tick --------------------------------------------------------

    /** Per-tick state. {@code long} so it doesn't overflow within any sane uptime. */
    private static long tickCount;

    /**
     * Drives {@link Scheduler#tick()} and fires {@link ServerTickEvent}.
     * Called once per server tick from the injected hook in
     * {@code MinecraftServer#tickServer}.
     */
    public static void onServerTick() {
        try {
            Scheduler.get().tick();
            EventBus.get().fire(new ServerTickEvent(tickCount++));
        } catch (Throwable t) {
            LOGGER.error("onServerTick hook failed", t);
        }
    }

    // -- commands -----------------------------------------------------------

    /**
     * Routes a player-issued chat message that begins with {@code /} through
     * {@link CommandRegistry}.
     *
     * @return {@code true} if VoidMC handled the command and the original
     *         vanilla command path should be skipped; {@code false} otherwise.
     */
    public static boolean onPlayerCommand(Object nmsPlayer, String fullCommand) {
        if (nmsPlayer == null || fullCommand == null) return false;
        try {
            String trimmed = fullCommand.startsWith("/") ? fullCommand.substring(1) : fullCommand;
            String[] parts = trimmed.split(" ");
            if (parts.length == 0 || parts[0].isEmpty()) return false;

            String name = parts[0];
            if (!CommandRegistry.get().isRegistered(name)) return false;

            String[] args = new String[parts.length - 1];
            System.arraycopy(parts, 1, args, 0, args.length);

            CommandSender sender = new PlayerCommandSender(new VoidPlayerImpl(nmsPlayer));
            return CommandRegistry.get().dispatch(sender, name, args);
        } catch (Throwable t) {
            LOGGER.error("onPlayerCommand hook failed", t);
            return false;
        }
    }

    /**
     * Routes a console-issued command line through {@link CommandRegistry}.
     *
     * @return {@code true} if VoidMC handled the command and the original
     *         vanilla command path should be skipped; {@code false} otherwise.
     */
    public static boolean onConsoleCommand(String fullCommand) {
        if (fullCommand == null) return false;
        try {
            String[] parts = fullCommand.split(" ");
            if (parts.length == 0 || parts[0].isEmpty()) return false;

            String name = parts[0];
            if (!CommandRegistry.get().isRegistered(name)) return false;

            String[] args = new String[parts.length - 1];
            System.arraycopy(parts, 1, args, 0, args.length);

            return CommandRegistry.get().dispatch(new ConsoleCommandSender(), name, args);
        } catch (Throwable t) {
            LOGGER.error("onConsoleCommand hook failed", t);
            return false;
        }
    }
}
