package dev.applelauncher.client.hud.widget;

import dev.applelauncher.client.hud.HudWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

/** Network latency to the current server. */
public final class PingWidget extends HudWidget {

    public PingWidget() {
        super("ping", "Ping");
        defaultPlacement(Anchor.TOP_LEFT, 10, 58);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        String value = "-";
        if (client.getNetworkHandler() != null && client.player != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) {
                value = entry.getLatency() + "ms";
            }
        }
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "PING", value);
    }
}
