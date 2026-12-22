package com.chaosengine.effects.mobs;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Assigns every mob a random movement speed, re-rolling on a configurable
 * interval. Original values are restored when the modifier is disabled.
 */
public final class RandomMobSpeedModifier extends BaseModifier {
    private final Map<UUID, Double> originals = new HashMap<>();
    private ModifierContext context;
    private MinecraftServer server;
    private boolean scheduled;

    public RandomMobSpeedModifier() {
        super("random_mob_speed", "Random Mob Speed",
                "Every mob gets a random movement speed, re-rolled periodically.", "Mobs");
        param(ParameterSpec.builder("min_speed", ParameterSpec.Type.DOUBLE, 0.08)
                .label("Minimum speed").description("Lowest movement speed multiplier")
                .range(0.01, 5.0).build());
        param(ParameterSpec.builder("max_speed", ParameterSpec.Type.DOUBLE, 0.9)
                .label("Maximum speed").description("Highest movement speed multiplier")
                .range(0.02, 10.0).build());
        param(ParameterSpec.builder("interval_ticks", ParameterSpec.Type.INTEGER, 600)
                .label("Randomisation interval").range(20, 72000).build());
        param(ParameterSpec.builder("affected_types", ParameterSpec.Type.STRING, "")
                .label("Affected entity types").description("Comma separated ids; empty = all mobs")
                .guiControl("searchable_selector").build());
        param(ParameterSpec.builder("include_bosses", ParameterSpec.Type.BOOLEAN, false)
                .label("Include bosses").build());
        param(ParameterSpec.builder("affect_existing", ParameterSpec.Type.BOOLEAN, true)
                .label("Affect existing mobs").build());
        modify("entity.movement");
        read("entity.registry");
    }

    @Override public void onEnable(ModifierContext ctx) {
        this.context = ctx;
        this.scheduled = false;
    }

    @Override public void onServerTick(MinecraftServer s) {
        server = s;
        if (scheduled || context == null) return;
        scheduled = true;
        int interval = context.getInt("interval_ticks");
        context.scheduler().schedule(context.modifierId(), "reroll", interval, interval, this::reroll);
    }

    private void reroll() {
        if (server == null) return;
        double min = Math.min(context.getDouble("min_speed"), context.getDouble("max_speed"));
        double max = Math.max(context.getDouble("min_speed"), context.getDouble("max_speed"));
        boolean bosses = context.getBool("include_bosses");
        String types = context.getString("affected_types");
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof Mob mob)) continue;
                if (!bosses && isBoss(mob)) continue;
                if (!com.chaosengine.effects.GameHelpers.idMatches(types, entityTypeKey(mob))) continue;
                Holder<Attribute> attr = Attributes.MOVEMENT_SPEED;
                AttributeInstance instance = mob.getAttribute(attr);
                if (instance == null) continue;
                originals.putIfAbsent(mob.getUUID(), instance.getBaseValue());
                double value = min + level.getRandom().nextDouble() * (max - min);
                instance.setBaseValue(value);
            }
        }
    }

    private boolean isBoss(LivingEntity entity) {
        return entity.getAttributeValue(Attributes.MAX_HEALTH) > 100.0;
    }

    private String entityTypeKey(Entity entity) {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }

    @Override public void onDisable(ModifierContext ctx) {
        if (context != null) context.scheduler().cancel(context.modifierId());
        for (Map.Entry<UUID, Double> e : originals.entrySet()) {
            // Restoration is best-effort: the entity may have despawned.
            if (server == null) break;
            for (ServerLevel level : server.getAllLevels()) {
                Entity entity = level.getEntity(e.getKey());
                if (entity instanceof Mob mob) {
                    AttributeInstance i = mob.getAttribute(Attributes.MOVEMENT_SPEED);
                    if (i != null) i.setBaseValue(e.getValue());
                    break;
                }
            }
        }
        originals.clear();
        scheduled = false;
        server = null;
        context = null;
    }
}
