// MainChaosScreen.java - the primary dashboard (MC 26.3)
package com.chaosengine.client.gui;

import com.chaosengine.ChaosEngine;
import com.chaosengine.core.CompatibilityEngine;
import com.chaosengine.core.ModifierManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class MainChaosScreen extends ChaosScreen {

    private final java.util.function.Consumer<String> snackbars;
    private int modifierCount, activeCount, presetCount;
    private String currentMode, currentWorld, currentDifficulty;

    public MainChaosScreen(Component title, Screen parent) {
        super(title, parent);
        snackbars = msg -> client.notify(msg);
    }

    @Override
    protected void buildWidgets() {
        super.buildWidgets();
        refreshState();
        int y = contentY;
        buildInfoPanel(y);
        y += 110;
        buildActions(y);
    }

    private void buildInfoPanel(int y) {
        int x = contentX, w = contentW;
        int ry = y;
        addLabel(x, ry, w / 2 - 4, 12, Component.literal("Active Modifiers"), 0xFFB0B0B0);
        addValue(x + w / 2, ry, w / 2 - 4, 12, String.valueOf(activeCount), 0xFF50E650);
        ry += 22;
        addLabel(x + 120, ry, w / 2 - 4, 12, Component.literal("Registered Modifiers"), 0xFFB0B0B0);
        addValue(x + w / 2 + 120, ry, w / 2 - 4, 12, String.valueOf(modifierCount), 0xFFD0D020);
        ry += 22;
        addLabel(x, ry, w / 2 - 4, 12, Component.literal("Challenge Presets"), 0xFFB0B0B0);
        addValue(x + w / 2, ry, w / 2 - 4, 12, String.valueOf(presetCount), 0xFF50E6E6);
        ry += 22;
        addLabel(x + 120, ry, w / 2 - 4, 12, Component.literal("Compatibility Mode"), 0xFFB0B0B0);
        addValue(x + w / 2 + 120, ry, w / 2 - 4, 12, currentMode, 0xFFD0A020);
        ry += 22;
        addLabel(x, ry, w / 2 - 4, 12, Component.literal("World"), 0xFFB0B0B0);
        addValue(x + w / 2, ry, w / 2 - 4, 12, currentWorld, 0xFF9060E0);
        ry += 22;
        addLabel(x + 120, ry, w / 2 - 4, 12, Component.literal("Difficulty"), 0xFFB0B0B0);
        addValue(x + w / 2 + 120, ry, w / 2 - 4, 12, currentDifficulty, 0xFF50E650);
    }

    private void addValue(int x, int y, int w, int h, String text, int color) {
        addText(x, y, w, h, Component.literal(text), font, false);
    }

    private void buildActions(int y) {
        int x = contentX, w = contentW, cx = x + w / 2;
        addButton(cx - 80, y, 160, 20, Component.literal("Open Challenge Browser"), b -> selectTab(1)); y += 24;
        addButton(cx - 80, y, 160, 20, Component.literal("New Custom Challenge"), b -> selectTab(2)); y += 24;
        addButton(cx - 80, y, 160, 20, Component.literal("Generate Random Challenge"), b -> selectTab(3)); y += 24;
        addButton(cx - 80, y, 160, 20, Component.literal("Active Modifiers"), b -> selectTab(4)); y += 24;
        addButton(cx - 80, y, 160, 20, Component.literal("Compatibility"), b -> selectTab(5)); y += 24;
        addButton(cx - 80, y, 160, 20, Component.literal("Configuration"), b -> selectTab(6)); y += 24;
        addButton(cx - 80, y, 160, 20, Component.literal("About"), b -> selectTab(7));
    }

    private void refreshState() {
        ModifierManager mgr = ChaosEngine.getModifierManager();
        this.modifierCount = mgr == null ? 0 : mgr.activeCount();
        this.activeCount = mgr == null ? 0 : mgr.activeCount();
        this.presetCount = ChaosEngine.getPresetRegistry() == null ? 0 : ChaosEngine.getPresetRegistry().size();
        CompatibilityEngine engine = ChaosEngine.getCompatibilityEngine();
        this.currentMode = "SMART";
        this.currentWorld = currentWorld();
        this.currentDifficulty = "Normal";
    }

    private String currentWorld() {
        Minecraft mc = Minecraft.getInstance();
        return "None";
    }

    @Override
    protected List<String> navTabs() {
        return List.of("Dashboard", "Challenges", "Builder", "Random", "Active", "Compat", "Config", "About");
    }

    @Override
    protected void switchTab(int i) {
        switch (i) {
            case 0 -> {}
            case 1 -> switchScreen(new ChallengeBrowserScreen(title, parent));
            case 2 -> switchScreen(new ChallengeBuilderScreen(title, parent));
            case 3 -> switchScreen(new RandomChallengeScreen(title, parent));
            case 4 -> switchScreen(new ActiveModifiersScreen(title, parent));
            case 5 -> switchScreen(new CompatibilityScreen(title, parent));
            case 6 -> switchScreen(new ConfigurationScreen(title, parent));
            case 7 -> switchScreen(new AboutScreen(title, parent));
            default -> {}
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = guiLeft, y = guiTop + 44;
        g.fill(x, y, x + WINDOW_W, y + 2, 0xFFE6A8A8);
        g.centeredText(font, "A modular challenge and world-modification engine", width / 2, y + 2, 0xFFE6A8A8);
    }
}
