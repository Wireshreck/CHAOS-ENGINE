package com.chaosengine.effects.mobs;

import net.minecraft.world.entity.ai.attributes.Attributes;

/** Gives every mob a random maximum health. */
public final class RandomMobHealthModifier extends AbstractAttributeRandomizer {
    public RandomMobHealthModifier() {
        super("random_mob_health", "Random Mob Health",
                "Every mob receives a random maximum health value.", "Mobs",
                Attributes.MAX_HEALTH, 5.0, 60.0, "entity.health");
    }
}
