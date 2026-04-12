package com.voidmc.api.scheduler;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tick-based task scheduler. Version adapters call {@link #tick()}
 * once per server tick to drive scheduled tasks.
 *
 * <pre>
 * Scheduler.get().runLater(20, () -> { ... });
 * ScheduledTask task = Scheduler.get().runRepeating(40, 100, () -> { ... });
 * task.cancel();
 * </pre>
 */
public final class Scheduler {

    private static final Scheduler INSTANCE = new Scheduler();

    public static Scheduler get() { return INSTANCE; }

    private final AtomicInteger nextId = new AtomicInteger(1);
    private final List<ScheduledTask> tasks = new CopyOnWriteArrayList<>();

    private Scheduler() {}

    /** Schedules a one-shot task after the given delay in ticks. */
    public ScheduledTask runLater(long delayTicks, Runnable action) {
        ScheduledTask task = new ScheduledTask(nextId.getAndIncrement(), action, delayTicks, 0);
        tasks.add(task);
        return task;
    }

    /** Schedules a repeating task. */
    public ScheduledTask runRepeating(long delayTicks, long intervalTicks, Runnable action) {
        ScheduledTask task = new ScheduledTask(nextId.getAndIncrement(), action, delayTicks, intervalTicks);
        tasks.add(task);
        return task;
    }

    /** Advances all tasks by one tick. Called by version adapters each server tick. */
    public void tick() {
        tasks.removeIf(ScheduledTask::tick);
    }

    /** Cancels all scheduled tasks. Called on shutdown. */
    public void cancelAll() {
        tasks.forEach(ScheduledTask::cancel);
        tasks.clear();
    }
}
