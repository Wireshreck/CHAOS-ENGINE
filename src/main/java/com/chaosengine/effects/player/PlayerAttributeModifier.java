package com.chaosengine.effects.player;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import net.minecraft.core.Holder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Base for permanent player attribute changes with clean restoration. */
public abstract class PlayerAttributeModifier extends BaseModifier {
    private final Holder<Attribute> attribute;
    private final Map<UUID, Double> originals = new HashMap<>();
    protected ModifierContext context;
    private boolean scheduled;

    protected PlayerAttributeModifier(String id, String name, String description,
                                      Holder<Attribute> attribute, double defaultValue, String system) {
        super(id, name, description, "Player");
        this.attribute = attribute;
        param(ParameterSpec.builder("value", ParameterSpec.Type.DOUBLE, defaultValue)
                .label("Attribute value").range(0.0, 100.0).build());
        modify(system);
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; this.scheduled = false; }

    @Override public void onServerTick(MinecraftServer server) {
        this.serverRef = server;
        if (scheduled || context == null) return;
        scheduled = true;
        context.scheduler().schedule(context.modifierId(), "apply", 20, 0, () -> apply(server));
    }

    private void apply(MinecraftServer server) {
        if (context == null) return;
        double value = context.getDouble("value");
        for (ServerLevel level : server.getAllLevels()) {
            for (ServerPlayer player : level.players()) {
                AttributeInstance instance = player.getAttribute(attribute);
                if (instance == null) continue;
                originals.putIfAbsent(player.getUUID(), instance.getBaseValue());
                instance.setBaseValue(value);
            }
        }
    }

    @Override public void onDisable(ModifierContext ctx) {
        if (context != null) context.scheduler().cancel(context.modifierId());
        for (Map.Entry<UUID, Double> e : originals.entrySet()) {
            // Best effort: players may be offline at cleanup time.
            ServerPlayer p = null;
            for (ServerLevel level : serverLevels()) {
                Player candidate = level.getPlayerInAnyDimension(e.getKey());
                if (candidate instanceof ServerPlayer sp) { p = sp; break; }
            }
            if (p != null) {
                AttributeInstance i = p.getAttribute(attribute);
                if (i != null) i.setBaseValue(e.getValue());
            }
        }
        originals.clear();
        scheduled = false;
        context = null;
    }

    private Iterable<ServerLevel> serverLevels() { return serverRef == null ? java.util.List.of() : serverRef.getAllLevels(); }
    private MinecraftServer serverRef;
}
