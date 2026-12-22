// ScrollableList.java - manual scrollable list for MC 26.3 screens
package com.chaosengine.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class ScrollableList extends AbstractWidget {

    public interface Entry {
        String label();

        String subtitle();

        void render(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean selected, boolean focused);

        boolean isDisabled();

        void onClick();

        Component tooltip();
    }

    private final List<Entry> entries = new ArrayList<>();
    private final List<Entry> filtered = new ArrayList<>();
    private final Consumer<Entry> onSelect;
    private Predicate<Entry> predicate;
    private int scrollOffset;
    private int focusedIndex = -1;
    private int itemHeight = 22;
    private int x, y, w, h;

    public ScrollableList(Consumer<Entry> onSelect) {
        this(onSelect, p -> true);
    }

    public ScrollableList(Consumer<Entry> onSelect, Predicate<Entry> predicate) {
        super(0, 0, 100, 100, Component.literal("scrollable list"));
        this.onSelect = onSelect;
        this.predicate = predicate;
    }

    public void setBounds(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        setWidth(w);
        setHeight(h);
    }

    public void setEntries(List<Entry> entries) {
        this.entries.clear();
        this.entries.addAll(entries);
        applyFilter();
        this.scrollOffset = 0;
        this.focusedIndex = -1;
    }

    public void addEntry(Entry e) {
        entries.add(e);
        applyFilter();
    }

    private void applyFilter() {
        filtered.clear();
        for (Entry e : entries) {
            if (predicate.test(e)) {
                filtered.add(e);
            }
        }
    }

    public void setFilter(Predicate<Entry> p) {
        this.predicate = p;
        applyFilter();
    }

    public int size() {
        return filtered.size();
    }

    public List<Entry> getEntries() {
        return Collections.unmodifiableList(filtered);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int start = scrollOffset;
        int maxVisible = Math.max(1, h / itemHeight);
        int maxStart = Math.max(0, filtered.size() - maxVisible);
        int first = Math.min(start, maxStart);
        int count = Math.min(maxVisible, filtered.size() - first);
        for (int i = 0; i < count; i++) {
            int idx = first + i;
            Entry e = filtered.get(idx);
            int ly = y + i * itemHeight;
            boolean sel = idx == focusedIndex;
            boolean hover = mouseX >= x && mouseX < x + w && mouseY >= ly && mouseY < ly + itemHeight;
            e.render(g, x, ly, w, itemHeight, sel, hover);
        }
        if (!filtered.isEmpty()) {
            g.text(Minecraft.getInstance().font,
                    (first + 1) + "-" + (first + count) + " / " + filtered.size(),
                    x + w - 90, y + h - 14, 0xFFB0B0B0);
        }
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput output) {
        // minimal narration; no-op for this list
    }

    @Override
    public boolean isFocused() {
        return true;
    }

    public boolean mouseClicked(MouseButtonEvent event, boolean guessed) {
        if (!isHovered()) {
            return false;
        }
        int mx = (int) event.x();
        int my = (int) event.y();
        for (int i = 0; i < filtered.size(); i++) {
            int ly = y + i * itemHeight;
            if (my >= ly && my < ly + itemHeight && mx >= x && mx < x + w) {
                Entry e = filtered.get(i);
                if (!e.isDisabled()) {
                    focusedIndex = i;
                    onSelect.accept(e);
                    return true;
                }
            }
        }
        return false;
    }
}
