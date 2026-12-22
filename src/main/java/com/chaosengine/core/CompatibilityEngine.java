package com.chaosengine.core;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Decides whether a set of modifiers can run together and explains why.
 *
 * <p>Design decision: sharing a modified system is reported as INFO, not as a
 * conflict. Two modifiers that both read/write "entity.movement" can be
 * perfectly compatible; only declared conflicts, exclusive resources, missing
 * dependencies, cycles and overlapping destructive world-data claims are hard
 * blockers. CHAOS mode permits experimental combinations but still refuses to
 * combine two world-data-destructive modifiers.</p>
 */
public final class CompatibilityEngine {
    public enum Mode { STRICT, SMART, CHAOS }
    public enum Severity { INFO, SOFT, HARD }

    public record Issue(Severity severity, String first, String second, String message) {
        @Override public String toString() {
            return severity + (second == null ? " " + first : " " + first + " <-> " + second) + ": " + message;
        }
    }

    public static final class Report {
        public final Mode mode;
        public boolean allowed;
        public final List<Issue> issues = new ArrayList<>();
        public final List<String> order = new ArrayList<>();
        public final List<String> disabled = new ArrayList<>();
        public final Map<String, Map<String, Object>> mergedParameters = new HashMap<>();
        Report(Mode mode, boolean allowed) { this.mode = mode; this.allowed = allowed; }
        public boolean has(Severity s) {
            for (Issue i : issues) if (i.severity() == s) return true;
            return false;
        }
        public String summary() {
            int hard = 0, soft = 0;
            for (Issue i : issues) {
                if (i.severity() == Severity.HARD) hard++;
                else if (i.severity() == Severity.SOFT) soft++;
            }
            return "mode=" + mode + " allowed=" + allowed + " hard=" + hard
                    + " soft=" + soft + " active=" + order.size() + " disabled=" + disabled.size();
        }
    }

    private final ModifierRegistry registry;
    public CompatibilityEngine(ModifierRegistry registry) { this.registry = registry; }

    public Report analyze(Collection<String> selected, Mode mode) {
        if (mode == null) mode = Mode.SMART;
        Report report = new Report(mode, true);
        Set<String> active = new LinkedHashSet<>(normalise(selected));

        // 1. Dependency resolution (missing deps can be auto-added in SMART/CHAOS).
        DependencyResolver.Result dep = DependencyResolver.resolve(active, registry);
        if (!dep.missing.isEmpty()) {
            if (mode == Mode.STRICT) {
                for (String m : dep.missing)
                    report.issues.add(new Issue(Severity.HARD, m, null, "missing required dependency"));
            } else {
                Set<String> added = new HashSet<>();
                for (String m : dep.missing) {
                    if (registry.contains(m) && active.add(m.toLowerCase())) added.add(m);
                    else report.issues.add(new Issue(Severity.HARD, m, null, "missing required dependency"));
                }
                if (!added.isEmpty())
                    report.issues.add(new Issue(Severity.INFO, null, null,
                            "auto-enabled dependencies: " + added));
            }
        }
        if (!dep.cyclic.isEmpty())
            for (String c : dep.cyclic)
                report.issues.add(new Issue(Severity.HARD, c, null, "circular dependency"));

        // 2. Pairwise interaction analysis.
        List<String> ids = new ArrayList<>(active);
        for (int i = 0; i < ids.size(); i++) {
            Modifier a = registry.get(ids.get(i));
            if (a == null) continue;
            for (int j = i + 1; j < ids.size(); j++) {
                Modifier b = registry.get(ids.get(j));
                if (b == null) continue;
                inspectPair(a, b, mode, report, active);
            }
        }

        // 3. Final ordering from the surviving set.
        DependencyResolver.Result finalDep = DependencyResolver.resolve(active, registry);
        report.order.addAll(finalDep.order);
        for (String s : active) if (!report.order.contains(s) && !report.disabled.contains(s)) report.order.add(s);

        if (report.has(Severity.HARD)) report.allowed = false;

        // 4. Parameter merging: only modifiers that declare it and share parameters.
        if (report.allowed && mode != Mode.STRICT) {
            for (String id : report.order) {
                Modifier m = registry.get(id);
                if (m == null || !m.mergeableParameters()) continue;
                Map<String, Object> merged = ParameterSpec.defaultsFor(m.parameters());
                report.mergedParameters.put(id, merged);
            }
        }
        return report;
    }

