package dev.applelauncher.client.ui.widget;

import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

/**
 * Rounded surface card: raised background, hairline stroke, soft shadow.
 * The basic building block of every Apple Client panel/window.
 */
public class Panel extends UIComponent {

    private String surfaceToken = "surface.raised";
    private boolean shadow = true;
    private float radiusOverride = -1;

    public Panel surface(String themeToken) {
        this.surfaceToken = themeToken;
        return this;
    }

    public Panel shadow(boolean enabled) {
        this.shadow = enabled;
        return this;
    }

    public Panel radius(float radius) {
        this.radiusOverride = radius;
        return this;
    }

    protected float radius(UIContext ctx) {
        return radiusOverride >= 0 ? radiusOverride : ctx.theme().radiusLarge();
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        float r = radius(ctx);
        if (shadow) {
            ctx.renderer().shadow(draw, x, y + 2, width, height, r, 8, ctx.theme().color("shadow"));
        }
        ctx.renderer().roundedRect(draw, x, y, width, height, r, ctx.theme().color(surfaceToken));
        ctx.renderer().roundedOutline(draw, x, y, width, height, r, 1f, ctx.theme().color("surface.stroke"));
    }
}
