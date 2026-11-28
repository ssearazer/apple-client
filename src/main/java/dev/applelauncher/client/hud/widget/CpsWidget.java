package dev.applelauncher.client.hud.widget;

import dev.applelauncher.client.hud.HudWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayDeque;

/**
 * Clicks-per-second, tracked by polling the attack key edge each frame and
 * counting presses inside a sliding one-second window.
 */
public final class CpsWidget extends HudWidget {

    private final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private boolean wasDown;

    public CpsWidget() {
        super("cps", "CPS");
        defaultPlacement(Anchor.BOTTOM_LEFT, 10, 10);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        boolean down = MinecraftClient.getInstance().options.attackKey.isPressed();
        long now = System.currentTimeMillis();
        if (down && !wasDown) {
            clicks.addLast(now);
        }
        wasDown = down;
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) {
            clicks.removeFirst();
        }
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "CPS", String.valueOf(clicks.size()));
    }
}
