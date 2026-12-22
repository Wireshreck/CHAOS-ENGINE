// ActiveModifiersScreen.java - active modifiers display (MC 26.3)
package com.chaosengine.client.gui;

import com.chaosengine.client.ChaosEngineClient;
import com.chaosengine.ChaosEngine;
import com.chaosengine.core.Modifier;
import com.chaosengine.core.ModifierManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class ActiveModifiersScreen extends ChaosScreen {

    private final java.util.function.Consumer<String> snackbars;
    private String selectedId = "";
    private ScrollableList list;

    public ActiveModifiersScreen(Component title, Screen parent) {
        super(title, parent);
        snackbars = msg -> client.notify(msg);
    }

    @Override
    protected void buildWidgets() {
        super.buildWidgets();
        int y = contentY;
        addLabel(contentX, y, contentW / 2, 18, Component.literal("Active modifiers"), 0xFFB0B0B0);
        addText(contentX + contentW / 2, y, contentW / 2, 18, Component.literal("0"), font, false);
        y += 24;
        list = new ScrollableList(entry -> {
            if (entry instanceof ActiveEntry ae) {
                selectedId = ae.id;
                snackbars.accept("Selected: " + (ae.mod == null ? ae.id : ae.mod.displayName()));
            }
        });
        list.setBounds(contentX, y, contentW, contentH - 48);
        addRenderableWidget(list);
        addButton(contentX, y + contentH - 48 + 6, 160, 20, Component.literal("Disable All"), b -> onDisableAll());
    }

    private void onDisableAll() {
        ModifierManager mgr = ChaosEngine.getModifierManager();
        if (mgr == null) {
            snackbars.accept("Engine not available.");
            return;
        }
        mgr.stop();
        snackbars.accept("All active modifiers disabled.");
        refreshList();
    }

    private void refreshList() {
        ModifierManager mgr = ChaosEngine.getModifierManager();
        if (mgr == null) {
            list.setEntries(List.of());
            return;
        }
        List<ScrollableList.Entry> entries = new ArrayList<>();
        for (String id : mgr.activeIds()) {
            Modifier m = ChaosEngine.getModifierRegistry() == null ? null : ChaosEngine.getModifierRegistry().get(id);
            entries.add(new ActiveEntry(id, m));
        }
        list.setEntries(entries);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        refreshList();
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
            case 4 -> {}
            case 5 -> switchScreen(new CompatibilityScreen(title, parent));
            case 6 -> switchScreen(new ConfigurationScreen(title, parent));
            case 7 -> switchScreen(new AboutScreen(title, parent));
            default -> {}
        }
    }

    private static final class ActiveEntry implements ScrollableList.Entry {
        private final String id;
        private final Modifier mod;

        ActiveEntry(String id, Modifier mod) {
            this.id = id;
            this.mod = mod;
        }

        @Override
        public String label() {
            return mod == null ? id : mod.displayName();
        }

        @Override
        public String subtitle() {
            return mod == null ? "" : mod.category();
        }

        @Override
        public void render(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean selected, boolean focused) {
            g.fill(x, y, x + w, y + h, focused ? 0x40000000 : 0x20000000);
            g.fill(x, y, x + (selected ? 6 : 0), y + h, 0xFFE6A8A8);
            g.text(Minecraft.getInstance().font, label(), x + 6, y + 6, 0xFFE6A8A8);
            g.text(Minecraft.getInstance().font, subtitle(), x + w - 120, y + 6, 0xFFB0B0B0);
        }

        @Override
        public boolean isDisabled() {
            return mod == null;
        }

        @Override
        public void onClick() {
        }

        @Override
        public Component tooltip() {
            return Component.literal("Active modifier: " + label());
        }
    }
}
