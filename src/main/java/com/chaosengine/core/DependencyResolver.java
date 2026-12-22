package com.chaosengine.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Topological ordering with explicit missing-dependency and cycle detection. */
public final class DependencyResolver {
    public static final class Result {
        public final List<String> order;
        public final List<String> missing = new ArrayList<>();
        public final List<String> cyclic = new ArrayList<>();
        Result(List<String> order) { this.order = order; }
        public boolean ok() { return missing.isEmpty() && cyclic.isEmpty(); }
    }

    public static Result resolve(Collection<String> selected, ModifierRegistry registry) {
        Set<String> wanted = new LinkedHashSet<>(selected);
        Result result = new Result(new ArrayList<>());
        Set<String> visiting = new HashSet<>();
        Set<String> done = new HashSet<>();

        for (String id : wanted) {
            Modifier m = registry.get(id);
            if (m == null) { result.missing.add(id); continue; }
            visit(id, registry, visiting, done, result);
        }
        return result;
    }

    private static void visit(String id, ModifierRegistry registry, Set<String> visiting,
                              Set<String> done, Result result) {
        if (done.contains(id)) return;
        if (visiting.contains(id)) { result.cyclic.add(id); return; }
        Modifier m = registry.get(id);
        if (m == null) { result.missing.add(id); return; }
        visiting.add(id);
        for (String dep : m.dependencies()) {
            String d = dep.toLowerCase();
            if (!registry.contains(d)) result.missing.add(dep);
            else visit(d, registry, visiting, done, result);
        }
        visiting.remove(id);
        if (!done.contains(id)) { done.add(id); result.order.add(id); }
    }
}
