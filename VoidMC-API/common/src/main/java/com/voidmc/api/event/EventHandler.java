package com.voidmc.api.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method as an event handler.
 * The method must have exactly one parameter: the event type to listen for.
 *
 * <pre>
 * {@literal @}EventHandler
 * public void onJoin(PlayerJoinEvent event) { ... }
 *
 * {@literal @}EventHandler(priority = EventPriority.HIGH)
 * public void onChat(ChatEvent event) { ... }
 * </pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EventHandler {

    /** Handler priority. Default is NORMAL. */
    EventPriority priority() default EventPriority.NORMAL;

    /** If true, this handler will not receive cancelled events. */
    boolean ignoreCancelled() default false;
}
