package dev.applelauncher.client.ui.widget;

import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Horizontal value slider with an accent fill, draggable thumb, and a
 * value readout while hovered/dragged.
 */
public class Slider extends UIComponent {

    private final Supplier<Float> value;
    private final Consumer<Float> onChange;
    private final float min;
    private final float max;
    private final float step;
    private final String unit;

    public Slider(float min, float max, float step, String unit,
                  Supplier<Float> value, Consumer<Float> onChange) {
        this.min = min;
        this.max = max;
        this.step = step;
        this.unit = unit;
        this.value = value;
        this.onChange = onChange;
    }

    private float normalised() {
        return (value.get() - min) / (max - min);
    }

    private void setFromMouse(double mx) {
        float t = (float) Math.max(0, Math.min(1, (mx - x) / width));
        float raw = min + t * (max - min);
        if (step > 0) {
            raw = Math.round(raw / step) * step;
        }
        onChange.accept(Math.max(min, Math.min(max, raw)));
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        float trackH = 4f;
        float trackY = y + (height - trackH) / 2f;
        float t = Math.max(0f, Math.min(1f, normalised()));

        ctx.renderer().pill(draw, x, trackY, width, trackH, ctx.theme().color("surface.stroke"));
        if (t > 0.001f) {
            ctx.renderer().pill(draw, x, trackY, Math.max(trackH, width * t), trackH,
                    ctx.theme().color("accent.primary"));
        }

        // Thumb: plain crisp circle; a subtle larger halo circle on hover
        // (no blur masks — tiny-radius shadows read as pixels).
        float thumbR = 5f + hover.get() * 1.5f + press.get();
        float thumbX = x + width * t;
        float thumbY = y + height / 2f;
        float halo = Math.max(hover.get(), press.get());
        if (halo > 0.01f) {
            ctx.renderer().circle(draw, thumbX, thumbY, thumbR + 4,
                    ctx.theme().color("accent.primary").fade(0.22f * halo));
        }
        ctx.renderer().circle(draw, thumbX, thumbY, thumbR + 1.5f, ctx.theme().color("surface.raised"));
        ctx.renderer().circle(draw, thumbX, thumbY, thumbR, ctx.theme().color("accent.primary"));

        // Value readout fades in on interaction.
        float show = Math.max(hover.get(), press.get());
        if (show > 0.05f) {
            String label = format(value.get()) + unit;
            float lw = ctx.renderer().textWidth(label);
            ctx.renderer().text(draw, label, x + width - lw, y - ctx.renderer().textHeight() + 2,
                    ctx.theme().color("text.secondary").fade(show));
        }
    }

    private String format(float v) {
        return step >= 1f ? String.valueOf(Math.round(v)) : String.format("%.2f", v);
    }

    @Override
    protected boolean onMouseDown(UIContext ctx, double mx, double my, int button) {
        if (button == 0) {
            setFromMouse(mx);
            return true;
        }
        return false;
    }

    @Override
    protected boolean onDrag(UIContext ctx, double mx, double my, double dx, double dy, int button) {
        if (button == 0) {
            setFromMouse(mx);
            return true;
        }
        return false;
    }
}
