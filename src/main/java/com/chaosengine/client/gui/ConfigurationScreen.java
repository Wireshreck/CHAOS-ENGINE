// ConfigurationScreen.java - GUI configuration editor (MC 26.3)
package com.chaosengine.client.gui;

import com.chaosengine.ChaosEngine;
import com.chaosengine.core.ChaosConfig;
import com.chaosengine.core.ConfigurationManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class ConfigurationScreen extends ChaosScreen {

    private final java.util.function.Consumer<String> snackbars;
    private final ChaosConfig config;
    private final ConfigurationManager manager;

    public ConfigurationScreen(Component title, Screen parent) {
        super(title, parent);
        snackbars = msg -> client.notify(msg);
        this.config = ChaosEngine.CONFIG;
        this.manager = ChaosEngine.getConfigurationManager();
    }

    @Override
    protected void buildWidgets() {
        super.buildWidgets();
        int y = contentY;
        y = buildCategoryRow(y, "General", List.of(
                new ConfigRow("Compatibility Mode", config.compatibilityMode, v -> config.compatibilityMode = v),
                new ConfigRow("Multiplayer Sync", String.valueOf(config.multiplayerSync), v -> config.multiplayerSync = Boolean.parseBoolean(v)),
                new ConfigRow("Verbose Logging", String.valueOf(config.verboseLogging), v -> config.verboseLogging = Boolean.parseBoolean(v))
        ));
        y += 150;
        y = buildCategoryRow(y, "Performance", List.of(
                new ConfigRow("Scheduler Budget", String.valueOf(config.schedulerBudget), v -> config.schedulerBudget = Integer.parseInt(v)),
                new ConfigRow("Max Active Modifiers", String.valueOf(config.maxActiveModifiers), v -> config.maxActiveModifiers = Integer.parseInt(v))
        ));
        y += 150;
        y = buildCategoryRow(y, "Interface", List.of(
                new ConfigRow("GUI Scale", "1.0", v -> {}),
                new ConfigRow("Notifications", "ON", v -> {})
        ));
    }

    private int buildCategoryRow(int y, String title, List<ConfigRow> entries) {
        int x = contentX, w = contentW;
        addText(x, y, w, 20, Component.literal(title), font, false);
        y += 22;
        ScrollableList list = new ScrollableList(entry -> {
            if (entry instanceof ConfigRowEntry cre) {
                snackbars.accept("Changed " + cre.e.label + " to " + cre.e.value);
            }
        });
        list.setBounds(x, y, w, 140);
        addRenderableWidget(list);
        List<ScrollableList.Entry> items = new ArrayList<>();
        for (ConfigRow e : entries) {
            items.add(new ConfigRowEntry(e));
        }
        list.setEntries(items);
        return y + 142;
    }

    private static final class ConfigRow {
        final String label;
        final String value;
        final Consumer<String> onChange;

        ConfigRow(String label, String value, Consumer<String> onChange) {
            this.label = label;
            this.value = value;
            this.onChange = onChange;
        }
    }

    private static final class ConfigRowEntry implements ScrollableList.Entry {
        private final ConfigRow e;

        ConfigRowEntry(ConfigRow e) {
            this.e = e;
        }

        @Override
        public String label() {
            return e.label;
        }

        @Override
        public String subtitle() {
            return e.value;
        }

        @Override
        public void render(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean selected, boolean focused) {
            g.fill(x, y, x + w, y + h, focused ? 0x40000000 : 0x20000000);
            g.fill(x, y, x + (selected ? 6 : 0), y + h, 0xFFE6A8A8);
            g.text(Minecraft.getInstance().font, label(), x + 6, y + 6, 0xFFE6A8A8);
            g.text(Minecraft.getInstance().font, subtitle(), x + w - 100, y + 6, 0xFFB0B0B0);
        }

        @Override
        public boolean isDisabled() {
            return false;
        }

        @Override
        public void onClick() {
            if (e.onChange != null) {
                if (e.value.equals("ON") || e.value.equals("true")) {
                    e.onChange.accept("OFF");
                } else if (e.value.equals("OFF") || e.value.equals("false")) {
                    e.onChange.accept("ON");
                } else {
                    e.onChange.accept(e.value);
                }
            }
        }

        @Override
        public Component tooltip() {
            return Component.literal(e.label);
        }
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
            case 5 -> switchScreen(new CompatibilityScreen(title, parent));
            case 6 -> {}
            case 7 -> switchScreen(new AboutScreen(title, parent));
            default -> {}
        }
    }
}
