package dev.applelauncher.client.ui.widget;

import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Supplier;

/** Single-line text, vertically centred in its box. */
public class Label extends UIComponent {

    public enum Align { LEFT, CENTER, RIGHT }

    private Supplier<String> text;
    private String colorToken = "text.primary";
    private Align align = Align.LEFT;

    public Label(String text) {
        this.text = () -> text;
    }

    /** Live label whose text is re-evaluated every frame. */
    public Label(Supplier<String> text) {
        this.text = text;
    }

    public Label text(String newText) {
        this.text = () -> newText;
        return this;
    }

    public Label color(String themeToken) {
        this.colorToken = themeToken;
        return this;
    }

    public Label align(Align align) {
        this.align = align;
        return this;
    }

    public String currentText() {
        return text.get();
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        String s = text.get();
        float tx = switch (align) {
            case LEFT -> x;
            case CENTER -> x + (width - ctx.renderer().textWidth(s)) / 2f;
            case RIGHT -> x + width - ctx.renderer().textWidth(s);
        };
        float ty = y + (height - ctx.renderer().textHeight()) / 2f;
        ctx.renderer().text(draw, s, tx, ty, ctx.theme().color(colorToken));
    }
}
