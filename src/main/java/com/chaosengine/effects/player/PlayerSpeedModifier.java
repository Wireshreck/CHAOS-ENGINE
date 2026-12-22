package com.chaosengine.effects.player;

import net.minecraft.world.entity.ai.attributes.Attributes;

/** Overrides the player's movement speed. */
public final class PlayerSpeedModifier extends PlayerAttributeModifier {
    public PlayerSpeedModifier() {
        super("player_speed", "Super Speed",
                "Players move at a configurable speed.", Attributes.MOVEMENT_SPEED, 0.5, "player.movement");
    }
}
