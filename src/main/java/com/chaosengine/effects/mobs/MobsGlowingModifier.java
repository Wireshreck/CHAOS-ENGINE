package com.chaosengine.effects.mobs;

/** Every mob glows through walls. */
public final class MobsGlowingModifier extends MobEffectModifier {
    public MobsGlowingModifier() {
        super("mobs_glowing", "All Mobs Glowing",
                "Every mob is affected by glowing.", "glowing");
    }
}
