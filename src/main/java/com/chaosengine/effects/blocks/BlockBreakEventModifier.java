package com.chaosengine.effects.blocks;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import com.chaosengine.effects.GameHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Breaking a block triggers one of several random, independent events. */
public final class BlockBreakEventModifier extends BaseModifier {
    private ModifierContext context;

    public BlockBreakEventModifier() {
        super("block_break_events", "Block Break Random Events",
                "Breaking a block triggers a random event: mob, effect, loot, explosion or teleport.", "Blocks");
        param(ParameterSpec.builder("probability", ParameterSpec.Type.DOUBLE, 0.15)
                .label("Trigger chance").range(0.0, 1.0).build());
        param(ParameterSpec.builder("events", ParameterSpec.Type.STRING,
                "spawn_mob,potion,loot,explode,teleport")
                .label("Possible events").guiControl("dropdown").build());
        param(ParameterSpec.builder("mob_pool", ParameterSpec.Type.STRING, "zombie,creeper,chicken")
                .label("Mob pool").guiControl("searchable_selector").build());
        param(ParameterSpec.builder("effect_pool", ParameterSpec.Type.STRING, "speed,regeneration,poison")
                .label("Effect pool").guiControl("searchable_selector").build());
        param(ParameterSpec.builder("loot_pool", ParameterSpec.Type.STRING, "diamond,iron_ingot, bread")
                .label("Loot pool").guiControl("searchable_selector").build());
        param(ParameterSpec.builder("explosion_radius", ParameterSpec.Type.DOUBLE, 2.0)
                .label("Explosion radius").range(0.0, 20.0).build());
        modify("entity.spawn", "player.effects", "world.explosion");
        read("player.block_break");
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; }

    @Override public void onBlockBreak(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state) {
        if (context == null || level.getRandom().nextDouble() > context.getDouble("probability")) return;
        List<String> events = new ArrayList<>();
        for (String s : context.getString("events").split("[,;\\s]+")) if (!s.isBlank()) events.add(s.trim());
        if (events.isEmpty()) return;
        String event = events.get(level.getRandom().nextInt(events.size()));
        Vec3 at = new Vec3(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5);
        switch (event) {
            case "spawn_mob" -> {
                List<String> pool = split(context.getString("mob_pool"));
                if (!pool.isEmpty()) GameHelpers.spawn(level,
                        GameHelpers.entityType(pool.get(level.getRandom().nextInt(pool.size()))), at);
            }
            case "potion" -> {
                List<String> pool = split(context.getString("effect_pool"));
                if (!pool.isEmpty()) {
                    MobEffectInstance e = GameHelpers.effectInstance(
                            pool.get(level.getRandom().nextInt(pool.size())), 600, 0);
                    if (e != null) player.addEffect(e);
                }
            }
            case "loot" -> {
                List<String> pool = split(context.getString("loot_pool"));
                if (!pool.isEmpty()) {
                    var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(
                            net.minecraft.resources.Identifier.tryParse(
                                    pool.get(level.getRandom().nextInt(pool.size()))));
                    if (item != null) level.addFreshEntity(new ItemEntity(level, at.x, at.y, at.z,
                            new ItemStack(item, 1 + level.getRandom().nextInt(3))));
                }
            }
            case "explode" -> level.explode(player, at.x, at.y, at.z,
                    (float) context.getDouble("explosion_radius"), Level.ExplosionInteraction.MOB);
            case "teleport" -> GameHelpers.teleport(player, new Vec3(at.x, at.y + 1, at.z));
            default -> context.log("Unknown event: " + event);
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Chaos event: " + event));
    }

    private static List<String> split(String raw) {
        List<String> out = new ArrayList<>();
        for (String s : raw.split("[,;\\s]+")) if (!s.isBlank()) out.add(s.trim());
        return out;
    }

    @Override public void onDisable(ModifierContext ctx) { context = null; }
}
