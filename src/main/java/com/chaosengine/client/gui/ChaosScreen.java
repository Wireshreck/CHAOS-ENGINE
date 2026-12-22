// ChaosScreen.java - base screen for CHAOS ENGINE (MC 26.3)
package com.chaosengine.client.gui;

import com.chaosengine.client.ChaosEngineClient;
import com.chaosengine.ChaosEngine;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

public abstract class ChaosScreen extends Screen {

    protected static final int WINDOW_W = 480;
    protected static final int WINDOW_H = 300;
    protected static final int HEADER_H = 28;
    protected static final int TAB_H = 32;
    protected static final int PAD = 12;
    protected static final int TITLE_Y = 12;

    protected final Component title;
    protected final Screen parent;
    protected final ChaosEngineClient client;

    protected int guiLeft, guiTop, contentX, contentY, contentW, contentH;

    public ChaosScreen(Component title, Screen parent) {
        super(title);
        this.title = title;
        this.parent = parent;
        this.client = ChaosEngine.getClientApi();
    }

    protected void buildWidgets() {
    }

    protected void drawHeader(GuiGraphicsExtractor g) {
        int x = guiLeft, y = guiTop, w = WINDOW_W, h = HEADER_H;
        g.fill(x, y, x + w, y + h, 0x40000000);
        g.fill(x, y, x + 3, y + h, 0xFFE6A8A8);
        g.fill(x + w - 3, y, x + w, y + h, 0xFFE6A8A8);
        g.horizontalLine(x, y + h - 1, x + w, 0xFF1A1A1A);
    }

    protected void drawNavTabs(GuiGraphicsExtractor g) {
        int y = guiTop + HEADER_H + 6;
        List<String> tabs = navTabs();
        int totalW = tabs.size() * 118;
        int startLeft = guiLeft + (WINDOW_W - totalW) / 2;
        for (int i = 0; i < tabs.size(); i++) {
            int x = startLeft + i * 118;
            boolean sel = selectedTab() == i;
            g.fill(x, y, x + 118 - 4, y + TAB_H, sel ? 0xFF4A4A5A : 0xFF30303A);
            g.fill(x, y, x + 118 - 4, y + 1, 0xFF5A5A5A);
            g.text(font, tabs.get(i), x + 8, y + 6, sel ? 0xFFE6A8A8 : 0xFFB0B0B0);
        }
    }

    protected List<String> navTabs() {
        return List.of("Dashboard", "Challenges", "Builder", "Random", "Active", "Compat", "Config", "About");
    }

    protected int selectedTab() {
        return 0;
    }

    protected void selectTab(int i) {
        if (i < 0 || i >= navTabs().size()) {
            return;
        }
        switchTab(i);
    }

    protected void switchTab(int i) {
        switch (i) {
            case 0 -> openDashboard();
            case 1 -> openChallengeBrowser();
            case 2 -> openChallengeBuilder();
            case 3 -> openRandomGenerator();
            case 4 -> openActiveModifiers();
            case 5 -> openCompatibility();
            case 6 -> openConfiguration();
            case 7 -> openAbout();
            default -> {}
        }
    }

    protected void openDashboard() {
        switchScreen(new MainChaosScreen(title, parent));
    }

    protected void openChallengeBrowser() {
        switchScreen(new ChallengeBrowserScreen(title, parent));
    }

    protected void openChallengeBuilder() {
        switchScreen(new ChallengeBuilderScreen(title, parent));
    }

    protected void openRandomGenerator() {
        switchScreen(new RandomChallengeScreen(title, parent));
    }

    protected void openActiveModifiers() {
        switchScreen(new ActiveModifiersScreen(title, parent));
    }

    protected void openCompatibility() {
        switchScreen(new CompatibilityScreen(title, parent));
    }

    protected void openConfiguration() {
        switchScreen(new ConfigurationScreen(title, parent));
    }

    protected void openAbout() {
        switchScreen(new AboutScreen(title, parent));
    }

    protected void switchScreen(Screen screen) {
        Minecraft mc = minecraft;
        if (mc == null || mc.getWindow() == null) {
            return;
        }
        mc.execute(() -> mc.gui.setScreen(screen));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        drawHeader(g);
        drawNavTabs(g);
        drawContent(g, mouseX, mouseY, delta);
        g.text(font, title, width / 2, guiTop + TITLE_Y, 0xFFE6A8A8);
        renderWidgets(g, mouseX, mouseY, delta);
    }

    protected void drawContent(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
    }

    protected void renderWidgets(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean guessed) {
        if (super.mouseClicked(event, guessed)) {
            return true;
        }
        double mouseX = event.x();
        double mouseY = event.y();
        if (mouseX < guiLeft || mouseX > guiLeft + WINDOW_W || mouseY < guiTop || mouseY > guiTop + WINDOW_H) {
            return false;
        }
        if (mouseY < guiTop + HEADER_H) {
            minecraft.gui.setScreen(parent);
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent key) {
        if (key.key() == InputConstants.KEY_ESCAPE) {
            minecraft.gui.setScreen(parent);
            return true;
        }
        return super.keyPressed(key);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public void onClose() {
        if (parent != null) {
            minecraft.gui.setScreen(parent);
        }
    }

    protected <W extends AbstractWidget> W addRenderableWidget(W widget) {
        addRenderableWidget(widget);
        return widget;
    }

    protected Button addButton(int x, int y, int w, int h, Component message, java.util.function.Consumer<Button> onClick) {
        Button button = Button.builder(message, btn -> onClick.accept(btn)).size(w, h).build();
        button.setPosition(x, y);
        addRenderableWidget(button);
        return button;
    }

    protected FocusableTextWidget addLabel(int x, int y, int w, int h, Component message, int color) {
        FocusableTextWidget tw = FocusableTextWidget.builder(message, font).build();
        tw.setPosition(x, y);
        tw.setWidth(w);
        tw.setHeight(h);
        addRenderableWidget(tw);
        return tw;
    }

    protected FocusableTextWidget addText(int x, int y, int w, int h, Component message, Font f, boolean focusable) {
        FocusableTextWidget tw = FocusableTextWidget.builder(message, f).build();
        tw.setPosition(x, y);
        tw.setWidth(w);
        tw.setHeight(h);
        if (!focusable) {
            tw.setFocused(false);
        }
        addRenderableWidget(tw);
        return tw;
    }
}
