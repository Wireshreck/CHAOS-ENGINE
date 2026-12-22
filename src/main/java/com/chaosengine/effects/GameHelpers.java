package com.chaosengine.effects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import net.minecraft.util.RandomSource;
import java.util.Random;
import java.util.Set;

/** Small shared operations used by the concrete modifiers. */
public final class GameHelpers {
    private GameHelpers() {}

    public static EntityType<?> entityType(String id) {
        if (id == null || id.isBlank()) return null;
        Identifier identifier = Identifier.tryParse(id.contains(":") ? id : "minecraft:" + id);
        return identifier == null ? null : BuiltInRegistries.ENTITY_TYPE.getValue(identifier);
    }

    public static Holder<MobEffect> effect(String id) {
        if (id == null || id.isBlank()) return null;
        Identifier identifier = Identifier.tryParse(id.contains(":") ? id : "minecraft:" + id);
        if (identifier == null) return null;
        net.minecraft.world.effect.MobEffect effectObj = BuiltInRegistries.MOB_EFFECT.getValue(identifier);
        return effectObj == null ? null : net.minecraft.core.Holder.direct(effectObj);
    }

    public static MobEffectInstance effectInstance(String id, int duration, int amplifier) {
        Holder<MobEffect> effect = effect(id);
        return effect == null ? null : new MobEffectInstance(effect,
                Math.max(1, duration), Math.max(0, Math.min(255, amplifier)));
    }

    /** Spawns a fresh entity, returning null when the type is unknown or creation fails. */
    public static Entity spawn(ServerLevel level, EntityType<?> type, Vec3 pos) {
        if (type == null) return null;
        Entity entity = type.create(level, EntitySpawnReason.EVENT);
        if (entity == null) return null;
        entity.setPos(pos);
        return level.addFreshEntity(entity) ? entity : null;
    }

    public static void teleport(ServerPlayer player, Vec3 pos) {
        player.teleportTo(player.level(), pos.x, pos.y, pos.z,
                Set.of(), player.getYRot(), player.getXRot(), false);
    }

    /** Comma/space separated id list. An empty list matches everything. */
    public static boolean idMatches(String list, String id) {
        if (list == null || list.isBlank()) return true;
        String needle = id.toLowerCase(Locale.ROOT);
        for (String entry : list.toLowerCase(Locale.ROOT).split("[,;\\s]+")) {
            if (entry.isEmpty()) continue;
            if (entry.equals(needle) || needle.endsWith(":" + entry)) return true;
        }
        return false;
    }

    public static Vec3 offset(BlockPos pos, RandomSource random, double radius) {
        return new Vec3(pos.getX() + 0.5 + (random.nextDouble() - 0.5) * radius * 2,
                pos.getY() + 1.5 + random.nextDouble(),
                pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * radius * 2);
    }
}
