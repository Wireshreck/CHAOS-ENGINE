package com.chaosengine.effects.world;

import com.chaosengine.compatibility.ChaosBiomeHook;
import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;

/**
 * Forces every server-side biome query to return one configured biome.
 * Effects: mob spawning, weather and biome-dependent behaviour in all loaded
 * chunks. Existing chunk biome data on disk is NOT rewritten (non-destructive).
 */
public final class SingleBiomeModifier extends BaseModifier {
    private ModifierContext context;

    public SingleBiomeModifier() {
        super("single_biome", "One Biome World",
                "The entire world behaves as a single biome.", "World Generation");
        param(ParameterSpec.builder("biome_id", ParameterSpec.Type.STRING, "minecraft:desert")
                .label("Biome").description("Identifier of the biome to use everywhere")
                .guiControl("searchable_selector").build());
        modify("world.biome");
        read("world.registry");
    }

    @Override public void onEnable(ModifierContext ctx) {
        this.context = ctx;
        Identifier id = Identifier.tryParse(ctx.getString("biome_id"));
        if (id == null) {
            ctx.log("Invalid biome identifier '" + ctx.getString("biome_id") + "'; modifier not applied");
            return;
        }
        ChaosBiomeHook.setBiomeId(id.toString());
        ctx.log("World biome forced to " + id);
    }

    @Override public void onDisable(ModifierContext ctx) {
        ChaosBiomeHook.clearBiomeId();
        context = null;
    }
}
