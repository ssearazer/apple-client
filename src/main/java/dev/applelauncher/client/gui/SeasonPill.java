package dev.applelauncher.client.gui;

import dev.applelauncher.client.module.impl.SeasonsModule;
import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

/**
 * Season button for the bottom-left corner of the menu. Left click cycles the season
 * (and switches the Seasons module on if it was off), right click opens the extra
 * settings popup (intensity, menu effects, match theme).
 */
public final class SeasonPill extends UIComponent {

    public static final float W = 88;
    public static final float H = 20;

    private static final String[] NAMES = {"Winter", "Spring", "Summer", "Autumn"};
    private static final Color[] DOTS = {
            Color.hex("#8FB4E0"), Color.hex("#FFB7D5"), Color.hex("#FFD60A"), Color.hex("#E8650C")
    };

    private final SeasonsModule seasons;
    private final Runnable onRightClick;

    public SeasonPill(SeasonsModule seasons, Runnable onRightClick) {
        this.seasons = seasons;
        this.onRightClick = onRightClick;
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        boolean on = seasons.isEnabled();
        int index = seasons.seasonSetting().get().ordinal();
        float h = hover.get();

        ctx.renderer().roundedRect(draw, x, y, width, height, 6f,
                ctx.theme().color("surface.raised").lerp(ctx.theme().color("surface.overlay"), h)
                        .fade(0.92f));
        ctx.renderer().roundedOutline(draw, x, y, width, height, 6f, 1f,
                ctx.theme().color("surface.stroke")
                        .lerp(ctx.theme().color("accent.primary"), on ? 0.5f : 0.5f * h));

        float cy = y + height / 2f;
        ctx.renderer().circle(draw, x + 11, cy, 3.5f, DOTS[index].withAlpha(on ? 255 : 110));

        String label = NAMES[index];
        ctx.renderer().text(draw, label, x + 21, y + (height - ctx.renderer().textHeight()) / 2f,
                on ? ctx.theme().color("text.primary") : ctx.theme().color("text.disabled"));
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        if (button == 1) {
            onRightClick.run();
        } else if (button == 0) {
            if (!seasons.isEnabled()) {
                seasons.setEnabled(true);
            }
            seasons.seasonSetting().next();
        }
        return true;
    }
}
