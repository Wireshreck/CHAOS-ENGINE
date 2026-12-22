package com.chaosengine.effects.villagers;

import com.chaosengine.core.ModifierContext;
import com.chaosengine.core.ParameterSpec;
import com.chaosengine.effects.BaseModifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;

/** Villagers automatically restock their trades and gain job experience. */
public final class VillagerAutoWorkModifier extends BaseModifier {
    private ModifierContext context;
    private MinecraftServer server;
    private boolean scheduled;

    public VillagerAutoWorkModifier() {
        super("villager_auto_work", "Villagers Auto Work",
                "Villagers automatically restock trades and earn experience over time.", "Villagers");
        param(ParameterSpec.builder("interval_ticks", ParameterSpec.Type.INTEGER, 600)
                .label("Work interval").range(20, 72000).build());
        param(ParameterSpec.builder("xp_per_cycle", ParameterSpec.Type.INTEGER, 1)
                .label("XP per work cycle").range(0, 100).build());
        param(ParameterSpec.builder("max_xp", ParameterSpec.Type.INTEGER, 500)
                .label("Maximum XP").range(1, 1000).build());
        modify("villager.trades", "villager.xp");
    }

    @Override public void onEnable(ModifierContext ctx) { this.context = ctx; this.scheduled = false; }

    @Override public void onServerTick(MinecraftServer s) {
        this.server = s;
        if (scheduled || context == null) return;
        scheduled = true;
        int interval = context.getInt("interval_ticks");
        context.scheduler().schedule(context.modifierId(), "work", interval, interval, this::work);
    }

    private void work() {
        if (server == null || context == null) return;
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof Villager villager)) continue;
                villager.restock();
                int xp = villager.getVillagerXp();
                if (xp < context.getInt("max_xp"))
                    villager.setVillagerXp(Math.min(context.getInt("max_xp"), xp + context.getInt("xp_per_cycle")));
            }
        }
    }

    @Override public void onDisable(ModifierContext ctx) {
        if (context != null) context.scheduler().cancel(context.modifierId());
        scheduled = false;
        server = null;
        context = null;
    }
}
