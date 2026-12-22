package com.chaosengine.effects.entities;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

/** Mobs detonate when killed. */
public final class ExplodeOnDeathModifier extends BaseModifier {
    private ModifierContext context;

    public ExplodeOnDeathModifier() {
        super("explode_on_death", "Explode On Death",
                "Mobs explode when they die.", "Entities");
        param(ParameterSpec.builder("probability", ParameterSpec.Type.DOUBLE, 0.3)
                .label("Explosion chance").range(0.0, 1.0).build());
        param(ParameterSpec.builder("radius", ParameterSpec.Type.DOUBLE, 2.0)
                .label("Explosion radius").range(0.1, 20.0).build());
        param(ParameterSpec.builder("damage_blocks", ParameterSpec.Type.BOOLEAN, true)
                .label("Damage blocks").description("When false the explosion is visual/entity-only")
                .build());
        modify("world.explosion");
        read("entity.death");
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; }

    @Override public void onEntityDeath(ServerLevel level, LivingEntity victim,
                                        DamageSource source, net.minecraft.server.level.ServerPlayer killer) {
        if (context == null || !(victim instanceof Mob)) return;
        if (level.getRandom().nextDouble() > context.getDouble("probability")) return;
        Level.ExplosionInteraction interaction = context.getBool("damage_blocks")
                ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE;
        level.explode(victim, victim.getX(), victim.getY() + 0.5, victim.getZ(),
                (float) context.getDouble("radius"), interaction);
    }

    @Override public void onDisable(ModifierContext ctx) { context = null; }
}
