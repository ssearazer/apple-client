package dev.applelauncher.client.ui.widget;

import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Dropdown selector. Collapsed it shows the current choice; expanded it
 * overlays an option list below (drawn in the overlay pass so it stacks
 * above siblings).
 */
public class Dropdown extends UIComponent {

    private final List<String> options;
    private final Supplier<String> selected;
    private final Consumer<String> onSelect;
    private boolean open;
    private static final float ROW_H = 18f;

    public Dropdown(List<String> options, Supplier<String> selected, Consumer<String> onSelect) {
        this.options = List.copyOf(options);
        this.selected = selected;
        this.onSelect = onSelect;
    }

    public boolean isOpen() {
        return open;
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        float r = ctx.theme().radiusMedium();
        Color bg = ctx.theme().color("surface.overlay")
                .lerp(ctx.theme().color("surface.stroke"), 0.5f * hover.get());
        ctx.renderer().roundedRect(draw, x, y, width, height, r, bg);
        ctx.renderer().roundedOutline(draw, x, y, width, height, r, 1f,
                open ? ctx.theme().color("accent.primary") : ctx.theme().color("surface.stroke"));

        float ty = y + (height - ctx.renderer().textHeight()) / 2f;
        ctx.renderer().text(draw, selected.get(), x + 8, ty, ctx.theme().color("text.primary"));

        // Chevron triangle (drawn, not a font glyph), flips when open.
        float chx = x + width - 14;
        float chy = y + height / 2f;
        Color ch = ctx.theme().color("text.secondary");
        for (int i = 0; i < 3; i++) {
            float rowW = 5 - i * 2; // 5,3,1
            float off = open ? (1 - i) : (i - 1);
            ctx.renderer().rect(draw, chx - rowW / 2f, chy + off, rowW, 1, ch);
        }
    }

    @Override
    protected void renderOverlay(UIContext ctx, DrawContext draw) {
        if (!open) {
            return;
        }
        float r = ctx.theme().radiusMedium();
        float listY = y + height + 4;
        float listH = options.size() * ROW_H + 8;

        ctx.renderer().shadow(draw, x, listY + 2, width, listH, r, 8, ctx.theme().color("shadow"));
        ctx.renderer().roundedRect(draw, x, listY, width, listH, r, ctx.theme().color("surface.overlay"));
        ctx.renderer().roundedOutline(draw, x, listY, width, listH, r, 1f, ctx.theme().color("surface.stroke"));

        float rowY = listY + 4;
        for (String option : options) {
            boolean isSelected = option.equals(selected.get());
            boolean rowHover = ctx.mouseX() >= x && ctx.mouseX() < x + width
                    && ctx.mouseY() >= rowY && ctx.mouseY() < rowY + ROW_H;
            if (rowHover || isSelected) {
                ctx.renderer().roundedRect(draw, x + 3, rowY, width - 6, ROW_H, ctx.theme().radiusSmall(),
                        isSelected ? ctx.theme().color("accent.soft") : ctx.theme().color("surface.stroke").fade(0.5f));
            }
            ctx.renderer().text(draw, option, x + 10, rowY + (ROW_H - ctx.renderer().textHeight()) / 2f,
                    isSelected ? ctx.theme().color("accent.primary") : ctx.theme().color("text.primary"));
            rowY += ROW_H;
        }
    }

    @Override
    public boolean mouseClicked(UIContext ctx, double mx, double my, int button) {
        if (open) {
            float listY = y + height + 4;
            float listH = options.size() * ROW_H + 8;
            if (mx >= x && mx < x + width && my >= listY && my < listY + listH) {
                int index = (int) ((my - listY - 4) / ROW_H);
                if (index >= 0 && index < options.size()) {
                    onSelect.accept(options.get(index));
                }
                open = false;
                return true;
            }
            open = false;
            // fall through so the click elsewhere still lands
        }
        return super.mouseClicked(ctx, mx, my, button);
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        if (button == 0) {
            open = !open;
            return true;
        }
        return false;
    }
}
