package dev.applelauncher.client.ui.widget;

import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class Cycler extends UIComponent {

    private final List<String> options;
    private final Supplier<String> selected;
    private final Consumer<String> onSelect;

    public Cycler(List<String> options, Supplier<String> selected, Consumer<String> onSelect) {
        this.options = List.copyOf(options);
        this.selected = selected;
        this.onSelect = onSelect;
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        float r = 5f;
        Color bg = ctx.theme().color("surface.overlay")
                .lerp(ctx.theme().color("surface.stroke"), 0.5f * hover.get());
        ctx.renderer().roundedRect(draw, x, y, width, height, r, bg);
        ctx.renderer().roundedOutline(draw, x, y, width, height, r, 1f,
                ctx.theme().color("surface.stroke")
                        .lerp(ctx.theme().color("accent.primary"), 0.5f * hover.get()));

        String value = pretty(selected.get());
        float tw = ctx.renderer().textWidth(value);
        ctx.renderer().text(draw, value, x + (width - tw) / 2f,
                y + (height - ctx.renderer().textHeight()) / 2f,
                ctx.theme().color("text.primary"));

        Color arrow = ctx.theme().color("text.secondary")
                .lerp(ctx.theme().color("accent.primary"), hover.get());
        float cy = y + height / 2f;
        for (int i = 0; i < 3; i++) {
            ctx.renderer().rect(draw, x + 8 + i, cy - (2 - i), 1, (2 - i) * 2 + 1, arrow);
            ctx.renderer().rect(draw, x + width - 9 - i, cy - (2 - i), 1, (2 - i) * 2 + 1, arrow);
        }
    }

    /** Display form of an enum constant name: APPLE_DARK -> Apple Dark. */
    private static String pretty(String raw) {
        StringBuilder sb = new StringBuilder();
        for (String part : raw.split("_")) {
            if (part.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(part.charAt(0)))
                    .append(part.substring(1).toLowerCase(java.util.Locale.ROOT));
        }
        return sb.toString();
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        int index = options.indexOf(selected.get());
        int step = (button == 1 || mx < x + width / 2f && mx < x + 20) ? -1 : 1;
        int next = ((index + step) % options.size() + options.size()) % options.size();
        onSelect.accept(options.get(next));
        return true;
    }
}
