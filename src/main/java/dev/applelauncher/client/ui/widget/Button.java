package dev.applelauncher.client.ui.widget;

import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

/**
 * Apple Client button: hairline card by default, filled accent (white on
 * black / black on white) for primary actions, subtle press scale-down.
 */
public class Button extends UIComponent {

    private final String label;
    private final Runnable action;
    private boolean accent;

    public Button(String label, Runnable action) {
        this.label = label;
        this.action = action;
    }

    /** Filled accent style for primary actions. */
    public Button accent() {
        this.accent = true;
        return this;
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        float r = ctx.theme().radiusMedium();

        // Press: active:scale-[0.98] — shrink toward centre by up to 1px.
        float shrink = press.get() * 1f;
        float bx = x + shrink;
        float by = y + shrink;
        float bw = width - 2 * shrink;
        float bh = height - 2 * shrink;

        Color fill;
        if (accent) {
            // primary: bg-accent text-accent-fg, hover:opacity-90
            fill = ctx.theme().color("accent.primary")
                    .lerp(ctx.theme().color("surface.base"), 0.10f * hover.get());
        } else {
            // secondary: border-line bg-card, hover:bg-hover
            fill = ctx.theme().color("surface.raised")
                    .lerp(ctx.theme().color("surface.overlay"), hover.get());
        }
        ctx.renderer().roundedRect(draw, bx, by, bw, bh, r, fill);
        if (!accent) {
            ctx.renderer().roundedOutline(draw, bx, by, bw, bh, r, 1f, ctx.theme().color("surface.stroke"));
        }

        Color textColor = accent ? ctx.theme().color("accent.contrast") : ctx.theme().color("text.primary");
        float tx = bx + (bw - ctx.renderer().textWidth(label)) / 2f;
        float ty = by + (bh - ctx.renderer().textHeight()) / 2f;
        ctx.renderer().text(draw, label, tx, ty, textColor);
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        if (button == 0 && action != null) {
            action.run();
            return true;
        }
        return false;
    }
}
