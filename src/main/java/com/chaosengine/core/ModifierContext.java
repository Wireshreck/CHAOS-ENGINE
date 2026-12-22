package com.chaosengine.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Per-activation view of validated parameters and shared engine services. */
public final class ModifierContext {
    private final String modifierId;
    private final Map<String, Object> parameters;
    private final EffectScheduler scheduler;
    private final WorldStateManager worldState;
    private final Consumer<String> logger;

    public ModifierContext(String modifierId, Map<String, Object> parameters,
                           EffectScheduler scheduler, WorldStateManager worldState,
                           Consumer<String> logger) {
        this.modifierId = modifierId;
        this.parameters = Collections.unmodifiableMap(new LinkedHashMap<>(parameters));
        this.scheduler = scheduler;
        this.worldState = worldState;
        this.logger = logger;
    }

    public String modifierId() { return modifierId; }
    public Map<String, Object> parameters() { return parameters; }
    public EffectScheduler scheduler() { return scheduler; }
    public WorldStateManager worldState() { return worldState; }

    public int getInt(String key) {
        Object v = parameters.get(key);
        if (v instanceof Number n) return n.intValue();
        throw new ValidationException(modifierId + ": parameter " + key + " is not numeric");
    }
    public double getDouble(String key) {
        Object v = parameters.get(key);
        if (v instanceof Number n) return n.doubleValue();
        throw new ValidationException(modifierId + ": parameter " + key + " is not numeric");
    }
    public boolean getBool(String key) {
        Object v = parameters.get(key);
        if (v instanceof Boolean b) return b;
        throw new ValidationException(modifierId + ": parameter " + key + " is not boolean");
    }
    public String getString(String key) {
        Object v = parameters.get(key);
        return v == null ? "" : String.valueOf(v);
    }
    public void log(String message) {
        if (logger != null) logger.accept("[" + modifierId + "] " + message);
    }
}
