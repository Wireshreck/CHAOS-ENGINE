// DefaultChaosEngineClient.java - mirrors server state for the GUI and commands
package com.chaosengine.client;

import com.chaosengine.ChaosEngine;
import com.chaosengine.core.CompatibilityEngine;
import com.chaosengine.core.ConfigurationManager;
import com.chaosengine.core.Modifier;
import com.chaosengine.preset.Challenge;
import com.chaosengine.preset.ChallengeBuilder;
import com.chaosengine.preset.PresetRegistry;
import com.chaosengine.preset.RandomChallengeGenerator;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Collections;

/** Default implementation that pulls from the server-side entrypoint where present. */
public final class DefaultChaosEngineClient implements ChaosEngineClient {
    @Override
    public void openMainScreen() {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || client.getWindow() == null) return;
        client.execute(() -> client.gui.setScreen(
                new com.chaosengine.client.gui.MainChaosScreen(
                        net.minecraft.network.chat.Component.literal("CHAOS ENGINE"),
                        client.gui.screen())));
    }
    @Override
    public void openChallengeBrowserScreen() {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || client.getWindow() == null) return;
        client.execute(() -> client.gui.setScreen(
                new com.chaosengine.client.gui.ChallengeBrowserScreen(
                        net.minecraft.network.chat.Component.literal("CHAOS ENGINE - Challenge Browser"),
                        client.gui.screen())));
    }
    @Override
    public void openChallengeBuilderScreen() {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || client.getWindow() == null) return;
        client.execute(() -> client.gui.setScreen(
                new com.chaosengine.client.gui.ChallengeBuilderScreen(
                        net.minecraft.network.chat.Component.literal("CHAOS ENGINE - Challenge Builder"),
                        client.gui.screen())));
    }
    @Override
    public void openRandomGeneratorScreen() {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || client.getWindow() == null) return;
        client.execute(() -> client.gui.setScreen(
                new com.chaosengine.client.gui.RandomChallengeScreen(
                        net.minecraft.network.chat.Component.literal("CHAOS ENGINE - Random Generator"),
                        client.gui.screen())));
    }
    @Override
    public void openActiveModifiersScreen() {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || client.getWindow() == null) return;
        client.execute(() -> client.gui.setScreen(
                new com.chaosengine.client.gui.ActiveModifiersScreen(
                        net.minecraft.network.chat.Component.literal("CHAOS ENGINE - Active Modifiers"),
                        client.gui.screen())));
    }
    @Override
    public void openCompatibilityScreen() {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || client.getWindow() == null) return;
        client.execute(() -> client.gui.setScreen(
                new com.chaosengine.client.gui.CompatibilityScreen(
                        net.minecraft.network.chat.Component.literal("CHAOS ENGINE - Compatibility"),
                        client.gui.screen())));
    }
    @Override
    public void openConfigurationScreen() {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || client.getWindow() == null) return;
        client.execute(() -> client.gui.setScreen(
                new com.chaosengine.client.gui.ConfigurationScreen(
                        net.minecraft.network.chat.Component.literal("CHAOS ENGINE - Configuration"),
                        client.gui.screen())));
    }
    @Override
    public void openAboutScreen() {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || client.getWindow() == null) return;
        client.execute(() -> client.gui.setScreen(
                new com.chaosengine.client.gui.AboutScreen(
                        net.minecraft.network.chat.Component.literal("CHAOS ENGINE - About"),
                        client.gui.screen())));
    }
    @Override
    public PresetRegistry presetRegistry() {
        PresetRegistry r = ChaosEngine.getPresetRegistry();
        return r == null ? new PresetRegistry(ChaosEngine.getConfigurationManager()) : r;
    }
    @Override
    public Collection<Modifier> modifiers() {
        var r = ChaosEngine.getModifierRegistry();
        return r == null ? Collections.emptyList() : r.all();
    }
    @Override
    public List<String> activeModifierIds() {
        var m = ChaosEngine.getModifierManager();
        return m == null ? List.of() : m.activeIds();
    }
    @Override
    public List<Challenge> activeChallenges() { return List.of(); }
    @Override
    public CompatibilityEngine compatibilityEngine() {
        var e = ChaosEngine.getCompatibilityEngine();
        return e == null ? new CompatibilityEngine(ChaosEngine.getModifierRegistry()) : e;
    }
    @Override
    public Map<String, Map<String, Object>> modifierParameters() {
        var m = ChaosEngine.getModifierManager();
        Map<String, Map<String, Object>> out = new java.util.LinkedHashMap<>();
        if (m == null) return out;
        for (String id : m.activeIds()) {
            Modifier mod = ChaosEngine.getModifierRegistry().get(id);
            if (mod != null) out.put(id, mod.parameters().stream().collect(
                    java.util.stream.Collectors.toMap(p -> p.key(), p -> p.defaultValue())));
        }
        return out;
    }
    @Override
    public ChallengeBuilder challengeBuilder() { return ChaosEngine.getChallengeBuilder(); }
    @Override
    public RandomChallengeGenerator randomGenerator() { return ChaosEngine.getRandomGenerator(); }
    @Override
    public ConfigurationManager configurationManager() { return ChaosEngine.getConfigurationManager(); }
    @Override
    public void notify(String msg) {
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        if (client == null || client.getWindow() == null) return;
        client.execute(() -> {
            ChaosEngine.LOG.info(msg);
            if (client.player != null) {
                try {
                    java.lang.reflect.Method m = client.player.getClass().getMethod(
                            "sendMessage", net.minecraft.network.chat.Component.class);
                    m.invoke(client.player, net.minecraft.network.chat.Component.literal(msg));
                } catch (Exception e) {
                    // fallback: message logged only
                }
            }
        });
    }
}
