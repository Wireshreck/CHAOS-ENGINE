package com.chaosengine.effects;

import com.chaosengine.api.GameModifier;
import com.chaosengine.core.ParameterSpec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Shared boilerplate for concrete modifiers. Subclasses declare their own parameters. */
public abstract class BaseModifier implements GameModifier {
    private final String id;
    private final String name;
    private final String description;
    private final String category;
    private final int priority;
    private final boolean stacking;
    private final boolean mergeable;
    private final boolean destructive;
    private final List<ParameterSpec> parameters = new ArrayList<>();
    private final Set<String> reads = new HashSet<>();
    private final Set<String> modifies = new HashSet<>();
    private final Set<String> dependencies = new HashSet<>();
    private final Set<String> conflicts = new HashSet<>();
    private final Set<String> exclusive = new HashSet<>();

    protected BaseModifier(String id, String name, String description, String category) {
        this(id, name, description, category, 0, true, true, false);
    }

    protected BaseModifier(String id, String name, String description, String category,
                           int priority, boolean stacking, boolean mergeable, boolean destructive) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.stacking = stacking;
        this.mergeable = mergeable;
        this.destructive = destructive;
    }

    protected void param(ParameterSpec spec) { parameters.add(spec); }
    protected void read(String... systems) { Collections.addAll(reads, systems); }
    protected void modify(String... systems) { Collections.addAll(modifies, systems); }
    protected void require(String... ids) { for (String s : ids) dependencies.add(s.toLowerCase()); }
    protected void conflict(String... ids) { for (String s : ids) conflicts.add(s.toLowerCase()); }
    protected void exclusive(String... keys) { Collections.addAll(exclusive, keys); }

    @Override public String id() { return id; }
    @Override public String displayName() { return name; }
    @Override public String description() { return description; }
    @Override public String category() { return category; }
    @Override public int priority() { return priority; }
    @Override public boolean stackingSupported() { return stacking; }
    @Override public boolean mergeableParameters() { return mergeable; }
    @Override public boolean worldDataDestructive() { return destructive; }
    @Override public List<ParameterSpec> parameters() { return Collections.unmodifiableList(parameters); }
    @Override public Set<String> systemsRead() { return Collections.unmodifiableSet(reads); }
    @Override public Set<String> systemsModified() { return Collections.unmodifiableSet(modifies); }
    @Override public Set<String> dependencies() { return Collections.unmodifiableSet(dependencies); }
    @Override public Set<String> conflicts() { return Collections.unmodifiableSet(conflicts); }
    @Override public Set<String> exclusiveResources() { return Collections.unmodifiableSet(exclusive); }
}
