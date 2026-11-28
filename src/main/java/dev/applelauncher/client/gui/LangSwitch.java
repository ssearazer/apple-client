package dev.applelauncher.client.gui;

import dev.applelauncher.client.lang.Lang;
import dev.applelauncher.client.module.impl.AppearanceModule;
import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

/**
 * Small RU | EN segmented switch for the bottom-left corner of the menu. It drives the
 * Appearance module's (hidden) language setting, so the choice is saved with the config.
 */
public final class LangSwitch extends UIComponent {

    public static final float W = 52;
    public static final float H = 20;

    private static final String[] LABELS = {"RU", "EN"};
    private static final Lang.Language[] VALUES = {Lang.Language.RUSSIAN, Lang.Language.ENGLISH};

    private final AppearanceModule appearance;

    public LangSwitch(AppearanceModule appearance) {
        this.appearance = appearance;
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        ctx.renderer().roundedRect(draw, x, y, width, height, 6f,
                ctx.theme().color("surface.raised").fade(0.92f));
        ctx.renderer().roundedOutline(draw, x, y, width, height, 6f, 1f,
                ctx.theme().color("surface.stroke"));

        float segW = width / LABELS.length;
        Lang.Language current = Lang.current();
        for (int i = 0; i < LABELS.length; i++) {
            float sx = x + i * segW;
            boolean active = VALUES[i] == current;
            boolean hovered = ctx.mouseX() >= sx && ctx.mouseX() < sx + segW
                    && ctx.mouseY() >= y && ctx.mouseY() < y + height;
            if (active) {
                ctx.renderer().roundedRect(draw, sx + 2, y + 2, segW - 4, height - 4, 4.5f,
                        ctx.theme().color("accent.soft"));
            }
            Color text = active || hovered ? ctx.theme().color("text.primary")
                    : ctx.theme().color("text.secondary");
            float tw = ctx.renderer().textWidth(LABELS[i]);
            ctx.renderer().text(draw, LABELS[i], sx + (segW - tw) / 2f,
                    y + (height - ctx.renderer().textHeight()) / 2f, text);
        }
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        int index = mx < x + width / 2f ? 0 : 1;
        if (button == 0 && VALUES[index] != Lang.current()) {
            appearance.languageSetting().set(VALUES[index]);
        }
        return true;
    }
}
