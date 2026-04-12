package com.voidmc.api.scheduler;

/**
 * Represents a scheduled task that can be cancelled.
 */
public class ScheduledTask {

    private final int id;
    private final Runnable action;
    private final long interval; // 0 = one-shot, >0 = repeating
    private long ticksRemaining;
    private boolean cancelled;

    ScheduledTask(int id, Runnable action, long delay, long interval) {
        this.id = id;
        this.action = action;
        this.ticksRemaining = delay;
        this.interval = interval;
    }

    public int getId() { return id; }

    public boolean isCancelled() { return cancelled; }

    public void cancel() { this.cancelled = true; }

    /**
     * Called by the scheduler each tick. Returns true if the task should be removed.
     */
    boolean tick() {
        if (cancelled) return true;

        ticksRemaining--;
        if (ticksRemaining <= 0) {
            action.run();
            if (interval > 0) {
                ticksRemaining = interval;
                return false;
            }
            return true; // one-shot, remove
        }
        return false;
    }
}
