package com.voidmc.api.event;

/**
 * Base class for all VoidMC events.
 */
public abstract class Event {

    private final String name;

    protected Event() {
        this.name = getClass().getSimpleName();
    }

    /** Returns the event name (class simple name by default). */
    public String getName() {
        return name;
    }
}
