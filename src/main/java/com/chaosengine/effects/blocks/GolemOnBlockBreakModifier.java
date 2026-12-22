package com.chaosengine.effects.blocks;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import com.chaosengine.effects.GameHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Breaking a block can spawn an iron golem at that location. */
public final class GolemOnBlockBreakModifier extends BaseModifier {
    private ModifierContext context;

    public GolemOnBlockBreakModifier() {
        super("block_break_golem", "Block Break Spawns Golem",
                "Breaking blocks has a chance to spawn an iron golem.", "Blocks");
        param(ParameterSpec.builder("probability", ParameterSpec.Type.DOUBLE, 0.05)
                .label("Spawn chance").range(0.0, 1.0).build());
        param(ParameterSpec.builder("entity_type", ParameterSpec.Type.STRING, "iron_golem")
                .label("Spawned entity").guiControl("searchable_selector").build());
        param(ParameterSpec.builder("allowed_blocks", ParameterSpec.Type.STRING, "")
                .label("Allowed blocks").description("Comma separated block ids; empty = all")
                .guiControl("searchable_selector").build());
        param(ParameterSpec.builder("excluded_blocks", ParameterSpec.Type.STRING, "bedrock")
                .label("Excluded blocks").guiControl("searchable_selector").build());
        param(ParameterSpec.builder("cooldown_ticks", ParameterSpec.Type.INTEGER, 60)
                .label("Cooldown per player").range(0, 72000).build());
        modify("entity.spawn");
        read("player.block_break");
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; }

    @Override public void onBlockBreak(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state) {
        if (context == null) return;
        String blockId = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        if (!GameHelpers.idMatches(context.getString("allowed_blocks"), blockId)) return;
        if (GameHelpers.idMatches(context.getString("excluded_blocks"), blockId)
                && !context.getString("excluded_blocks").isBlank()) return;
        if (level.getRandom().nextDouble() > context.getDouble("probability")) return;

        String world = String.valueOf(level.getSeed());
        String key = "golem:" + player.getUUID();
        long now = context.scheduler().currentTick();
        Object last = context.worldState().get(world, key, -1L);
        if (last instanceof Long l && now - l < context.getInt("cooldown_ticks")) return;
        context.worldState().set(world, key, now);

        Vec3 at = new Vec3(pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5);
        Entity entity = GameHelpers.spawn(level, GameHelpers.entityType(context.getString("entity_type")), at);
        if (entity != null)
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Chaos: a guardian appears!"));
    }

    @Override public void onDisable(ModifierContext ctx) {
        if (context != null) context.worldState().clearPrefix("golem:");
        context = null;
    }
}
