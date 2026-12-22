package com.chaosengine.core;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Lightweight per-world/per-modifier state with explicit cleanup. */
public final class WorldStateManager {
    private final Map<String, Map<String, Object>> worlds = new ConcurrentHashMap<>();

    private Map<String, Object> bucket(String worldKey) {
        return worlds.computeIfAbsent(worldKey, k -> new ConcurrentHashMap<>());
    }

    public Object get(String worldKey, String key, Object fallback) {
        return bucket(worldKey).getOrDefault(key, fallback);
    }
    public void set(String worldKey, String key, Object value) { bucket(worldKey).put(key, value); }
    public int increment(String worldKey, String key) {
        return (int) bucket(worldKey).merge(key, 1, (a, b) -> (Integer) a + (Integer) b);
    }
    public void remove(String worldKey, String key) { bucket(worldKey).remove(key); }

    /** Removes all state whose key starts with the given prefix across all worlds. */
    public void clearPrefix(String prefix) {
        for (Map<String, Object> b : worlds.values())
            b.keySet().removeIf(k -> k.startsWith(prefix));
    }
    /** Removes all state for one modifier across all worlds. */
    public void clearModifier(String modifierId) {
        for (Map<String, Object> b : worlds.values()) b.remove(modifierId);
    }
    public void clearWorld(String worldKey) { worlds.remove(worldKey); }
    public void clearAll() { worlds.clear(); }
    public int worldCount() { return worlds.size(); }
}