    private void inspectPair(Modifier a, Modifier b, Mode mode, Report report, Set<String> active) {
        String aid = a.id(), bid = b.id();

        // World-data protection takes precedence over every mode.
        if (a.worldDataDestructive() && b.worldDataDestructive()) {
            report.issues.add(new Issue(Severity.HARD, aid, bid,
                    "both substantially alter saved world data; combination refused"));
            return;
        }

        for (String c : a.conflicts()) {
            if (c.equalsIgnoreCase(b.id())) {
                handleConflict(a, b, mode, report, active, "declared conflict");
                return;
            }
        }
        for (String c : b.conflicts()) {
            if (c.equalsIgnoreCase(a.id())) {
                handleConflict(a, b, mode, report, active, "declared conflict");
                return;
            }
        }

        for (String resource : a.exclusiveResources()) {
            if (b.exclusiveResources().contains(resource)) {
                if (mode == Mode.SMART && a.mergeableParameters() && b.mergeableParameters()) {
                    report.issues.add(new Issue(Severity.INFO, aid, bid,
                            "shared exclusive resource '" + resource + "' merged by parameter merge"));
                } else {
                    handleConflict(a, b, mode, report, active,
                            "exclusive resource '" + resource + "' claimed by both");
                }
                return;
            }
        }

        Set<String> shared = new HashSet<>(a.systemsModified());
        shared.retainAll(b.systemsModified());
        if (!shared.isEmpty()) {
            if (a.stackingSupported() && b.stackingSupported()) {
                report.issues.add(new Issue(Severity.INFO, aid, bid,
                        "both modify " + shared + " but both support stacking"));
            } else {
                report.issues.add(new Issue(Severity.SOFT, aid, bid,
                        "both modify " + shared + "; verify visual/behavioural interaction in game"));
            }
        }

        Set<String> overlap = new HashSet<>(a.systemsModified());
        overlap.retainAll(b.systemsRead());
        overlap.addAll(new HashSet<>(b.systemsModified()).stream()
                .filter(a.systemsRead()::contains).toList());
        if (!overlap.isEmpty())
            report.issues.add(new Issue(Severity.INFO, aid, bid,
                    "read/write overlap on " + overlap + " (ordered by priority)"));
    }

    private void handleConflict(Modifier a, Modifier b, Mode mode, Report report,
                                Set<String> active, String reason) {
        if (mode == Mode.SMART) {
            Modifier loser = a.priority() <= b.priority() ? a : b;
            Modifier winner = loser == a ? b : a;
            active.remove(loser.id().toLowerCase());
            report.disabled.add(loser.id().toLowerCase());
            report.issues.add(new Issue(Severity.SOFT, winner.id(), loser.id(),
                    reason + "; SMART resolution kept higher priority " + winner.id()));
        } else if (mode == Mode.CHAOS) {
            report.issues.add(new Issue(Severity.SOFT, a.id(), b.id(),
                    reason + "; CHAOS mode allowed experimentally"));
        } else {
            report.issues.add(new Issue(Severity.HARD, a.id(), b.id(), reason));
        }
    }

    private static List<String> normalise(Collection<String> selected) {
        List<String> result = new ArrayList<>();
        if (selected == null) return result;
        for (String s : selected) if (s != null && !s.isBlank()) {
            String n = s.toLowerCase();
            if (!result.contains(n)) result.add(n);
        }
        return result;
    }
}
