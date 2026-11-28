package dev.applelauncher.client.hud.widget;

import dev.applelauncher.client.hud.HudWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Frames-per-second readout. */
public final class FpsWidget extends HudWidget {

    public FpsWidget() {
        super("fps", "FPS");
        defaultPlacement(Anchor.TOP_LEFT, 10, 10);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        String value = String.valueOf(MinecraftClient.getInstance().getCurrentFps());
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "FPS", value);
    }
}
