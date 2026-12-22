package com.chaosengine.effects.items;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import com.chaosengine.effects.GameHelpers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** Using any item applies a random potion effect to the player. */
public final class RandomItemEffectModifier extends BaseModifier {
    private static final String POSITIVE = "speed,haste,strength,jump_boost,regeneration,resistance,fire_resistance,night_vision,invisibility,slow_falling,luck";
    private static final String NEGATIVE = "slowness,mining_fatigue,weakness,nausea,hunger,poison,wither,blindness,unluck,darkness";
    private ModifierContext context;

    public RandomItemEffectModifier() {
        super("random_item_effects", "Random Item Effects",
                "Every item you use grants a random potion effect.", "Items");
        param(ParameterSpec.builder("probability", ParameterSpec.Type.DOUBLE, 1.0)
                .label("Effect chance").range(0.0, 1.0).build());
        param(ParameterSpec.builder("positive_pool", ParameterSpec.Type.STRING, POSITIVE)
                .label("Positive effects").guiControl("searchable_selector").build());
        param(ParameterSpec.builder("negative_pool", ParameterSpec.Type.STRING, NEGATIVE)
                .label("Negative effects").guiControl("searchable_selector").build());
        param(ParameterSpec.builder("include_negative", ParameterSpec.Type.BOOLEAN, true)
                .label("Include negative effects").build());
        param(ParameterSpec.builder("min_duration", ParameterSpec.Type.INTEGER, 200)
                .label("Minimum duration (ticks)").range(1, 720000).build());
        param(ParameterSpec.builder("max_duration", ParameterSpec.Type.INTEGER, 1200)
                .label("Maximum duration (ticks)").range(1, 1440000).build());
        param(ParameterSpec.builder("min_amplifier", ParameterSpec.Type.INTEGER, 0)
                .label("Minimum amplifier").range(0, 10).build());
        param(ParameterSpec.builder("max_amplifier", ParameterSpec.Type.INTEGER, 1)
                .label("Maximum amplifier").range(0, 10).build());
        modify("player.effects");
        read("item.use");
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; }

    @Override public void onItemUse(ServerPlayer player, Level level, InteractionHand hand) {
        if (context == null || player.getMainHandItem().isEmpty()) return;
        if (level.getRandom().nextDouble() > context.getDouble("probability")) return;

        List<String> pool = new ArrayList<>();
        for (String s : context.getString("positive_pool").split("[,;\\s]+"))
            if (!s.isBlank() && GameHelpers.effect(s.trim()) != null) pool.add(s.trim());
        if (context.getBool("include_negative"))
            for (String s : context.getString("negative_pool").split("[,;\\s]+"))
                if (!s.isBlank() && GameHelpers.effect(s.trim()) != null) pool.add(s.trim());
        if (pool.isEmpty()) return;

        String chosen = pool.get(level.getRandom().nextInt(pool.size()));
        int dMin = Math.min(context.getInt("min_duration"), context.getInt("max_duration"));
        int dMax = Math.max(context.getInt("min_duration"), context.getInt("max_duration"));
        int aMin = Math.min(context.getInt("min_amplifier"), context.getInt("max_amplifier"));
        int aMax = Math.max(context.getInt("min_amplifier"), context.getInt("max_amplifier"));
        int duration = dMin + level.getRandom().nextInt(dMax - dMin + 1);
        int amplifier = aMin + level.getRandom().nextInt(aMax - aMin + 1);
        MobEffectInstance effect = GameHelpers.effectInstance(chosen, duration, amplifier);
        if (effect != null) {
            player.addEffect(effect);
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "Chaos effect: " + chosen + " " + (amplifier + 1)));
        }
    }

    @Override public void onDisable(ModifierContext ctx) { context = null; }
}
