package com.chaosengine.preset;

import java.util.ArrayList;
import java.util.List;

/** A saved custom challenge: an ordered sequence of modifier activations. */
public final class Challenge {
    public String name = "Untitled";
    public String description = "";
    public boolean loop = false;
    public List<ModifierActivation> steps = new ArrayList<>();
    public List<String> sourcePresets = new ArrayList<>();

    public Challenge() {}
    public Challenge(String name) { this.name = name; }

    public Challenge copy() {
        Challenge c = new Challenge(name);
        c.description = description;
        c.loop = loop;
        c.sourcePresets.addAll(sourcePresets);
        for (ModifierActivation s : steps) {
            ModifierActivation n = new ModifierActivation(s.modifierId);
            n.parameters.putAll(s.parameters);
            n.condition = s.condition;
            n.durationTicks = s.durationTicks;
            n.cooldownTicks = s.cooldownTicks;
            n.priority = s.priority;
            n.sequenceStep = s.sequenceStep;
            c.steps.add(n);
        }
        return c;
    }
}
