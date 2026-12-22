package com.chaosengine.effects.player;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Cancels fall damage for players (or all living entities). */
public final class NoFallDamageModifier extends BaseModifier {
    private ModifierContext context;

    public NoFallDamageModifier() {
        super("no_fall_damage", "No Fall Damage",
                "Fall damage no longer affects players.", "Player");
        param(ParameterSpec.builder("affect_all_entities", ParameterSpec.Type.BOOLEAN, false)
                .label("Affect all entities").build());
        modify("player.damage", "entity.damage");
        read("damage.type");
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; }

    @Override public boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {
        if (context == null || !source.is(DamageTypeTags.IS_FALL)) return true;
        return !(entity instanceof Player) && !context.getBool("affect_all_entities");
    }

    @Override public void onDisable(ModifierContext ctx) { context = null; }
}
