package dev.applelauncher.client.hud.widget;

import dev.applelauncher.client.hud.HudWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;

/**
 * Keystrokes: WASD + mouse buttons + space, lighting up as they're pressed.
 * Reads the bound vanilla keybindings, so remapped keys still track.
 */
public final class KeystrokesWidget extends HudWidget {

    private static final float KEY = 20f;
    private static final float GAP = 2f;

    public KeystrokesWidget() {
        super("keystrokes", "Keystrokes");
        defaultPlacement(Anchor.TOP_RIGHT, 10, 40);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        GameOptions options = MinecraftClient.getInstance().options;
        float rowW = 3 * KEY + 2 * GAP;
        measured(rowW, 4 * KEY + 3 * GAP + 10);

        // W
        key(draw, renderer, theme, x + KEY + GAP, y, KEY, KEY, "W", options.forwardKey.isPressed());
        // A S D
        float row2 = y + KEY + GAP;
        key(draw, renderer, theme, x, row2, KEY, KEY, "A", options.leftKey.isPressed());
        key(draw, renderer, theme, x + KEY + GAP, row2, KEY, KEY, "S", options.backKey.isPressed());
        key(draw, renderer, theme, x + 2 * (KEY + GAP), row2, KEY, KEY, "D", options.rightKey.isPressed());
        // LMB RMB
        float row3 = row2 + KEY + GAP;
        float half = (rowW - GAP) / 2;
        key(draw, renderer, theme, x, row3, half, KEY, "LMB", options.attackKey.isPressed());
        key(draw, renderer, theme, x + half + GAP, row3, half, KEY, "RMB", options.useKey.isPressed());
        // Space
        float row4 = row3 + KEY + GAP;
        key(draw, renderer, theme, x, row4, rowW, 10, "", options.jumpKey.isPressed());
    }

    private void key(DrawContext draw, Renderer renderer, Theme theme,
                     float x, float y, float w, float h, String label, boolean pressed) {
        Color bg = pressed ? theme.color("accent.primary")
                : theme.color("surface.raised").fade(0.85f);
        renderer.roundedRect(draw, x, y, w, h, 3f, bg);
        if (!pressed) {
            renderer.roundedOutline(draw, x, y, w, h, 3f, 1f, theme.color("surface.stroke").fade(0.6f));
        }
        if (!label.isEmpty()) {
            Color text = pressed ? theme.color("accent.contrast") : theme.color("text.primary");
            float tw = renderer.textWidth(label);
            renderer.text(draw, label, x + (w - tw) / 2f, y + (h - renderer.textHeight()) / 2f, text);
        } else if (pressed) {
            // Space bar shows a thin dark strip when pressed.
            renderer.roundedRect(draw, x + 6, y + h / 2f - 1, w - 12, 2, 1f, theme.color("accent.contrast"));
        } else {
            renderer.roundedRect(draw, x + 6, y + h / 2f - 1, w - 12, 2, 1f,
                    theme.color("text.secondary").fade(0.7f));
        }
    }
}
