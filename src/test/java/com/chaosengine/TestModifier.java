package com.chaosengine;

import com.chaosengine.core.Modifier;
import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Minimal pure-Java modifier used by the unit tests. */
public class TestModifier implements Modifier {
    private final String id;
    private final Set<String> deps = new HashSet<>();
    private final Set<String> conflicts = new HashSet<>();
    private final Set<String> exclusive = new HashSet<>();
    private final Set<String> modified = new HashSet<>();
    private final Set<String> read = new HashSet<>();
    private final List<ParameterSpec> params;
    private int priority = 0;
    private boolean stacking = true;
    private boolean mergeable = true;
    private boolean destructive = false;
    public boolean enabled = false;
    public boolean disabled = false;

    public TestModifier(String id, ParameterSpec... params) {
        this.id = id;
        this.params = List.of(params);
    }
    public TestModifier deps(String... d) { for (String x : d) deps.add(x.toLowerCase()); return this; }
    public TestModifier conflicts(String... c) { for (String x : c) conflicts.add(x.toLowerCase()); return this; }
    public TestModifier exclusive(String... e) { for (String x : e) exclusive.add(x.toLowerCase()); return this; }
    public TestModifier modifies(String... s) { for (String x : s) modified.add(x.toLowerCase()); return this; }
    public TestModifier reads(String... s) { for (String x : s) read.add(x.toLowerCase()); return this; }
    public TestModifier priority(int p) { priority = p; return this; }
    public TestModifier stacking(boolean v) { stacking = v; return this; }
    public TestModifier mergeable(boolean v) { mergeable = v; return this; }
    public TestModifier destructive(boolean v) { destructive = v; return this; }

    @Override public String id() { return id; }
    @Override public String displayName() { return id; }
    @Override public String description() { return "test"; }
    @Override public String category() { return "Tests"; }
    @Override public Set<String> systemsRead() { return read; }
    @Override public Set<String> systemsModified() { return modified; }
    @Override public Set<String> dependencies() { return deps; }
    @Override public Set<String> conflicts() { return conflicts; }
    @Override public Set<String> exclusiveResources() { return exclusive; }
    @Override public int priority() { return priority; }
    @Override public boolean stackingSupported() { return stacking; }
    @Override public boolean mergeableParameters() { return mergeable; }
    @Override public boolean worldDataDestructive() { return destructive; }
    @Override public List<ParameterSpec> parameters() { return params; }
    @Override public void onEnable(ModifierContext context) { enabled = true; }
    @Override public void onDisable(ModifierContext context) { disabled = true; }
}
