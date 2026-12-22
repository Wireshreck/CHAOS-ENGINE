package com.chaosengine.effects.mobs;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import com.chaosengine.effects.GameHelpers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;



/** Damaged mobs split into additional copies, respecting a per-entity cooldown. */
public final class DuplicateOnDamageModifier extends BaseModifier {
    private ModifierContext context;

    public DuplicateOnDamageModifier() {
        super("duplicate_on_damage", "Duplicate On Damage",
                "Mobs create copies of themselves when damaged.", "Mobs");
        param(ParameterSpec.builder("probability", ParameterSpec.Type.DOUBLE, 0.25)
                .label("Duplicate chance").range(0.0, 1.0).build());
        param(ParameterSpec.builder("copies", ParameterSpec.Type.INTEGER, 1)
                .label("Copies per hit").range(1, 8).build());
        param(ParameterSpec.builder("cooldown_ticks", ParameterSpec.Type.INTEGER, 100)
                .label("Per-entity cooldown").range(0, 72000).build());
        param(ParameterSpec.builder("exclude_bosses", ParameterSpec.Type.BOOLEAN, true)
                .label("Exclude bosses").build());
        modify("entity.spawn", "entity.health");
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; }

    @Override public void onAfterDamage(ServerLevel level, LivingEntity entity,
                                        DamageSource source, float amount, float original) {
        if (context == null || !(entity instanceof Mob mob) || amount <= 0) return;
        if (context.getBool("exclude_bosses") && entity.getAttribute(
                net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH) != null
                && entity.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH) > 100)
            return;
        if (level.getRandom().nextDouble() > context.getDouble("probability")) return;

        String world = String.valueOf(level.getSeed());
        String key = "duplicate:" + entity.getUUID();
        long now = context.scheduler().currentTick();
        Object last = context.worldState().get(world, key, -1L);
        if (last instanceof Long l && now - l < context.getInt("cooldown_ticks")) return;
        context.worldState().set(world, key, now);

        var random = level.getRandom();
        int copies = context.getInt("copies");
        for (int i = 0; i < copies; i++) {
            Vec3 pos = new Vec3(mob.getX() + (random.nextDouble() - 0.5) * 2,
                    mob.getY() + random.nextDouble(), mob.getZ() + (random.nextDouble() - 0.5) * 2);
            Entity copy = GameHelpers.spawn(level, mob.getType(), pos);
            if (copy instanceof Mob copyMob) {
                copyMob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
                if (copyMob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH) != null)
                    copyMob.setHealth(Math.max(1.0f, amount));
            }
        }
    }

    @Override public void onDisable(ModifierContext ctx) {
        if (context != null) context.worldState().clearPrefix("duplicate:");
        context = null;
    }
}
