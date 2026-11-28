package dev.applelauncher.client.hud.widget;

import dev.applelauncher.client.hud.HudWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ServerInfo;

/** Current server address; hides in singleplayer. */
public final class ServerIpWidget extends HudWidget {

    public ServerIpWidget() {
        super("server-ip", "Server IP");
        defaultPlacement(Anchor.BOTTOM_RIGHT, 10, 34);
        setEnabled(false);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        ServerInfo server = MinecraftClient.getInstance().getCurrentServerEntry();
        String value = server != null ? server.address : "Singleplayer";
        WidgetChrome.pill(draw, renderer, theme, this, x, y, "IP", value);
    }
}
