package com.chaosengine.core;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Independent registration point. Adding a modifier never touches other code. */
public final class ModifierRegistry {
    private final Map<String, Modifier> modifiers = new LinkedHashMap<>();

    public void register(Modifier modifier) {
        if (modifier == null || modifier.id() == null || modifier.id().isBlank())
            throw new ValidationException("Modifier id is required");
        Modifier old = modifiers.putIfAbsent(modifier.id().toLowerCase(), modifier);
        if (old != null) throw new ValidationException("Duplicate modifier id: " + modifier.id());
    }

    public Modifier get(String id) {
        return id == null ? null : modifiers.get(id.toLowerCase());
    }
    public boolean contains(String id) { return get(id) != null; }
    public Collection<Modifier> all() { return Collections.unmodifiableCollection(modifiers.values()); }
    public int size() { return modifiers.size(); }
    public void clear() { modifiers.clear(); }
}
