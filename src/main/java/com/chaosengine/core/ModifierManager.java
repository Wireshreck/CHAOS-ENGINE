package com.chaosengine.core;

import com.chaosengine.api.GameModifier;
import com.chaosengine.preset.ModifierActivation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Owns the lifecycle of active modifiers and dispatches game events to them. */
public final class ModifierManager {
    private static final class Active {
        final GameModifier modifier;
        final ModifierContext context;
        final ModifierActivation activation;
        Active(GameModifier m, ModifierContext c, ModifierActivation a) {
            modifier = m; context = c; activation = a;
        }
    }

    private final ModifierRegistry registry;
    private final EffectScheduler scheduler;
    private final WorldStateManager worldState;
    private final ConfigurationManager configuration;
    private final Map<String, Active> active = new LinkedHashMap<>();

    public ModifierManager(ModifierRegistry registry, EffectScheduler scheduler,
                           WorldStateManager worldState, ConfigurationManager configuration) {
        this.registry = registry;
        this.scheduler = scheduler;
        this.worldState = worldState;
        this.configuration = configuration;
    }

    public CompatibilityEngine.Report activate(List<ModifierActivation> activations,
                                                CompatibilityEngine.Mode mode) {
        CompatibilityEngine engine = new CompatibilityEngine(registry);
        List<String> ids = new ArrayList<>();
        for (ModifierActivation a : activations) ids.add(a.modifierId);
        CompatibilityEngine.Report report = engine.analyze(ids, mode);
        if (!report.allowed) return report;

        // Idempotent: re-activating an already active id does not duplicate hooks.
        for (ModifierActivation a : activations) {
            if (active.containsKey(a.modifierId.toLowerCase())) continue;
            Modifier m = registry.get(a.modifierId);
            if (!(m instanceof GameModifier gm)) continue;
            String id = m.id().toLowerCase();
            Map<String, Object> params = ParameterSpec.validateAll(m.parameters(), a.parameters);
            ModifierContext ctx = new ModifierContext(id, params, scheduler, worldState,
                    msg -> { if (configuration.config().verboseLogging) System.out.println("Chaos Engine: " + msg); });
            try {
                gm.onEnable(ctx);
                active.put(id, new Active(gm, ctx, a));
            } catch (RuntimeException e) {
                System.err.println("Chaos Engine: failed to enable " + id + ": " + e);
            }
        }
        return report;
    }

    public void deactivate(String id) {
        Active a = active.remove(id.toLowerCase());
        if (a == null) return;
        scheduler.cancel(a.modifier.id());
        try { a.modifier.onDisable(a.context); }
        catch (RuntimeException e) { System.err.println("Chaos Engine: disable failed for " + id + ": " + e); }
    }

    public void stop() {
        for (String id : new ArrayList<>(active.keySet())) deactivate(id);
        scheduler.cancelAll();
        worldState.clearAll();
    }

    public int activeCount() { return active.size(); }
    public List<String> activeIds() { return new ArrayList<>(active.keySet()); }
    public boolean isActive(String id) { return active.containsKey(id.toLowerCase()); }

    public void tick(ServerLevel level) { scheduler.tick(); }
    public void serverTick(MinecraftServer server) {
        for (Active a : active.values()) safe(() -> a.modifier.onServerTick(server));
    }
    public void onEntityDeath(ServerLevel level, LivingEntity victim, DamageSource source, ServerPlayer killer) {
        for (Active a : active.values()) safe(() -> a.modifier.onEntityDeath(level, victim, source, killer));
    }
    public boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        for (Active a : active.values()) {
            if (!a.modifier.allowDamage(entity, source, amount)) return false;
        }
        return true;
    }
    public void onAfterDamage(ServerLevel level, LivingEntity entity, DamageSource source, float amount, float original) {
        for (Active a : active.values()) safe(() -> a.modifier.onAfterDamage(level, entity, source, amount, original));
    }
    public void onBlockBreak(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state) {
        for (Active a : active.values()) safe(() -> a.modifier.onBlockBreak(level, player, pos, state));
    }
    public void onEntityLoad(ServerLevel level, Entity entity) {
        for (Active a : active.values()) safe(() -> a.modifier.onEntityLoad(level, entity));
    }
    public void onItemUse(ServerPlayer player, Level level, InteractionHand hand) {
        for (Active a : active.values()) safe(() -> a.modifier.onItemUse(player, level, hand));
    }
    public InteractionResult onAttackEntity(ServerPlayer player, Level level, InteractionHand hand, Entity target) {
        InteractionResult result = InteractionResult.PASS;
        for (Active a : active.values()) {
            InteractionResult r = a.modifier.onAttackEntity(player, level, hand, target);
            if (r != InteractionResult.PASS) result = r;
        }
        return result;
    }

    private void safe(Runnable r) {
        try { r.run(); }
        catch (RuntimeException e) { System.err.println("Chaos Engine: modifier hook failed: " + e); }
    }
}
