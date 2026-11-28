package dev.applelauncher.client.ui.widget;

import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Pill toggle switch with an animated sliding knob. */
public class Switch extends UIComponent {

    private final Supplier<Boolean> state;
    private final Consumer<Boolean> onToggle;

    public Switch(Supplier<Boolean> state, Consumer<Boolean> onToggle) {
        this.state = state;
        this.onToggle = onToggle;
        hover.spring(420f, 30f);
    }

    @Override
    public void update(UIContext ctx, float dt) {
        super.update(ctx, dt);
        // Knob position follows external state so programmatic toggles animate too.
        press.springTo(state.get() ? 1f : 0f);
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        float on = press.get();

        Color off = ctx.theme().color("surface.stroke");
        Color accent = ctx.theme().color("accent.primary");
        Color track = off.lerp(accent, on);

        // True pill track — semicircular ends stay crisp at any size.
        ctx.renderer().pill(draw, x, y, width, height, track);

        // Knob slides and slightly grows on hover.
        float knobR = height / 2f - 2 + hover.get();
        float knobX = x + height / 2f + on * (width - height);
        float knobY = y + height / 2f;
        // on: knob takes the accent-fg colour (checked ? bg-accent-fg : white)
        Color knob = Color.rgb(255, 255, 255).lerp(ctx.theme().color("accent.contrast"), on);
        ctx.renderer().circle(draw, knobX, knobY, knobR, knob);
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        if (button == 0) {
            onToggle.accept(!state.get());
            return true;
        }
        return false;
    }
}
