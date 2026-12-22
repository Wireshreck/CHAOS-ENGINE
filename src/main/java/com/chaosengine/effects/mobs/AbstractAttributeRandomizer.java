package com.chaosengine.effects.mobs;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Base for modifiers that randomise a numeric mob attribute and restore it on disable. */
public abstract class AbstractAttributeRandomizer extends BaseModifier {
    private final Holder<Attribute> attribute;
    private final Map<UUID, Double> originals = new HashMap<>();
    private final String system;
    protected ModifierContext context;
    private MinecraftServer server;
    private boolean scheduled;

    protected AbstractAttributeRandomizer(String id, String name, String description, String category,
                                          Holder<Attribute> attribute, double defaultMin,
                                          double defaultMax, String system) {
        super(id, name, description, category);
        this.attribute = attribute;
        this.system = system;
        param(ParameterSpec.builder("min_value", ParameterSpec.Type.DOUBLE, defaultMin)
                .label("Minimum value").range(0.0, 1000.0).build());
        param(ParameterSpec.builder("max_value", ParameterSpec.Type.DOUBLE, defaultMax)
                .label("Maximum value").range(0.01, 10000.0).build());
        param(ParameterSpec.builder("interval_ticks", ParameterSpec.Type.INTEGER, 600)
                .label("Randomisation interval").range(20, 72000).build());
        param(ParameterSpec.builder("affected_types", ParameterSpec.Type.STRING, "")
                .label("Affected entity types").guiControl("searchable_selector").build());
        modify(system);
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; this.scheduled = false; }

    @Override public void onServerTick(MinecraftServer s) {
        server = s;
        if (scheduled || context == null) return;
        scheduled = true;
        int interval = context.getInt("interval_ticks");
        context.scheduler().schedule(context.modifierId(), "reroll", interval, interval, this::reroll);
    }

    private void reroll() {
        if (server == null || context == null) return;
        double min = Math.min(context.getDouble("min_value"), context.getDouble("max_value"));
        double max = Math.max(context.getDouble("min_value"), context.getDouble("max_value"));
        String types = context.getString("affected_types");
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof Mob mob)) continue;
                if (!com.chaosengine.effects.GameHelpers.idMatches(types,
                        net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString())) continue;
                AttributeInstance instance = mob.getAttribute(attribute);
                if (instance == null) continue;
                originals.putIfAbsent(mob.getUUID(), instance.getBaseValue());
                instance.setBaseValue(min + level.getRandom().nextDouble() * (max - min));
            }
        }
    }

    @Override public void onDisable(ModifierContext ctx) {
        if (context != null) context.scheduler().cancel(context.modifierId());
        if (server != null) {
            for (Map.Entry<UUID, Double> e : originals.entrySet()) {
                for (ServerLevel level : server.getAllLevels()) {
                    Entity entity = level.getEntity(e.getKey());
                    if (entity instanceof Mob mob) {
                        AttributeInstance i = mob.getAttribute(attribute);
                        if (i != null) i.setBaseValue(e.getValue());
                        break;
                    }
                }
            }
        }
        originals.clear();
        scheduled = false;
        server = null;
        context = null;
    }
}
