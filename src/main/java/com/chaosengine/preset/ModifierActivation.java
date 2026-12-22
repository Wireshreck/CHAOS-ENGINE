package com.chaosengine.preset;

import java.util.LinkedHashMap;
import java.util.Map;

/** One modifier inside a preset or challenge, with its overrides and timing. */
public final class ModifierActivation {
    public String modifierId = "";
    public Map<String, Object> parameters = new LinkedHashMap<>();
    public ActivationCondition condition = new ActivationCondition();
    public int durationTicks = -1;   // -1 = permanent until disabled
    public int cooldownTicks = 0;
    public int priority = 0;
    public int sequenceStep = 0;

    public ModifierActivation() {}
    public ModifierActivation(String modifierId) { this.modifierId = modifierId; }
    public ModifierActivation with(String key, Object value) {
        parameters.put(key, value);
        return this;
    }
}
