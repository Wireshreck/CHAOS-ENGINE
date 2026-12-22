package com.chaosengine.effects.environment;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/** Randomly switches rain/thunder on a configurable interval. */
public final class RandomWeatherModifier extends BaseModifier {
    private final java.util.List<ServerLevel> levels = new java.util.ArrayList<>();
    private ModifierContext context;
    private boolean scheduled;

    public RandomWeatherModifier() {
        super("random_weather", "Random Weather",
                "Weather changes randomly at regular intervals.", "Environment");
        param(ParameterSpec.builder("interval_ticks", ParameterSpec.Type.INTEGER, 2400)
                .label("Change interval").range(100, 72000).build());
        param(ParameterSpec.builder("rain_chance", ParameterSpec.Type.DOUBLE, 0.5)
                .label("Rain chance").range(0.0, 1.0).build());
        param(ParameterSpec.builder("thunder_chance", ParameterSpec.Type.DOUBLE, 0.25)
                .label("Thunder chance").range(0.0, 1.0).build());
        param(ParameterSpec.builder("affected_dimensions", ParameterSpec.Type.STRING, "overworld")
                .label("Affected dimensions").guiControl("searchable_selector").build());
        modify("world.weather");
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; this.scheduled = false; }

    @Override public void onServerTick(MinecraftServer server) {
        if (scheduled || context == null) return;
        scheduled = true;
        levels.clear();
        for (ServerLevel level : server.getAllLevels())
            if (com.chaosengine.effects.GameHelpers.idMatches(context.getString("affected_dimensions"),
                    level.dimension().identifier().toString())) levels.add(level);
        int interval = context.getInt("interval_ticks");
        context.scheduler().schedule(context.modifierId(), "weather", interval, interval, this::change);
    }

    private void change() {
        if (context == null) return;
        boolean rain = levels.get(0).getRandom().nextDouble() < context.getDouble("rain_chance");
        boolean thunder = rain && levels.get(0).getRandom().nextDouble() < context.getDouble("thunder_chance");
        for (ServerLevel level : levels) {
            int duration = context.getInt("interval_ticks") + 200;
            level.setRainLevel(rain ? 1.0f : 0.0f);
            level.setThunderLevel(thunder ? 1.0f : 0.0f);
        }
    }

    @Override public void onDisable(ModifierContext ctx) {
        if (context != null) context.scheduler().cancel(context.modifierId());
        for (ServerLevel level : levels) {
            level.setRainLevel(0.0f);
            level.setThunderLevel(0.0f);
        }
        levels.clear();
        scheduled = false;
        context = null;
    }
}
