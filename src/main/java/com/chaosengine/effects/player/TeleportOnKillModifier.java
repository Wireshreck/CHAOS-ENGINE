package com.chaosengine.effects.player;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import com.chaosengine.effects.GameHelpers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Teleports the killer to the victim's position whenever a mob dies. */
public final class TeleportOnKillModifier extends BaseModifier {
    private ModifierContext context;

    public TeleportOnKillModifier() {
        super("teleport_on_kill", "Teleport On Kill",
                "Every mob you kill teleports you to where it died.", "Player");
        param(ParameterSpec.builder("probability", ParameterSpec.Type.DOUBLE, 1.0)
                .label("Teleport chance").range(0.0, 1.0).build());
        param(ParameterSpec.builder("include_players", ParameterSpec.Type.BOOLEAN, false)
                .label("Also trigger on player kills").build());
        param(ParameterSpec.builder("vertical_offset", ParameterSpec.Type.DOUBLE, 1.0)
                .label("Vertical offset").range(0.0, 10.0).build());
        modify("player.position");
        read("entity.death");
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; }

    @Override public void onEntityDeath(ServerLevel level, LivingEntity victim,
                                        DamageSource source, ServerPlayer killer) {
        if (context == null || killer == null) return;
        if (victim instanceof ServerPlayer && !context.getBool("include_players")) return;
        if (!context.getBool("include_players") && !(victim instanceof Mob)) return;
        if (level.getRandom().nextDouble() > context.getDouble("probability")) return;
        Vec3 target = new Vec3(victim.getX(), victim.getY() + context.getDouble("vertical_offset"), victim.getZ());
        GameHelpers.teleport(killer, target);
        killer.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                "Chaos: teleported to the fallen " + victim.getType().getDescription().getString()));
    }

    @Override public void onDisable(ModifierContext ctx) { context = null; }
}
