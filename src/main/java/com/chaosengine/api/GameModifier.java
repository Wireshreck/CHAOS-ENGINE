package com.chaosengine.api;

import com.chaosengine.core.Modifier;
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

/**
 * Game-facing extension of {@link Modifier}. Every hook has a safe no-op so a
 * modifier only implements the events it needs. All hooks run server-side.
 */
public interface GameModifier extends Modifier {
    default void onEntityDeath(ServerLevel level, LivingEntity victim, DamageSource source,
                               ServerPlayer killer) {}
    default void onAfterDamage(ServerLevel level, LivingEntity entity, DamageSource source,
                               float amount, float original) {}
    /** Return false to cancel incoming damage. */
    default boolean allowDamage(LivingEntity entity, DamageSource source, float amount) { return true; }
    default void onBlockBreak(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state) {}
    default void onEntityLoad(ServerLevel level, Entity entity) {}
    default void onItemUse(ServerPlayer player, Level level, InteractionHand hand) {}
    default void onServerTick(MinecraftServer server) {}
    default InteractionResult onAttackEntity(ServerPlayer player, Level level, InteractionHand hand,
                                             Entity target) { return InteractionResult.PASS; }
}
