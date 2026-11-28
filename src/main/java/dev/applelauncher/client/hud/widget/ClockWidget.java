package dev.applelauncher.client.hud.widget;

import dev.applelauncher.client.hud.HudWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.gui.DrawContext;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Real-world clock (HH:mm). */
public final class ClockWidget extends HudWidget {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public ClockWidget() {
        super("clock", "Clock");
        defaultPlacement(Anchor.BOTTOM_RIGHT, 10, 10);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "TIME", LocalTime.now().format(FORMAT));
    }
}
