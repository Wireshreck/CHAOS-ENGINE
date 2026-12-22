// ChallengeBrowserScreen.java - searchable challenge browser (MC 26.3)
package com.chaosengine.client.gui;

import com.chaosengine.ChaosEngine;
import com.chaosengine.core.CompatibilityEngine;
import com.chaosengine.preset.Preset;
import com.chaosengine.preset.PresetRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public final class ChallengeBrowserScreen extends ChaosScreen {
    private final Consumer<String> snackbars;
    private ScrollableList list;
    private String search = "", category = "All", difficulty = "Any", sortBy = "Name";
    private Button categoryBtn, difficultyBtn, sortBtn;
    private Button activateBtn, deactivateBtn, favoriteBtn;
    private Preset selected;

    public ChallengeBrowserScreen(Component title, Screen parent) {
        super(title, parent);
        snackbars = msg -> client.notify(msg);
    }

    @Override
    protected void buildWidgets() {
        super.buildWidgets();
        int y = contentY, x = contentX, w = contentW;
        addLabel(x, y, w, 18, Component.literal("Challenge Browser"), 0xFFE6A8A8);
        y += 18;
        addLabel(x, y, w, 18, Component.literal("Search: " + search), 0xFFB0B0B0);
        y += 20;
        categoryBtn = addFilterBtn(x, y, 120, 20, "Category: " + category, () -> cycle("category"));
        difficultyBtn = addFilterBtn(x + 130, y, 120, 20, "Difficulty: " + difficulty, () -> cycle("difficulty"));
        sortBtn = addFilterBtn(x + 260, y, 120, 20, "Sort: " + sortBy, () -> cycle("sort"));
        y += 22;
        list = new ScrollableList(entry -> {
            if (entry instanceof PresetEntry pe) selected = pe.p;
        });
        list.setPosition(x, y);
        list.setWidth(w);
        list.setHeight(contentH - y - 50);
        addRenderableWidget(list);
        refreshList();
        y += list.getHeight() + 4;
        int cx = x + w / 2;
        activateBtn = addActionBtn(cx - 110, y, 100, 20, "Activate");
        deactivateBtn = addActionBtn(cx - 10, y, 100, 20, "Deactivate");
        favoriteBtn = addActionBtn(cx + 90, y, 100, 20, "Favorite");
    }

    private Button addFilterBtn(int x, int y, int w, int h, String text, Runnable onClick) {
        Button button = Button.builder(Component.literal(text), ignore -> onClick.run()).size(w, h).build();
        button.setPosition(x, y);
        addRenderableWidget(button);
        return button;
    }

    private Button addActionBtn(int x, int y, int w, int h, String text) {
        Button button = Button.builder(Component.literal(text), ignore -> {
            if (selected == null) { snackbars.accept("No challenge selected."); return; }
            if (text.equals("Activate")) activateChallenge(selected);
            else if (text.equals("Deactivate")) deactivateChallenge(selected);
            else toggleFavorite(selected);
        }).size(w, h).build();
        button.setPosition(x, y);
        addRenderableWidget(button);
        return button;
    }

    private void cycle(String kind) {
        if (kind.equals("category")) {
            List<String> opts = List.of("All", "Mobs", "Entities", "Blocks", "Player", "Items", "Villagers", "World", "Environment", "Crafting", "Inventory", "Dimensions", "Miscellaneous");
            int i = opts.indexOf(category);
            category = opts.get((i + 1) % opts.size());
        } else if (kind.equals("difficulty")) {
            List<String> opts = List.of("Any", "Easy", "Normal", "Hard", "Insanity", "Completely Random");
            int i = opts.indexOf(difficulty);
            difficulty = opts.get((i + 1) % opts.size());
        } else {
            List<String> opts = List.of("Name", "Difficulty", "Category");
            int i = opts.indexOf(sortBy);
            sortBy = opts.get((i + 1) % opts.size());
        }
        refreshList();
    }

    private void refreshList() {
        PresetRegistry registry = client.presetRegistry();
        if (registry == null) { list.setEntries(List.of()); return; }
        Collection<Preset> all = registry.all();
        List<Preset> out = new ArrayList<>();
        for (Preset p : all) {
            if (!matches(p)) continue;
            out.add(p);
        }
        if (sortBy.equals("Name")) out.sort(Comparator.comparing(p -> p.displayName));
        else if (sortBy.equals("Difficulty")) out.sort(Comparator.comparingInt(p -> diffRank(p.difficulty)));
        else out.sort(Comparator.comparing(p -> p.category));
        list.setEntries(toEntries(out));
    }

    private boolean matches(Preset p) {
        if (!search.isEmpty()) {
            String q = search.toLowerCase();
            if (!p.displayName.toLowerCase().contains(q) && !p.description.toLowerCase().contains(q)
                    && !p.category.toLowerCase().contains(q) && !p.id.toLowerCase().contains(q))
                return false;
        }
        if (!"All".equals(category) && !category.equals(p.category)) return false;
        if (!"Any".equals(difficulty) && !difficulty.equalsIgnoreCase(p.difficulty)) return false;
        return true;
    }

    private int diffRank(String d) {
        return switch (d.toLowerCase()) {
            case "easy" -> 0; case "normal" -> 1; case "medium" -> 2;
            case "medium-high" -> 3; case "high" -> 4; case "hard" -> 5;
            case "insanity" -> 6; case "completely random" -> 7;
            case "low" -> -1; case "low-medium" -> 0; default -> 99;
        };
    }

    private List<ScrollableList.Entry> toEntries(List<Preset> out) {
        List<ScrollableList.Entry> entries = new ArrayList<>();
        for (Preset p : out) entries.add(new PresetEntry(p));
        return entries;
    }

    private void activateChallenge(Preset p) {
        var mgr = ChaosEngine.getModifierManager();
        if (mgr == null) { snackbars.accept("Engine not available."); return; }
        var report = mgr.activate(p.modifiers, CompatibilityEngine.Mode.SMART);
        if (!report.allowed) { snackbars.accept("Cannot activate '" + p.displayName + "': " + report.summary()); return; }
        snackbars.accept("Activated '" + p.displayName + "'. " + report.summary());
    }

    private void deactivateChallenge(Preset p) {
        var mgr = ChaosEngine.getModifierManager();
        if (mgr == null) { snackbars.accept("Engine not available."); return; }
        for (var a : p.modifiers) mgr.deactivate(a.modifierId);
        snackbars.accept("Deactivated '" + p.displayName + "'.");
    }

    private void toggleFavorite(Preset p) {
        p.favourite = !p.favourite;
        snackbars.accept(p.favourite ? "Added to favorites: " + p.displayName : "Removed from favorites: " + p.displayName);
    }

    @Override
    protected List<String> navTabs() {
        return List.of("Dashboard", "Challenges", "Builder", "Random", "Active", "Compat", "Config", "About");
    }

    @Override
    protected void switchTab(int i) {
        switch (i) {
            case 0 -> switchScreen(new MainChaosScreen(title, parent));
            case 1 -> {}
            case 2 -> switchScreen(new ChallengeBuilderScreen(title, parent));
            case 3 -> switchScreen(new RandomChallengeScreen(title, parent));
            case 4 -> switchScreen(new ActiveModifiersScreen(title, parent));
            case 5 -> switchScreen(new CompatibilityScreen(title, parent));
            case 6 -> switchScreen(new ConfigurationScreen(title, parent));
            case 7 -> switchScreen(new AboutScreen(title, parent));
            default -> {}
        }
    }

    private static final class PresetEntry implements ScrollableList.Entry {
        private final Preset p;
        PresetEntry(Preset p) { this.p = p; }
        @Override public String label() { return p.displayName; }
        @Override public String subtitle() { return p.category + " / " + p.difficulty; }
        @Override public void render(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean selected, boolean focused) {
            g.fill(x, y, x + w, y + h, focused ? 0x40000000 : 0x20000000);
            g.fill(x, y, x + (p.favourite ? 6 : 0), y + h, 0xFFE6A8A8);
            g.text(Minecraft.getInstance().font, label(), x + 6, y + 6, 0xFFE6A8A8);
            g.text(Minecraft.getInstance().font, subtitle(), x + w - 110, y + 6, 0xFFB0B0B0);
        }
        @Override public boolean isDisabled() { return false; }
        @Override public void onClick() {}
        @Override public Component tooltip() { return Component.literal("Challenge: " + p.displayName); }
    }
}
