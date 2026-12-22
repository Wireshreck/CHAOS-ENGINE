package com.chaosengine.effects.mobs;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import com.chaosengine.effects.GameHelpers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/** Applies a chosen potion effect to all mobs periodically. */
public abstract class MobEffectModifier extends BaseModifier {
    private final String effectId;
    protected ModifierContext context;
    private boolean scheduled;

    protected MobEffectModifier(String id, String name, String description, String effectId) {
        super(id, name, description, "Mobs");
        this.effectId = effectId;
        param(ParameterSpec.builder("duration", ParameterSpec.Type.INTEGER, 1200)
                .label("Effect duration (ticks)").range(20, 720000).build());
        param(ParameterSpec.builder("amplifier", ParameterSpec.Type.INTEGER, 0)
                .label("Amplifier").range(0, 10).build());
        param(ParameterSpec.builder("interval_ticks", ParameterSpec.Type.INTEGER, 200)
                .label("Reapply interval").range(20, 72000).build());
        modify("entity.effects");
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; this.scheduled = false; }

    @Override public void onServerTick(MinecraftServer server) {
        if (scheduled || context == null) return;
        scheduled = true;
        int interval = context.getInt("interval_ticks");
        context.scheduler().schedule(context.modifierId(), "apply", interval, 0, () -> apply(server));
    }

    private void apply(MinecraftServer server) {
        if (context == null) return;
        MobEffectInstance effect = GameHelpers.effectInstance(effectId,
                context.getInt("duration"), context.getInt("amplifier"));
        if (effect == null) return;
        for (ServerLevel level : server.getAllLevels())
            for (Entity entity : level.getAllEntities())
                if (entity instanceof Mob mob) mob.addEffect(new MobEffectInstance(effect));
    }

    @Override public void onDisable(ModifierContext ctx) {
        if (context != null) context.scheduler().cancel(context.modifierId());
        scheduled = false;
        context = null;
    }
}
