package dev.applelauncher.client.gui;

import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Consumer;

/**
 * Compact segmented tab switcher for the menu window: Mods | Widgets.
 * Apple-style segmented control, not a full-width bar.
 */
public final class TabBar extends UIComponent {

    public static final String TAB_MODS = "mods";
    public static final String TAB_WIDGETS = "widgets";

    private static final String[][] TABS = {
            {TAB_MODS, "Mods"},
            {TAB_WIDGETS, "Widgets"},
    };

    public static final float W = 156;
    public static final float H = 22;

    private final String active;
    private final Consumer<String> onSelect;

    public TabBar(String active, Consumer<String> onSelect) {
        this.active = active;
        this.onSelect = onSelect;
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        // Track: bg-hover, no border (segmented control).
        ctx.renderer().roundedRect(draw, x, y, width, height, 6f,
                ctx.theme().color("text.primary").fade(0.07f));

        float segW = width / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            float sx = x + i * segW;
            boolean isActive = active.equals(TABS[i][0]);
            boolean hovered = ctx.mouseX() >= sx && ctx.mouseX() < sx + segW
                    && ctx.mouseY() >= y && ctx.mouseY() < y + height;
            if (isActive) {
                // Active pill: card fill + hairline + soft shadow.
                ctx.renderer().roundedRect(draw, sx + 2, y + 2, segW - 4, height - 4, 4.5f,
                        ctx.theme().color("surface.raised"));
                ctx.renderer().roundedOutline(draw, sx + 2, y + 2, segW - 4, height - 4, 4.5f, 1f,
                        ctx.theme().color("surface.stroke"));
            }
            Color text = isActive || hovered ? ctx.theme().color("text.primary")
                    : ctx.theme().color("text.secondary");
            String label = TABS[i][1];
            float tw = ctx.renderer().textWidth(label);
            ctx.renderer().text(draw, label, sx + (segW - tw) / 2f,
                    y + (height - ctx.renderer().textHeight()) / 2f, text);
        }
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        float segW = width / TABS.length;
        int index = (int) ((mx - x) / segW);
        if (index >= 0 && index < TABS.length && !active.equals(TABS[index][0])) {
            onSelect.accept(TABS[index][0]);
        }
        return true;
    }
}
