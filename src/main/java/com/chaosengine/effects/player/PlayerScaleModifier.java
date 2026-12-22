package com.chaosengine.effects.player;

import net.minecraft.world.entity.ai.attributes.Attributes;

/** Resizes every player. */
public final class PlayerScaleModifier extends PlayerAttributeModifier {
    public PlayerScaleModifier() {
        super("player_scale", "Player Size",
                "Players become a configurable size.", Attributes.SCALE, 1.5, "player.scale");
    }
}
