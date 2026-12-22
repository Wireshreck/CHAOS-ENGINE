package com.chaosengine.effects.mobs;

import net.minecraft.world.entity.ai.attributes.Attributes;

/** Gives every mob a random body scale. */
public final class RandomMobSizeModifier extends AbstractAttributeRandomizer {
    public RandomMobSizeModifier() {
        super("random_mob_size", "Random Mob Size",
                "Every mob receives a random body scale.", "Mobs",
                Attributes.SCALE, 0.5, 2.5, "entity.scale");
    }
}
