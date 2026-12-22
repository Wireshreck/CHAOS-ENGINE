package com.chaosengine.effects.mobs;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import com.chaosengine.effects.GameHelpers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.phys.Vec3;

/** Killed mobs are replaced by a tamed wolf that guards the player. */
public final class MobArmyModifier extends BaseModifier {
    private ModifierContext context;

    public MobArmyModifier() {
        super("mob_army", "Mob Army",
                "Mobs you kill join your army as loyal guards.", "Mobs");
        param(ParameterSpec.builder("probability", ParameterSpec.Type.DOUBLE, 0.5)
                .label("Recruit chance").range(0.0, 1.0).build());
        param(ParameterSpec.builder("max_army", ParameterSpec.Type.INTEGER, 12)
                .label("Maximum army size").range(1, 100).build());
        param(ParameterSpec.builder("entity_type", ParameterSpec.Type.STRING, "wolf")
                .label("Recruit entity type").guiControl("searchable_selector").build());
        modify("entity.spawn");
        read("entity.death", "player.kills");
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; }

    @Override public void onEntityDeath(ServerLevel level, LivingEntity victim,
                                        DamageSource source, ServerPlayer killer) {
        if (context == null || killer == null || !(victim instanceof Mob)) return;
        if (level.getRandom().nextDouble() > context.getDouble("probability")) return;
        String world = String.valueOf(level.getSeed());
        String key = "army:" + killer.getUUID();
        int size = (int) context.worldState().get(world, key, 0);
        if (size >= context.getInt("max_army")) return;

        Entity entity = GameHelpers.entityType(context.getString("entity_type"))
                .create(level, EntitySpawnReason.EVENT);
        if (entity == null) return;
        Vec3 pos = new Vec3(victim.getX(), victim.getY() + 0.2, victim.getZ());
        entity.setPos(pos);
        if (entity instanceof Wolf wolf) {
            wolf.setTame(true, true);
            wolf.setOwner(killer);
        } else if (entity instanceof Mob mob) {
            mob.setPersistenceRequired();
            mob.setHomeTo(killer.blockPosition(), 24);
        }
        if (level.addFreshEntity(entity)) context.worldState().set(world, key, size + 1);
    }

    @Override public void onDisable(ModifierContext ctx) {
        if (context != null) context.worldState().clearPrefix("army:");
        context = null;
    }
}
