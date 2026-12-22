// ChaosEngineClientInitializer.java - client-side setup: keybinds + client API façade (MC 26.3)
package com.chaosengine.client;

import com.chaosengine.ChaosEngine;
import com.chaosengine.command.ChaosCommandRegistrar;
import com.chaosengine.client.gui.MainChaosScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ChaosEngineClientInitializer implements ClientModInitializer {

    private static KeyMapping openKey;
    private static KeyMapping debugKey;

    @Override
    public void onInitializeClient() {
        installOpenKeybind();
        installOpenKeyTickHandler();
        installClientApi();
        installDebugKeybind();
    }

    private void installOpenKeybind() {
        openKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.chaosengine.open",
                        InputConstants.Type.KEYBOARD,
                        InputConstants.KEY_C,
                        KeyMapping.Category.MISC));
    }

    private void installClientApi() {
        var api = new DefaultChaosEngineClient();
        ChaosEngine.setClientApi(api);
        ChaosCommandRegistrar.wireClientApi(api);
    }

    private void installDebugKeybind() {
        debugKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.chaosengine.debug",
                        InputConstants.Type.KEYBOARD,
                        InputConstants.KEY_G,
                        KeyMapping.Category.DEBUG));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (debugKey.consumeClick()) {
                var mgr = ChaosEngine.getModifierManager();
                var ids = mgr == null ? List.of() : mgr.activeIds();
                var api = ChaosEngine.getClientApi();
                if (api != null) {
                    api.notify("CHAOS ENGINE debug: " + ids.size() + " active modifiers");
                }
            }
        });
    }

    private void installOpenKeyTickHandler() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            openIfKeyPressed(client);
        });
    }

    /**
     * Opens the main screen when the key is pressed. Called from tick and from command.
     */
    public static void openIfKeyPressed(Minecraft client) {
        if (openKey.consumeClick()) {
            client.execute(() -> client.gui.setScreen(
                    new MainChaosScreen(Component.literal("CHAOS ENGINE"), client.gui.screen())));
        }
    }
}
