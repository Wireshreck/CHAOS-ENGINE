package com.chaosengine;

import com.chaosengine.core.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CoreFrameworkTest {
    private final ParameterSpec speed = ParameterSpec.builder("min_speed", ParameterSpec.Type.DOUBLE, 0.5)
            .label("Minimum speed").range(0.0, 5.0).build();
    private final ParameterSpec chance = ParameterSpec.builder("chance", ParameterSpec.Type.INTEGER, 10)
            .range(0, 100).build();
    private final ParameterSpec effect = ParameterSpec.builder("effect", ParameterSpec.Type.ENUM, "SPEED")
            .options("SPEED", "SLOWNESS").build();
    private final ParameterSpec flag = ParameterSpec.builder("negative", ParameterSpec.Type.BOOLEAN, false).build();

    @Test void parameterValidationAndDefaults() {
        assertEquals(0.5, speed.defaultValue());
        assertEquals(25, chance.validate("25"));
        assertEquals(2.5, speed.validate(2.5));
        assertEquals("SLOWNESS", effect.validate("slowness"));
        assertEquals(true, flag.validate("true"));
        assertThrows(ValidationException.class, () -> chance.validate(101));
        assertThrows(ValidationException.class, () -> speed.validate(-1));
        assertThrows(ValidationException.class, () -> effect.validate("FIRE"));
        Map<String, Object> all = ParameterSpec.validateAll(List.of(speed, chance, effect, flag),
                Map.of("chance", 7));
        assertEquals(7, all.get("chance"));
        assertEquals(0.5, all.get("min_speed"));
    }

    @Test void registryRejectsDuplicates() {
        ModifierRegistry r = new ModifierRegistry();
        r.register(new TestModifier("a"));
        assertThrows(ValidationException.class, () -> r.register(new TestModifier("a")));
        assertTrue(r.contains("A"));
        assertEquals(1, r.size());
    }

    @Test void dependencyResolverOrdersAndDetectsProblems() {
        ModifierRegistry r = new ModifierRegistry();
        r.register(new TestModifier("base"));
        r.register(new TestModifier("mid").deps("base"));
        r.register(new TestModifier("top").deps("mid"));
        DependencyResolver.Result ok = DependencyResolver.resolve(List.of("top"), r);
        assertTrue(ok.ok());
        assertEquals(List.of("base", "mid", "top"), ok.order);

        DependencyResolver.Result missing = DependencyResolver.resolve(List.of("ghost"), r);
        assertFalse(missing.ok());
        assertTrue(missing.missing.contains("ghost"));

        r.register(new TestModifier("loop1").deps("loop2"));
        r.register(new TestModifier("loop2").deps("loop1"));
        DependencyResolver.Result cyc = DependencyResolver.resolve(List.of("loop1"), r);
        assertFalse(cyc.ok());
        assertFalse(cyc.cyclic.isEmpty());
    }

    @Test void compatibilitySharedSystemIsNotAutomaticallyAConflict() {
        ModifierRegistry r = new ModifierRegistry();
        r.register(new TestModifier("a").modifies("entity.movement"));
        r.register(new TestModifier("b").modifies("entity.movement"));
        CompatibilityEngine engine = new CompatibilityEngine(r);
        CompatibilityEngine.Report report = engine.analyze(List.of("a", "b"), CompatibilityEngine.Mode.STRICT);
        assertTrue(report.allowed);
        assertFalse(report.has(CompatibilityEngine.Severity.SOFT));
    }

    @Test void compatibilityStrictBlocksDeclaredConflict() {
        ModifierRegistry r = new ModifierRegistry();
        r.register(new TestModifier("invisible").conflicts("glowing").priority(10));
        r.register(new TestModifier("glowing").priority(5));
        CompatibilityEngine engine = new CompatibilityEngine(r);
        assertFalse(engine.analyze(List.of("invisible", "glowing"), CompatibilityEngine.Mode.STRICT).allowed);
    }

    @Test void compatibilitySmartResolvesByPriorityAndChaosWarns() {
        ModifierRegistry r = new ModifierRegistry();
        r.register(new TestModifier("high").conflicts("low").priority(10));
        r.register(new TestModifier("low").priority(1));
        CompatibilityEngine engine = new CompatibilityEngine(r);
        CompatibilityEngine.Report smart = engine.analyze(List.of("low", "high"), CompatibilityEngine.Mode.SMART);
        assertTrue(smart.allowed);
        assertEquals(List.of("low"), smart.disabled);
        assertTrue(smart.order.contains("high"));
        assertFalse(smart.order.contains("low"));

        CompatibilityEngine.Report chaos = engine.analyze(List.of("low", "high"), CompatibilityEngine.Mode.CHAOS);
        assertTrue(chaos.allowed);
        assertTrue(chaos.has(CompatibilityEngine.Severity.SOFT));
        assertTrue(chaos.disabled.isEmpty());
    }

    @Test void destructiveCombinationsAreAlwaysBlocked() {
        ModifierRegistry r = new ModifierRegistry();
        r.register(new TestModifier("w1").destructive(true));
        r.register(new TestModifier("w2").destructive(true));
        CompatibilityEngine engine = new CompatibilityEngine(r);
        for (CompatibilityEngine.Mode m : CompatibilityEngine.Mode.values())
            assertFalse(engine.analyze(List.of("w1", "w2"), m).allowed, "mode " + m);
    }

    @Test void smartAutoEnablesMissingDependency() {
        ModifierRegistry r = new ModifierRegistry();
        r.register(new TestModifier("dep"));
        r.register(new TestModifier("main").deps("dep"));
        CompatibilityEngine.Report report = new CompatibilityEngine(r)
                .analyze(List.of("main"), CompatibilityEngine.Mode.SMART);
        assertTrue(report.allowed);
        assertTrue(report.order.contains("dep"));
    }

    @Test void schedulerRunsTasksRespectsBudgetAndCleansUp() {
        EffectScheduler s = new EffectScheduler();
        int[] hits = {0};
        s.schedule("a", "t1", 2, 0, () -> hits[0]++);
        s.schedule("a", "t2", 3, 0, () -> hits[0]++);
        s.tick(); assertEquals(2, s.lastExecuted());
        s.tick(); assertEquals(0, s.lastExecuted());
        s.tick(); assertEquals(1, s.lastExecuted());
        s.tick(); assertEquals(1, s.lastExecuted());
        assertEquals(4, hits[0]);
        s.cancel("a");
        s.tick(); assertEquals(0, s.taskCount());
        assertEquals(4, hits[0]);
        s.setBudget(1);
        s.schedule("b", "x", 1, 0, () -> hits[0]++);
        s.schedule("b", "y", 1, 0, () -> hits[0]++);
        s.tick(); assertEquals(1, s.lastExecuted());
    }

    @Test void oneShotTaskRunsOnce() {
        EffectScheduler s = new EffectScheduler();
        int[] hits = {0};
        s.scheduleOnce("a", "once", 2, () -> hits[0]++);
        s.tick(); s.tick(); assertEquals(1, hits[0]);
        s.tick(); assertEquals(1, hits[0]);
    }

    @Test void configurationRoundTrip() throws Exception {
        java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("chaos-test");
        ConfigurationManager cm = new ConfigurationManager(dir);
        cm.config().schedulerBudget = 99;
        cm.config().compatibilityMode = "CHAOS";
        cm.save();
        ConfigurationManager cm2 = new ConfigurationManager(dir);
        cm2.load();
        assertEquals(99, cm2.config().schedulerBudget);
        assertEquals(CompatibilityEngine.Mode.CHAOS, cm2.config().mode());
    }
}
