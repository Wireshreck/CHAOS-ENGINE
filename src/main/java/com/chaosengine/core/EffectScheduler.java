package com.chaosengine.core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Centralised, budgeted task scheduling. All periodic modifiers register here
 * instead of running their own per-tick loops. Inactive modifiers have no tasks
 * and therefore consume no tick time.
 */
public final class EffectScheduler {
    public interface Task { void run(); }

    private static final class Entry {
        final String owner;
        final String id;
        final int interval;
        final long expiresAt;
        long nextRun;
        final Task task;
        Entry(String owner, String id, int interval, long delay, long expiresAt, Task task) {
            this.owner = owner; this.id = id; this.interval = Math.max(1, interval);
            this.nextRun = delay; this.expiresAt = expiresAt; this.task = task;
        }
    }

    private final Map<String, Entry> entries = new LinkedHashMap<>();
    private long tick;
    private int budget = 64;
    private int lastExecuted;

    public void setBudget(int budget) { this.budget = Math.max(1, budget); }
    public int budget() { return budget; }
    public long currentTick() { return tick; }
    public int lastExecuted() { return lastExecuted; }
    public int taskCount() { return entries.size(); }
    public int taskCount(String owner) {
        int n = 0;
        for (Entry e : entries.values()) if (e.owner.equals(owner)) n++;
        return n;
    }

    /** Repeating task. delayTicks is applied from the current tick. */
    public void schedule(String owner, String taskId, int intervalTicks, long delayTicks, Task task) {
        String key = owner + "/" + taskId;
        entries.put(key, new Entry(owner, taskId, intervalTicks, tick + Math.max(0, delayTicks),
                Long.MAX_VALUE, task));
    }

    /** Repeating task with an absolute lifetime in ticks from now. */
    public void scheduleFor(String owner, String taskId, int intervalTicks, long delayTicks,
                            long durationTicks, Task task) {
        String key = owner + "/" + taskId;
        long expiry = tick + Math.max(1, durationTicks);
        entries.put(key, new Entry(owner, taskId, intervalTicks, tick + Math.max(0, delayTicks),
                expiry, task));
    }

    /** One-shot task. */
    public void scheduleOnce(String owner, String taskId, long delayTicks, Task task) {
        String key = owner + "/" + taskId;
        entries.put(key, new Entry(owner, taskId, Integer.MAX_VALUE,
                tick + Math.max(0, delayTicks), tick + Math.max(1, delayTicks) + 1, task));
    }

    public void cancel(String owner, String taskId) { entries.remove(owner + "/" + taskId); }

    /** Cancels every task owned by a modifier. Used on disable/cleanup. */
    public void cancel(String owner) {
        Iterator<Map.Entry<String, Entry>> it = entries.entrySet().iterator();
        while (it.hasNext()) if (it.next().getValue().owner.equals(owner)) it.remove();
    }

    public void cancelAll() { entries.clear(); }

    /** Advances one tick and executes due tasks, respecting the per-tick budget. */
    public int tick() {
        tick++;
        lastExecuted = 0;
        List<Entry> due = new ArrayList<>();
        Iterator<Entry> it = entries.values().iterator();
        while (it.hasNext()) {
            Entry e = it.next();
            if (tick >= e.expiresAt) { it.remove(); continue; }
            if (tick >= e.nextRun) {
                due.add(e);
                if (e.interval == Integer.MAX_VALUE) it.remove();
            }
        }
        for (Entry e : due) {
            if (lastExecuted >= budget) break;
            lastExecuted++;
            try {
                e.task.run();
            } catch (RuntimeException ex) {
                // A misbehaving modifier must never stop the server tick.
                System.err.println("Chaos Engine: task " + e.owner + "/" + e.id + " failed: " + ex);
            }
            if (e.interval != Integer.MAX_VALUE) e.nextRun = tick + e.interval;
        }
        return lastExecuted;
    }
}
