package com.chaosengine.preset;

import com.chaosengine.core.CompatibilityEngine;
import com.chaosengine.core.Modifier;
import com.chaosengine.core.ModifierRegistry;
import com.chaosengine.core.ParameterSpec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Generates playable challenges by asking the compatibility engine about every
 * candidate addition instead of blindly picking modifiers.
 */
public final class RandomChallengeGenerator {
    public enum Difficulty { EASY, NORMAL, HARD, INSANITY, COMPLETELY_RANDOM }

    public static final class Options {
        public int count = 5;
        public Difficulty difficulty = Difficulty.NORMAL;
        public Set<String> categories = new LinkedHashSet<>();
        public boolean includeNegative = true;
        public boolean includeWorldModification = false;
        public CompatibilityEngine.Mode mode = CompatibilityEngine.Mode.SMART;
        public long seed = System.nanoTime();
    }

    private final ModifierRegistry registry;
    private final CompatibilityEngine compatibility;
    public RandomChallengeGenerator(ModifierRegistry registry, CompatibilityEngine compatibility) {
        this.registry = registry;
        this.compatibility = compatibility;
    }

    public Challenge generate(Options o) {
        if (o == null) o = new Options();
        Random random = new Random(o.seed);
        Challenge challenge = new Challenge("Random " + o.difficulty.name().toLowerCase(Locale.ROOT));
        challenge.description = "Generated with " + o.count + " modifiers, difficulty "
                + o.difficulty + ", compatibility " + o.mode;

        List<Modifier> candidates = new ArrayList<>();
        for (Modifier m : registry.all()) {
            if (!o.categories.isEmpty() && !o.categories.contains(m.category())) continue;
            if (!o.includeWorldModification && m.worldDataDestructive()) continue;
            candidates.add(m);
        }
        // Stable shuffle seeded by the user-visible seed so rerolls are reproducible.
        Collections.shuffle(candidates, random);

        List<String> selected = new ArrayList<>();
        int target = Math.min(Math.max(1, o.count), candidates.size());
        for (Modifier candidate : candidates) {
            if (selected.size() >= target) break;
            List<String> trial = new ArrayList<>(selected);
            trial.add(candidate.id());
            CompatibilityEngine.Report report = compatibility.analyze(trial, o.mode);
            if (!report.allowed) continue;
            // SMART may disable a lower-priority member: accept the surviving order.
            selected.clear();
            selected.addAll(report.order);
        }

        for (String id : selected) {
            Modifier m = registry.get(id);
            if (m == null) continue;
            ModifierActivation activation = new ModifierActivation(id);
            applyDifficulty(activation, m, o, random);
            activation.condition = conditionFor(o.difficulty, random);
            activation.sequenceStep = challenge.steps.size();
            challenge.steps.add(activation);
        }
        return challenge;
    }

    private void applyDifficulty(ModifierActivation a, Modifier m, Options o, Random random) {
        double severity = switch (o.difficulty) {
            case EASY -> 0.5;
            case NORMAL -> 1.0;
            case HARD -> 1.5;
            case INSANITY -> 2.5;
            case COMPLETELY_RANDOM -> 0.2 + random.nextDouble() * 2.8;
        };
        for (ParameterSpec p : m.parameters()) {
            if (p.type() == ParameterSpec.Type.DOUBLE || p.type() == ParameterSpec.Type.INTEGER) {
                double base = ((Number) p.defaultValue()).doubleValue();
                double scaled = Math.max(p.min(), Math.min(p.max(), base * severity));
                a.parameters.put(p.key(), p.type() == ParameterSpec.Type.INTEGER
                        ? (int) Math.round(scaled) : scaled);
            } else if (p.key().contains("negative")) {
                a.parameters.put(p.key(), o.includeNegative);
            } else {
                a.parameters.put(p.key(), p.defaultValue());
            }
        }
    }

    private ActivationCondition conditionFor(Difficulty d, Random random) {
        int ticks = switch (d) {
            case EASY -> 2400;
            case NORMAL -> 1200;
            case HARD -> 600;
            case INSANITY -> 200;
            case COMPLETELY_RANDOM -> 100 + random.nextInt(2300);
        };
        return ActivationCondition.every(ticks);
    }
}
