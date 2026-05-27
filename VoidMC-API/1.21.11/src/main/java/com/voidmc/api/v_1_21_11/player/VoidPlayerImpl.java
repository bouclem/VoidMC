package com.voidmc.api.v_1_21_11.player;

import com.voidmc.api.player.VoidPlayer;
import com.voidmc.util.VoidLogger;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.UUID;

/**
 * Reflective {@link VoidPlayer} implementation for Minecraft 1.21.11.
 *
 * <p>Wraps the NMS {@code net.minecraft.server.level.ServerPlayer} object
 * (referred to here as the "handle") and delegates every API call through
 * cached {@link MethodHandle}s. Reflection is resolved lazily on first use
 * and the resolved handles are kept in static caches per JVM, so the per-call
 * cost is roughly equivalent to a virtual method invocation.
 *
 * <p>The handle is typed as {@link Object} on purpose — the Minecraft jar is
 * not on the compile classpath, by design, to keep this module licence-clean
 * and version-isolated.
 */
public final class VoidPlayerImpl implements VoidPlayer {

    private static final VoidLogger LOGGER = new VoidLogger("VoidMC/Player/1.21.11");

    // Lazy, single-resolution caches. Volatile is enough — the methods we look
    // up are deterministic, so a benign double-resolution race is acceptable.
    private static volatile MethodHandle GET_NAME;
    private static volatile MethodHandle GET_UUID;
    private static volatile MethodHandle SEND_SYSTEM_MESSAGE;
    private static volatile MethodHandle DISCONNECT;
    private static volatile MethodHandle GET_SERVER;
    private static volatile MethodHandle GET_PLAYER_LIST;
    private static volatile MethodHandle IS_OP;
    private static volatile MethodHandle COMPONENT_LITERAL;

    private final Object handle;

    public VoidPlayerImpl(Object handle) {
        this.handle = Objects.requireNonNull(handle, "handle");
    }

    @Override
    public String getName() {
        try {
            // ServerPlayer extends Player extends LivingEntity extends Entity;
            // Entity#getName() returns a Component, but ServerPlayer overrides
            // getGameProfile() — we use the Entity#getScoreboardName() which
            // returns the raw String username.
            MethodHandle mh = GET_NAME;
            if (mh == null) {
                Method m = handle.getClass().getMethod("getScoreboardName");
                mh = MethodHandles.publicLookup().unreflect(m);
                GET_NAME = mh;
            }
            return (String) mh.invoke(handle);
        } catch (Throwable t) {
            LOGGER.error("getName() failed", t);
            return "<unknown>";
        }
    }

    @Override
    public UUID getUUID() {
        try {
            MethodHandle mh = GET_UUID;
            if (mh == null) {
                Method m = handle.getClass().getMethod("getUUID");
                mh = MethodHandles.publicLookup().unreflect(m);
                GET_UUID = mh;
            }
            return (UUID) mh.invoke(handle);
        } catch (Throwable t) {
            LOGGER.error("getUUID() failed", t);
            return new UUID(0L, 0L);
        }
    }

    @Override
    public void sendMessage(String message) {
        try {
            Object component = literalComponent(message);
            MethodHandle send = SEND_SYSTEM_MESSAGE;
            if (send == null) {
                Class<?> componentClass = Class.forName("net.minecraft.network.chat.Component");
                Method m = handle.getClass().getMethod("sendSystemMessage", componentClass);
                send = MethodHandles.publicLookup().unreflect(m);
                SEND_SYSTEM_MESSAGE = send;
            }
            send.invoke(handle, component);
        } catch (Throwable t) {
            LOGGER.error("sendMessage() failed", t);
        }
    }

    @Override
    public boolean isOp() {
        try {
            // ServerPlayer does not expose isOp directly. Resolve the server,
            // then the player list, then PlayerList#isOp(GameProfile).
            MethodHandle getServer = GET_SERVER;
            if (getServer == null) {
                Method m = handle.getClass().getMethod("getServer");
                getServer = MethodHandles.publicLookup().unreflect(m);
                GET_SERVER = getServer;
            }
            Object server = getServer.invoke(handle);
            if (server == null) return false;

            MethodHandle getPlayerList = GET_PLAYER_LIST;
            if (getPlayerList == null) {
                Method m = server.getClass().getMethod("getPlayerList");
                getPlayerList = MethodHandles.publicLookup().unreflect(m);
                GET_PLAYER_LIST = getPlayerList;
            }
            Object playerList = getPlayerList.invoke(server);
            if (playerList == null) return false;

            MethodHandle isOp = IS_OP;
            if (isOp == null) {
                Class<?> profileClass = Class.forName("com.mojang.authlib.GameProfile");
                Method m = playerList.getClass().getMethod("isOp", profileClass);
                isOp = MethodHandles.publicLookup().unreflect(m);
                IS_OP = isOp;
            }
            // ServerPlayer#getGameProfile() — inherited from Player.
            Method getProfile = handle.getClass().getMethod("getGameProfile");
            Object profile = getProfile.invoke(handle);

            return (boolean) isOp.invoke(playerList, profile);
        } catch (Throwable t) {
            LOGGER.error("isOp() failed", t);
            return false;
        }
    }

    @Override
    public void kick(String reason) {
        try {
            Object component = literalComponent(reason == null ? "Kicked" : reason);

            // ServerPlayer exposes its network listener through a public
            // `connection` field. We disconnect through it because that path
            // is consistent across 1.21.x — ServerPlayer#kick() varies in
            // signature between minor releases.
            Object connection = handle.getClass().getField("connection").get(handle);

            MethodHandle mh = DISCONNECT;
            if (mh == null) {
                Class<?> componentClass = Class.forName("net.minecraft.network.chat.Component");
                Method m = connection.getClass().getMethod("disconnect", componentClass);
                mh = MethodHandles.publicLookup().unreflect(m);
                DISCONNECT = mh;
            }
            mh.invoke(connection, component);
        } catch (Throwable t) {
            LOGGER.error("kick() failed", t);
        }
    }

    @Override
    public Object getHandle() {
        return handle;
    }

    /**
     * Builds a {@code net.minecraft.network.chat.Component} from a literal
     * string. Equivalent to {@code Component.literal(text)}.
     */
    private static Object literalComponent(String text) throws Throwable {
        MethodHandle mh = COMPONENT_LITERAL;
        if (mh == null) {
            Class<?> componentClass = Class.forName("net.minecraft.network.chat.Component");
            Method m = componentClass.getMethod("literal", String.class);
            mh = MethodHandles.publicLookup().unreflect(m);
            COMPONENT_LITERAL = mh;
        }
        return mh.invoke(text);
    }
}
