// ChallengeBuilderScreen.java - build custom challenge from modifiers (MC 26.3)
package com.chaosengine.client.gui;

import com.chaosengine.client.ChaosEngineClient;
import com.chaosengine.ChaosEngine;
import com.chaosengine.core.Modifier;
import com.chaosengine.core.ModifierManager;
import com.chaosengine.core.ModifierRegistry;
import com.chaosengine.preset.Challenge;
import com.chaosengine.preset.ModifierActivation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class ChallengeBuilderScreen extends ChaosScreen {
    private final java.util.function.Consumer<String> snackbars;
    private final Collection<Modifier> allModifiers = new ArrayList<>();
    private final Collection<Modifier> selectedModifiers = new ArrayList<>();
    private ScrollableList list;
    private EditBox nameBox, descBox;
    private Button toggleAllBtn, invertBtn, clearBtn, saveBtn, cancelBtn;
    private String search = "";
    private String descText = "";

    public ChallengeBuilderScreen(Component title, Screen parent) {
        super(title, parent);
        snackbars = msg -> client.notify(msg);
    }

    @Override
    protected void buildWidgets() {
        super.buildWidgets();
        refreshModifiers();
        int y = contentY;
        buildTopRow(y);
        y += 26;
        buildFilters(y);
        y += 26;
        buildNameRow(y);
        y += 26;
        buildDescRow(y);
        y += 26;
        list = new ScrollableList(entry -> {
            if (entry instanceof ModEntry me) {
                selectedModifiers.add(me.m);
            }
        });
        list.setBounds(contentX, y, contentW, contentH - 150);
        addRenderableWidget(list);
        buildBottomRow(y + contentH - 150 + 6);
        refreshList();
    }

    private void refreshModifiers() {
        allModifiers.clear();
        ModifierManager mgr = ChaosEngine.getModifierManager();
        if (mgr != null) {
            for (String a : mgr.activeIds()) {
                Modifier m = ChaosEngine.getModifierRegistry().get(a);
                if (m != null) allModifiers.add(m);
            }
        }
        ModifierRegistry reg = ChaosEngine.getModifierRegistry();
        if (reg != null) allModifiers.addAll(reg.all());
    }

    private void buildTopRow(int y) {
        int x = contentX, w = contentW;
        addRenderableWidget(addText(x, y, w, 12, Component.literal("Custom Challenge Builder"), font, false));
        addRenderableWidget(addText(x, y + 13, w, 12, Component.literal("Select modifiers to compose a new challenge."), font, false));
    }

    private void buildFilters(int y) {
        int x = contentX, w = contentW;
        clearBtn = addButton(x, y, 80, 20, "Clear", () -> { selectedModifiers.clear(); refreshList(); });
        invertBtn = addButton(x + 95, y, 80, 20, "Invert", () -> { invertSelection(); refreshList(); });
        toggleAllBtn = addButton(x + 190, y, 80, 20, "Toggle All", () -> { toggleAll(); refreshList(); });
        addRenderableWidget(addText(x + 290, y, 50, 20, Component.literal("Search: "), font, false));
    }

    private void buildNameRow(int y) {
        int x = contentX, w = contentW;
        addRenderableWidget(addText(x, y, 200, 20, Component.literal("Challenge Display Name:"), font, false));
        nameBox = new EditBox(Minecraft.getInstance().font, x + 205, y, w - 205, 20, Component.literal("New Challenge"));
        nameBox.setMaxLength(128);
        nameBox.setMessage(Component.literal("New Challenge"));
        addRenderableWidget(nameBox);
    }

    private void buildDescRow(int y) {
        int x = contentX, w = contentW;
        addRenderableWidget(addText(x, y, 200, 20, Component.literal("Challenge Description:"), font, false));
        descBox = new EditBox(Minecraft.getInstance().font, x + 205, y, w - 205, 20, Component.literal(""));
        descBox.setMaxLength(1024);
        descText = "";
        addRenderableWidget(descBox);
    }

    private void buildBottomRow(int y) {
        int x = contentX, w = contentW, cx = x + w / 2;
        saveBtn = addButton(cx - 80, y, 160, 20, "Save as New Challenge", () -> saveChallenge());
        cancelBtn = addButton(cx + 1, y, 160, 20, "Discard", () -> minecraft.gui.setScreen(parent));
        addRenderableWidget(addText(x, y + 2, w, 20, Component.literal("Selected: " + selectedModifiers.size() + " modifiers"), font, false));
    }

    private Button addButton(int x, int y, int w, int h, String text, Runnable onClick) {
        Button button = Button.builder(Component.literal(text), ignore -> onClick.run()).size(w, h).build();
        button.setPosition(x, y);
        addRenderableWidget(button);
        return button;
    }

    private void invertSelection() {
        List<Modifier> sel = new ArrayList<>(selectedModifiers);
        selectedModifiers.clear();
        for (Modifier m : allModifiers) {
            if (!sel.contains(m)) selectedModifiers.add(m);
        }
    }

    private void toggleAll() {
        if (selectedModifiers.size() == allModifiers.size() && !selectedModifiers.isEmpty()) {
            selectedModifiers.clear();
        } else {
            selectedModifiers.addAll(allModifiers);
        }
    }

    private void refreshList() {
        List<ScrollableList.Entry> out = new ArrayList<>();
        for (Modifier m : allModifiers) {
            if (!search.isEmpty() && !m.displayName().toLowerCase().contains(search.toLowerCase())
                    && !m.category().toLowerCase().contains(search.toLowerCase())) continue;
            out.add(new ModEntry(m, selectedModifiers.contains(m)));
        }
        list.setEntries(out);
    }

    private void saveChallenge() {
        String name = "New Challenge";
        if (nameBox != null) {
            try {
                String t = nameBox.getMessage().getString();
                if (t != null && !t.trim().isEmpty()) name = t.trim();
            } catch (Exception ignored) {
            }
        }
        if (name.isEmpty() || name.equals("New Challenge")) {
            snackbars.accept("Enter a challenge name.");
            return;
        }
        ModifierManager mgr = ChaosEngine.getModifierManager();
        if (mgr == null) {
            snackbars.accept("Engine not available.");
            return;
        }
        Challenge preset = new Challenge(name);
        preset.description = descText;
        for (ModifierActivation a : selectedModifiers.stream().map(this::toActivation).toList()) {
            preset.steps.add(a);
        }
        ChaosEngine.getChallengeBuilder().save(preset);
        snackbars.accept("Saved challenge '" + name + "' with " + selectedModifiers.size() + " modifiers.");
    }

    private ModifierActivation toActivation(Modifier m) {
        ModifierActivation a = new ModifierActivation(m.id());
        a.parameters.putAll(m.parameters().stream().collect(
                java.util.stream.Collectors.toMap(p -> p.key(), p -> p.defaultValue())));
        return a;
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
            case 2 -> {}
            case 3 -> switchScreen(new RandomChallengeScreen(title, parent));
            case 4 -> switchScreen(new ActiveModifiersScreen(title, parent));
            case 5 -> switchScreen(new CompatibilityScreen(title, parent));
            case 6 -> switchScreen(new ConfigurationScreen(title, parent));
            case 7 -> switchScreen(new AboutScreen(title, parent));
            default -> {}
        }
    }

    private static final class ModEntry implements ScrollableList.Entry {
        private final Modifier m;
        private final boolean selected;

        ModEntry(Modifier m, boolean selected) {
            this.m = m;
            this.selected = selected;
        }

        @Override
        public String label() {
            return m.displayName();
        }

        @Override
        public String subtitle() {
            return m.category();
        }

        @Override
        public void render(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean sel, boolean focused) {
            g.fill(x, y, x + w, y + h, focused ? 0x40000000 : 0x20000000);
            if (selected) g.fill(x, y + 2, x + 4, y + h - 2, 0xFFE6A8A8);
            g.text(Minecraft.getInstance().font, m.displayName(), x + 6, y + 6, 0xFFE6A8A8);
            g.text(Minecraft.getInstance().font, m.category(), x + w - 110, y + 6, 0xFFB0B0B0);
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
            return Component.literal("Modifier: " + m.displayName() + " - " + m.category());
        }
    }
}
