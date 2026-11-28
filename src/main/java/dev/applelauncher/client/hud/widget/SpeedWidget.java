package dev.applelauncher.client.hud.widget;

import dev.applelauncher.client.hud.HudWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;

/** Horizontal movement speed in blocks per second. */
public final class SpeedWidget extends HudWidget {

    public SpeedWidget() {
        super("speed", "Speed");
        defaultPlacement(Anchor.BOTTOM_LEFT, 10, 34);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        PlayerEntity player = MinecraftClient.getInstance().player;
        String value = "0.0";
        if (player != null) {
            double dx = player.getX() - player.lastX;
            double dz = player.getZ() - player.lastZ;
            double bps = Math.sqrt(dx * dx + dz * dz) * 20;
            value = String.format("%.1f", bps);
        }
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "BPS", value);
    }
}
