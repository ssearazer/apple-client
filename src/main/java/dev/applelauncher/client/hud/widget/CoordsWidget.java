package dev.applelauncher.client.hud.widget;

import dev.applelauncher.client.hud.HudWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Player block coordinates. */
public final class CoordsWidget extends HudWidget {

    public CoordsWidget() {
        super("coords", "Coordinates");
        defaultPlacement(Anchor.TOP_LEFT, 10, 34);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        String value = client.player == null ? "-, -, -"
                : client.player.getBlockPos().getX() + ", "
                + client.player.getBlockPos().getY() + ", "
                + client.player.getBlockPos().getZ();
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "XYZ", value);
    }
}
