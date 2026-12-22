// AboutScreen.java - about / info screen (MC 26.3)
package com.chaosengine.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class AboutScreen extends ChaosScreen {

    public AboutScreen(Component title, Screen parent) {
        super(title, parent);
    }

    @Override
    protected void buildWidgets() {
        super.buildWidgets();
        int x = contentX, w = contentW, cx = x + w / 2;
        int btnW = Math.min(160, w - 20);
        Button closeBtn = Button.builder(Component.literal("Close"), b -> onClose())
                .size(btnW, 20)
                .build();
        closeBtn.setPosition(cx - btnW / 2, contentY + contentH - 28);
        addRenderableWidget(closeBtn);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int yy = contentY;
        drawText(g, yy, "CHAOS ENGINE", 0xFFE6A8A8); yy += 26;
        drawText(g, yy, "A modular Minecraft challenge and world-modification engine", 0xFFB0B0B0); yy += 14;
        drawText(g, yy, "Version 1.0.0", 0xFFB0B0B0); yy += 14;
        drawText(g, yy, "Minecraft 26.3 | Fabric Loader 0.19.5 | Java 25", 0xFFB0B0B0); yy += 22;
        drawSection(g, yy, "Features", 0xFFE6A8A8); yy += 22;
        drawBullet(g, yy, "Universal modifier framework", 0xFFB0B0B0); yy += 16;
        drawBullet(g, yy, "19 concrete modifiers across 12 categories", 0xFFB0B0B0); yy += 16;
        drawBullet(g, yy, "Compatibility engine: STRICT, SMART, CHAOS", 0xFFB0B0B0); yy += 16;
        drawBullet(g, yy, "Challenge browser, builder, random generator", 0xFFB0B0B0); yy += 16;
        drawBullet(g, yy, "Active modifiers, compatibility viewer, configuration", 0xFFB0B0B0); yy += 16;
        drawBullet(g, yy, "Commands and configuration files as secondary interfaces", 0xFFB0B0B0); yy += 16;
        drawSection(g, yy, "Controls", 0xFFE6A8A8); yy += 22;
        drawBullet(g, yy, "Press C to open the CHAOS ENGINE screen", 0xFFB0B0B0); yy += 16;
        drawBullet(g, yy, "Press G for debug info (active modifiers)", 0xFFB0B0B0); yy += 16;
        drawBullet(g, yy, "Press ESC to close any screen", 0xFFB0B0B0); yy += 16;
        drawBullet(g, yy, "Use /chaos commands as an alternative", 0xFFB0B0B0); yy += 16;
        drawSection(g, yy, "Credits", 0xFFE6A8A8);
    }

    private void drawText(GuiGraphicsExtractor g, int y, String text, int color) {
        g.text(font, text, contentX, y + 4, color);
    }

    private void drawSection(GuiGraphicsExtractor g, int y, String text, int color) {
        g.text(font, text, contentX, y + 4, color);
    }

    private void drawBullet(GuiGraphicsExtractor g, int y, String text, int color) {
        g.text(font, "\u2022 " + text, contentX + 6, y + 6, color);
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
            case 6 -> switchScreen(new ConfigurationScreen(title, parent));
            case 7 -> {}
            default -> {}
        }
    }
}
