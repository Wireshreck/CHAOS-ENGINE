package com.chaosengine.effects.entities;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import com.chaosengine.effects.GameHelpers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;

/** Newly loaded entities receive one randomly chosen potion effect. */
public final class RandomEntityAbilityModifier extends BaseModifier {
    private ModifierContext context;

    public RandomEntityAbilityModifier() {
        super("random_entity_ability", "Random Entity Abilities",
                "Every entity can gain a random permanent-ish ability (potion effect).", "Entities");
        param(ParameterSpec.builder("probability", ParameterSpec.Type.DOUBLE, 0.6)
                .label("Chance per entity").range(0.0, 1.0).build());
        param(ParameterSpec.builder("effect_pool", ParameterSpec.Type.STRING,
                "speed,strength,invisibility,fire_resistance,glowing,slowness,weakness")
                .label("Effect pool").description("Comma separated effect ids")
                .guiControl("searchable_selector").build());
        param(ParameterSpec.builder("min_duration", ParameterSpec.Type.INTEGER, 1200)
                .label("Minimum duration (ticks)").range(1, 720000).build());
        param(ParameterSpec.builder("max_duration", ParameterSpec.Type.INTEGER, 7200)
                .label("Maximum duration (ticks)").range(1, 1440000).build());
        param(ParameterSpec.builder("amplifier", ParameterSpec.Type.INTEGER, 0)
                .label("Effect amplifier").range(0, 10).build());
        modify("entity.effects");
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; }

    @Override public void onEntityLoad(ServerLevel level, Entity entity) {
        if (context == null || !(entity instanceof LivingEntity living)) return;
        if (level.getRandom().nextDouble() > context.getDouble("probability")) return;
        String world = String.valueOf(level.getSeed());
        String key = "ability:" + entity.getUUID();
        if (context.worldState().get(world, key, false) instanceof Boolean b && b) return;

        List<String> pool = new ArrayList<>();
        for (String s : context.getString("effect_pool").split("[,;\\s]+"))
            if (!s.isBlank() && GameHelpers.effect(s.trim()) != null) pool.add(s.trim());
        if (pool.isEmpty()) return;
        String chosen = pool.get(level.getRandom().nextInt(pool.size()));
        int min = Math.min(context.getInt("min_duration"), context.getInt("max_duration"));
        int max = Math.max(context.getInt("min_duration"), context.getInt("max_duration"));
        int duration = min + level.getRandom().nextInt(max - min + 1);
        MobEffectInstance effect = GameHelpers.effectInstance(chosen, duration, context.getInt("amplifier"));
        if (effect != null) {
            living.addEffect(effect);
            context.worldState().set(world, key, true);
        }
    }

    @Override public void onDisable(ModifierContext ctx) {
        if (context != null) context.worldState().clearPrefix("ability:");
        context = null;
    }
}
