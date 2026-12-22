package com.chaosengine.effects;

import com.chaosengine.core.ModifierRegistry;
import com.chaosengine.effects.blocks.BlockBreakEventModifier;
import com.chaosengine.effects.blocks.GolemOnBlockBreakModifier;
import com.chaosengine.effects.entities.ExplodeOnDeathModifier;
import com.chaosengine.effects.entities.RandomEntityAbilityModifier;
import com.chaosengine.effects.environment.RandomWeatherModifier;
import com.chaosengine.effects.items.RandomItemEffectModifier;
import com.chaosengine.effects.mobs.*;
import com.chaosengine.effects.player.*;
import com.chaosengine.effects.villagers.VillagerAutoWorkModifier;
import com.chaosengine.effects.world.SingleBiomeModifier;

/** Single registration point. New modifiers are added here only. */
public final class ModifierLibrary {
    private ModifierLibrary() {}

    public static void registerAll(ModifierRegistry registry) {
        // Mobs
        registry.register(new RandomMobSpeedModifier());
        registry.register(new RandomMobHealthModifier());
        registry.register(new RandomMobSizeModifier());
        registry.register(new DuplicateOnDamageModifier());
        registry.register(new MobArmyModifier());
        registry.register(new MobsInvisibleModifier());
        registry.register(new MobsGlowingModifier());
        // Entities
        registry.register(new RandomEntityAbilityModifier());
        registry.register(new ExplodeOnDeathModifier());
        // Blocks
        registry.register(new GolemOnBlockBreakModifier());
        registry.register(new BlockBreakEventModifier());
        // Player
        registry.register(new TeleportOnKillModifier());
        registry.register(new NoFallDamageModifier());
        registry.register(new PlayerSpeedModifier());
        registry.register(new PlayerScaleModifier());
        // Items
        registry.register(new RandomItemEffectModifier());
        // Villagers
        registry.register(new VillagerAutoWorkModifier());
        // World / environment
        registry.register(new SingleBiomeModifier());
        registry.register(new RandomWeatherModifier());
    }
}
