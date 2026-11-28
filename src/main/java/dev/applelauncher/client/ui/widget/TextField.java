package dev.applelauncher.client.ui.widget;

import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;

/**
 * Single-line text field with caret, focus ring, placeholder, and basic
 * editing (type, backspace, delete, home/end).
 */
public class TextField extends UIComponent {

    private final StringBuilder text = new StringBuilder();
    private final String placeholder;
    private final Consumer<String> onChange;
    private int caret;
    private float caretBlink;

    public TextField(String placeholder, Consumer<String> onChange) {
        this.placeholder = placeholder;
        this.onChange = onChange;
    }

    public String text() {
        return text.toString();
    }

    public void setText(String value) {
        text.setLength(0);
        text.append(value == null ? "" : value);
        caret = text.length();
        // Deliberately does NOT fire onChange: setText is for programmatic
        // initialisation (e.g. restoring a search query during rebuild).
    }

    @Override
    public void update(UIContext ctx, float dt) {
        super.update(ctx, dt);
        caretBlink += dt;
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        float r = ctx.theme().radiusMedium();
        boolean focused = isFocused(ctx);

        ctx.renderer().roundedRect(draw, x, y, width, height, r, ctx.theme().color("surface.overlay"));
        Color stroke = focused
                ? ctx.theme().color("accent.primary")
                : ctx.theme().color("surface.stroke").lerp(ctx.theme().color("accent.primary"), 0.4f * hover.get());
        ctx.renderer().roundedOutline(draw, x, y, width, height, r, focused ? 1.5f : 1f, stroke);

        float padX = 8;
        float ty = y + (height - ctx.renderer().textHeight()) / 2f;

        ctx.renderer().pushClip(draw, x + padX, y, width - 2 * padX, height);
        if (text.isEmpty() && !focused) {
            ctx.renderer().text(draw, placeholder, x + padX, ty, ctx.theme().color("text.disabled"));
        } else {
            ctx.renderer().text(draw, text.toString(), x + padX, ty, ctx.theme().color("text.primary"));
        }

        // Blinking caret.
        if (focused && (caretBlink % 1.0f) < 0.55f) {
            float cx = x + padX + ctx.renderer().textWidth(text.substring(0, caret));
            ctx.renderer().rect(draw, cx, ty - 1, 1, ctx.renderer().textHeight() + 2,
                    ctx.theme().color("accent.primary"));
        }
        ctx.renderer().popClip(draw);
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        if (button == 0) {
            ctx.requestFocus(this);
            caret = text.length();
            caretBlink = 0;
            return true;
        }
        return false;
    }

    @Override
    protected boolean onKey(UIContext ctx, int key, int modifiers) {
        caretBlink = 0;
        switch (key) {
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (caret > 0) {
                    text.deleteCharAt(--caret);
                    changed();
                }
                return true;
            }
            case GLFW.GLFW_KEY_DELETE -> {
                if (caret < text.length()) {
                    text.deleteCharAt(caret);
                    changed();
                }
                return true;
            }
            case GLFW.GLFW_KEY_LEFT -> {
                caret = Math.max(0, caret - 1);
                return true;
            }
            case GLFW.GLFW_KEY_RIGHT -> {
                caret = Math.min(text.length(), caret + 1);
                return true;
            }
            case GLFW.GLFW_KEY_HOME -> {
                caret = 0;
                return true;
            }
            case GLFW.GLFW_KEY_END -> {
                caret = text.length();
                return true;
            }
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_ESCAPE -> {
                ctx.clearFocus();
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    @Override
    protected boolean onChar(UIContext ctx, char chr) {
        if (chr >= 32 && chr != 127) {
            text.insert(caret++, chr);
            changed();
            return true;
        }
        return false;
    }

    private void changed() {
        if (onChange != null) {
            onChange.accept(text());
        }
    }
}
