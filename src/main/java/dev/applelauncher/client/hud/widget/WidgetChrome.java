package dev.applelauncher.client.hud.widget;

import dev.applelauncher.client.hud.HudWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.gui.DrawContext;

/**
 * Shared chrome for the built-in widgets: a rounded "pill" card with an
 * accent label and a value, using theme tokens so widgets restyle with the
 * theme. Also records the measured size back onto the widget.
 */
final class WidgetChrome {

    private static final float PAD_X = 7;
    private static final float PAD_Y = 4;
    private static final float GAP = 5;

    private WidgetChrome() {
    }

    static void pill(DrawContext draw, Renderer renderer, Theme theme, HudWidget widget,
                     float x, float y, String label, String value) {
        float labelW = renderer.textWidth(label);
        float valueW = renderer.textWidth(value);
        float textH = renderer.textHeight();
        float w = PAD_X + labelW + GAP + valueW + PAD_X;
        float h = PAD_Y + textH + PAD_Y;
        widget.measured(w, h);

        renderer.roundedRect(draw, x, y, w, h, 5f,
                theme.color("surface.raised").fade(0.85f));
        renderer.roundedOutline(draw, x, y, w, h, 5f, 1f,
                theme.color("surface.stroke").fade(0.6f));
        renderer.text(draw, label, x + PAD_X, y + PAD_Y, theme.color("text.secondary"));
        renderer.text(draw, value, x + PAD_X + labelW + GAP, y + PAD_Y, theme.color("text.primary"));
    }
}
