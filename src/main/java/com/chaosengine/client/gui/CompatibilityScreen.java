// CompatibilityScreen.java - modifier compatibility viewer (MC 26.3)
package com.chaosengine.client.gui;

import com.chaosengine.ChaosEngine;
import com.chaosengine.core.CompatibilityEngine;
import com.chaosengine.core.Modifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class CompatibilityScreen extends ChaosScreen {
    private final java.util.function.Consumer<String> snackbars;
    private final Screen parent;
    private CompatibilityEngine.Mode currentMode = CompatibilityEngine.Mode.SMART;
    private Button strictButton, smartButton, chaosButton;
    private ScrollableList list;

    public CompatibilityScreen(Component title, Screen parent) {
        super(title, parent);
        this.parent = parent;
        snackbars = msg -> client.notify(msg);
    }

    @Override
    protected void buildWidgets() {
        super.buildWidgets();
        int y = contentY;
        int x = contentX;
        strictButton = addButton(x, y, 100, 20, Component.literal("STRICT"), b -> { currentMode = CompatibilityEngine.Mode.STRICT; refreshList(); updateModeButtons(); });
        smartButton = addButton(x + 110, y, 100, 20, Component.literal("SMART"), b -> { currentMode = CompatibilityEngine.Mode.SMART; refreshList(); updateModeButtons(); });
        chaosButton = addButton(x + 220, y, 100, 20, Component.literal("CHAOS"), b -> { currentMode = CompatibilityEngine.Mode.CHAOS; refreshList(); updateModeButtons(); });
        y += 22;
        list = new ScrollableList(entry -> {
            if (entry instanceof ModifierEntry me) snackbars.accept("Selected: " + me.m.displayName());
        });
        list.setPosition(contentX, y);
        list.setWidth(contentW);
        list.setHeight(contentH - 24);
        addRenderableWidget(list);
        refreshList();
    }

    private void updateModeButtons() {
        if (strictButton != null) strictButton.setMessage(Component.literal("STRICT"));
        if (smartButton != null) smartButton.setMessage(Component.literal("SMART"));
        if (chaosButton != null) chaosButton.setMessage(Component.literal("CHAOS"));
    }



    private void refreshList() {
        var registry = ChaosEngine.getModifierRegistry();
        if (registry == null) { list.setEntries(List.of()); return; }
        var engine = ChaosEngine.getCompatibilityEngine();
        var all = registry.all();
        List<ScrollableList.Entry> entries = new ArrayList<>();
        for (Modifier m : all) entries.add(new ModifierEntry(m, currentMode, engine));
        list.setEntries(entries);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    protected List<String> navTabs() {
        return List.of("Dashboard", "Challenges", "Builder", "Random", "Active", "Compat", "Config", "About");
    }

    @Override
    protected void switchTab(int i) {
        switch (i) {
            case 0 -> switchScreen(new MainChaosScreen(title, parent));
            case 1 -> switchScreen(new ChallengeBrowserScreen(title, parent));
            case 2 -> switchScreen(new ChallengeBuilderScreen(title, parent));
            case 3 -> switchScreen(new RandomChallengeScreen(title, parent));
            case 4 -> switchScreen(new ActiveModifiersScreen(title, parent));
            case 5 -> {}
            case 6 -> switchScreen(new ConfigurationScreen(title, parent));
            case 7 -> switchScreen(new AboutScreen(title, parent));
            default -> {}
        }
    }

    private static final class ModifierEntry implements ScrollableList.Entry {
        private final Modifier m;
        private final CompatibilityEngine engine;
        ModifierEntry(Modifier m, CompatibilityEngine.Mode mode, CompatibilityEngine engine) { this.m = m; this.engine = engine; }
        @Override public String label() { return m.displayName(); }
        @Override public String subtitle() { return m.category(); }
        @Override public void render(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean selected, boolean focused) {
            g.fill(x, y, x + w, y + h, focused ? 0x40000000 : 0x20000000);
            g.fill(x, y, x + (selected ? 6 : 0), y + h, 0xFFE6A8A8);
            g.text(Minecraft.getInstance().font, label(), x + 6, y + 6, 0xFFE6A8A8);
            g.text(Minecraft.getInstance().font, subtitle(), x + w - 120, y + 6, 0xFFB0B0B0);
            if (!m.conflicts().isEmpty()) {
                g.text(Minecraft.getInstance().font, "Conflicts: " + String.join(", ", m.conflicts()), x + 6, y + 20, 0xFFE6A8A8);
            }
        }
        @Override public boolean isDisabled() { return false; }
        @Override public void onClick() {}
        @Override public Component tooltip() { return Component.literal("Modifier: " + m.displayName()); }
    }
}
