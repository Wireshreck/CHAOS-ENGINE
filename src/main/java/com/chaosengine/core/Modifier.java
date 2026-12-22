package com.chaosengine.core;

import java.util.List;
import java.util.Set;

/**
 * The universal contract every Chaos Engine gameplay modifier implements.
 *
 * <p>Declared capabilities (systems read/modified, dependencies, conflicts,
 * exclusive resources, priority, stacking and merge behaviour) are consumed by
 * the CompatibilityEngine. Nothing here depends on Minecraft so the framework
 * can be validated by fast unit tests.</p>
 */
public interface Modifier {
    String id();
    String displayName();
    String description();
    String category();

    /** Game systems this modifier observes. */
    Set<String> systemsRead();
    /** Game systems this modifier changes. */
    Set<String> systemsModified();

    Set<String> dependencies();
    Set<String> conflicts();
    /** Resource keys that may only be owned by one active modifier. */
    Set<String> exclusiveResources();

    /** Higher priority wins during SMART conflict resolution. */
    int priority();
    boolean stackingSupported();
    boolean mergeableParameters();
    /** True when the modifier can substantially change saved world data. */
    boolean worldDataDestructive();

    List<ParameterSpec> parameters();

    void onEnable(ModifierContext context);
    void onDisable(ModifierContext context);

    /** Release any cached per-run state. Called on disable and on challenge stop. */
    default void cleanup(ModifierContext context) { onDisable(context); }
}
