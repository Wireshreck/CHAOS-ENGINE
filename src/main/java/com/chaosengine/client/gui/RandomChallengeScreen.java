// RandomChallengeScreen.java - random challenge generator (MC 26.3)
package com.chaosengine.client.gui;

import com.chaosengine.client.ChaosEngineClient;
import com.chaosengine.ChaosEngine;
import com.chaosengine.core.CompatibilityEngine;
import com.chaosengine.core.Modifier;
import com.chaosengine.preset.Challenge;
import com.chaosengine.preset.ModifierActivation;
import com.chaosengine.preset.RandomChallengeGenerator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class RandomChallengeScreen extends ChaosScreen {

    private final java.util.function.Consumer<String> snackbars;
    private final RandomChallengeGenerator.Options options = new RandomChallengeGenerator.Options();
    private FocusableTextWidget countDisplay;
    private Button difficultyButton, categoryButton, negativeButton, worldButton, modeButton;
    private ScrollableList previewList;
    private Button rerollButton, saveButton, activateButton, editButton;
    private Challenge current;

    public RandomChallengeScreen(Component title, Screen parent) {
        super(title, parent);
        snackbars = msg -> client.notify(msg);
    }

    @Override
    protected void buildWidgets() {
        super.buildWidgets();
        int y = contentY;
        buildOptionsRow(y);
        y += 32;
        buildPreviewArea(y);
        y += 172;
        buildActionRow(y);
    }

    private void buildOptionsRow(int y) {
        int x = contentX, w = contentW;
        addLabel(x, y, 80, 18, Component.literal("Modifiers"), 0xFFB0B0B0);
        countDisplay = net.minecraft.client.gui.components.FocusableTextWidget.builder(Component.literal(String.valueOf(options.count)), font).build();
        countDisplay.setPosition(x + 140, y);
        countDisplay.setWidth(60);
        countDisplay.setHeight(18);
        addRenderableWidget(countDisplay);

        difficultyButton = addDropdown(x + 210, y, 120, 20, options.difficulty.name(), this::cycleDifficulty);
        categoryButton = addDropdown(x + 340, y, 120, 20, options.categories.isEmpty() ? "All" : options.categories.iterator().next(), this::cycleCategory);
        negativeButton = addToggle(x, y + 20, 120, 20, options.includeNegative, v -> {
            options.includeNegative = v;
            negativeButton.setMessage(Component.literal("Negatives: " + (v ? "ON" : "OFF")));
        });
        worldButton = addToggle(x + 210, y + 20, 120, 20, options.includeWorldModification, v -> {
            options.includeWorldModification = v;
            worldButton.setMessage(Component.literal("World mod: " + (v ? "ON" : "OFF")));
        });
        modeButton = addDropdown(x + 340, y + 20, 120, 20, options.mode.name(), this::cycleMode);
    }

    private Button addDropdown(int x, int y, int w, int h, String label, Runnable onClick) {
        return addButton(x, y, w, h, Component.literal(label), b -> onClick.run());
    }

    private Button addToggle(int x, int y, int w, int h, boolean state, java.util.function.Consumer<Boolean> onChange) {
        return addButton(x, y, w, h, Component.literal((state ? "ON" : "OFF")), b -> onChange.accept(!state));
    }

    private void cycleDifficulty() {
        List<String> diffs = List.of("EASY", "NORMAL", "HARD", "INSANITY", "COMPLETELY_RANDOM");
        int i = diffs.indexOf(options.difficulty.name());
        options.difficulty = RandomChallengeGenerator.Difficulty.valueOf(diffs.get((i + 1) % diffs.size()));
        difficultyButton.setMessage(Component.literal(options.difficulty.name()));
        regenerate();
    }

    private void cycleCategory() {
        List<String> cats = List.of("All", "Mobs", "Entities", "Blocks", "Player", "Items", "Villagers", "World", "Environment", "Crafting", "Inventory", "Dimensions", "Miscellaneous");
        String cur = options.categories.isEmpty() ? "All" : options.categories.iterator().next();
        int i = cats.indexOf(cur);
        String next = cats.get((i + 1) % cats.size());
        if (next.equals("All")) {
            options.categories.clear();
        } else {
            options.categories.clear();
            options.categories.add(next);
        }
        categoryButton.setMessage(Component.literal(next));
        regenerate();
    }

    private void cycleMode() {
        List<String> modes = List.of("STRICT", "SMART", "CHAOS");
        int i = modes.indexOf(options.mode.name());
        options.mode = CompatibilityEngine.Mode.valueOf(modes.get((i + 1) % modes.size()));
        modeButton.setMessage(Component.literal(options.mode.name()));
        regenerate();
    }

    private void buildPreviewArea(int y) {
        int x = contentX, w = contentW, listH = 150;
        previewList = new ScrollableList(entry -> {
            if (entry instanceof ModifierEntry me) {
                snackbars.accept("Selected: " + me.label());
            }
        });
        previewList.setBounds(x, y, w, listH);
        addRenderableWidget(previewList);
        addLabel(x, y + listH + 4, w, 18, Component.literal("Generated modifiers: 0"), 0xFFB0B0B0);
    }

    private void buildActionRow(int y) {
        int x = contentX, w = contentW, cx = x + w / 2;
        rerollButton = addButton(cx - 90, y, 80, 20, Component.literal("Reroll"), b -> onReroll());
        saveButton = addButton(cx - 1, y, 80, 20, Component.literal("Save"), b -> onSave());
        activateButton = addButton(cx + 78, y, 80, 20, Component.literal("Activate"), b -> onActivate());
        editButton = addButton(cx + 1, y, 80, 20, Component.literal("Edit"), b -> snackbars.accept("Edit not implemented."));
    }

    private void onReroll() {
        regenerate();
        snackbars.accept("Rerolled challenge.");
    }

    private void onSave() {
        if (current == null) {
            snackbars.accept("No challenge to save.");
            return;
        }
        String name = "Random " + options.difficulty.name();
        current.name = name;
        try {
            client.challengeBuilder().save(current);
            snackbars.accept("Saved random challenge '" + name + "'.");
        } catch (Exception e) {
            snackbars.accept("Failed to save: " + e.getMessage());
        }
    }

    private void onActivate() {
        if (current == null) {
            snackbars.accept("No challenge to activate.");
            return;
        }
        var mgr = ChaosEngine.getModifierManager();
        if (mgr == null) {
            snackbars.accept("Engine not available.");
            return;
        }
        var report = mgr.activate(current.steps, CompatibilityEngine.Mode.SMART);
        if (!report.allowed) {
            snackbars.accept("Cannot activate: " + report.summary());
            return;
        }
        snackbars.accept("Activated random challenge. " + report.summary());
    }

    private void regenerate() {
        RandomChallengeGenerator gen = client.randomGenerator();
        if (gen == null) {
            snackbars.accept("Random generator not available.");
            return;
        }
        try {
            current = gen.generate(options);
            List<ScrollableList.Entry> entries = new ArrayList<>();
            for (ModifierActivation a : current.steps) {
                Modifier m = ChaosEngine.getModifierRegistry() == null ? null : ChaosEngine.getModifierRegistry().get(a.modifierId);
                entries.add(new ModifierEntry(a, m));
            }
            previewList.setEntries(entries);
            if (countDisplay != null) {
                countDisplay.setMessage(Component.literal(String.valueOf(current.steps.size())));
            }
        } catch (Exception e) {
            snackbars.accept("Generation failed: " + e.getMessage());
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
            case 3 -> {}
            case 4 -> switchScreen(new ActiveModifiersScreen(title, parent));
            case 5 -> switchScreen(new CompatibilityScreen(title, parent));
            case 6 -> switchScreen(new ConfigurationScreen(title, parent));
            case 7 -> switchScreen(new AboutScreen(title, parent));
            default -> {}
        }
    }

    private static final class ModifierEntry implements ScrollableList.Entry {
        private final ModifierActivation a;
        private final Modifier m;

        ModifierEntry(ModifierActivation a, Modifier m) {
            this.a = a;
            this.m = m;
        }

        @Override
        public String label() {
            return m == null ? a.modifierId : m.displayName();
        }

        @Override
        public String subtitle() {
            return m == null ? "" : m.category();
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
            return false;
        }

        @Override
        public void onClick() {
        }

        @Override
        public Component tooltip() {
            return Component.literal("Modifier: " + label());
        }
    }
}
