package com.voidmc.api.event;

import com.voidmc.util.VoidLogger;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Central event dispatcher. Mods register listener objects here;
 * the game (via version adapters) fires events through here.
 *
 * <pre>
 * EventBus.get().register(myListenerObject);
 * EventBus.get().fire(new PlayerJoinEvent(player));
 * </pre>
 */
public final class EventBus {

    private static final EventBus INSTANCE = new EventBus();

    public static EventBus get() { return INSTANCE; }

    private final VoidLogger logger = new VoidLogger("VoidMC/Events");
    private final Map<Class<? extends Event>, List<RegisteredHandler>> handlers = new ConcurrentHashMap<>();
    private final Set<Object> registeredListeners = ConcurrentHashMap.newKeySet();

    private EventBus() {}

    /**
     * Registers all {@link EventHandler} methods in the given listener object.
     */
    public void register(Object listener) {
        if (!registeredListeners.add(listener)) return;

        for (Method method : listener.getClass().getDeclaredMethods()) {
            EventHandler annotation = method.getAnnotation(EventHandler.class);
            if (annotation == null) continue;

            if (method.getParameterCount() != 1) {
                logger.warn("@EventHandler method " + method.getName() + " in "
                        + listener.getClass().getName() + " must have exactly 1 parameter — skipping.");
                continue;
            }

            Class<?> paramType = method.getParameterTypes()[0];
            if (!Event.class.isAssignableFrom(paramType)) {
                logger.warn("@EventHandler method " + method.getName() + " parameter must extend Event — skipping.");
                continue;
            }

            @SuppressWarnings("unchecked")
            Class<? extends Event> eventClass = (Class<? extends Event>) paramType;
            method.setAccessible(true);

            RegisteredHandler handler = new RegisteredHandler(
                    listener, method, annotation.priority(), annotation.ignoreCancelled()
            );

            handlers.computeIfAbsent(eventClass, k -> new CopyOnWriteArrayList<>()).add(handler);
            handlers.get(eventClass).sort(Comparator.comparingInt(h -> h.priority.ordinal()));
        }
    }

    /** Unregisters all handlers belonging to the given listener. */
    public void unregister(Object listener) {
        if (!registeredListeners.remove(listener)) return;
        for (List<RegisteredHandler> list : handlers.values()) {
            list.removeIf(h -> h.listener == listener);
        }
    }

    /** Fires an event to all registered handlers. */
    public <T extends Event> T fire(T event) {
        List<RegisteredHandler> list = handlers.get(event.getClass());
        if (list == null || list.isEmpty()) return event;

        boolean cancellable = event instanceof Cancellable;

        for (RegisteredHandler handler : list) {
            if (cancellable && handler.ignoreCancelled && ((Cancellable) event).isCancelled()) {
                continue;
            }
            try {
                handler.method.invoke(handler.listener, event);
            } catch (Exception e) {
                logger.error("Error in event handler " + handler.method.getName()
                        + " in " + handler.listener.getClass().getName(), e);
            }
        }
        return event;
    }

    /** Removes all registered handlers. Called on shutdown. */
    public void unregisterAll() {
        handlers.clear();
        registeredListeners.clear();
    }

    private static class RegisteredHandler {
        final Object listener;
        final Method method;
        final EventPriority priority;
        final boolean ignoreCancelled;

        RegisteredHandler(Object listener, Method method, EventPriority priority, boolean ignoreCancelled) {
            this.listener = listener;
            this.method = method;
            this.priority = priority;
            this.ignoreCancelled = ignoreCancelled;
        }
    }
}
