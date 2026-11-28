package dev.applelauncher.client.ui.widget;

import dev.applelauncher.client.module.setting.KeybindSetting;
import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * Keybind picker: click, then press any key to bind it. Esc cancels,
 * Backspace/Delete unbinds. Shows the key's localized name.
 */
public class KeybindButton extends UIComponent {

    private final KeybindSetting setting;
    private boolean listening;

    public KeybindButton(KeybindSetting setting) {
        this.setting = setting;
    }

    private String keyName() {
        if (listening) {
            return "Press a key...";
        }
        if (!setting.isBound()) {
            return "None";
        }
        try {
            return InputUtil.fromKeyCode(new KeyInput(setting.get(), 0, 0))
                    .getLocalizedText().getString();
        } catch (Exception e) {
            return "Key " + setting.get();
        }
    }

    @Override
    protected void renderSelf(UIContext ctx, DrawContext draw) {
        float r = 5f;
        Color bg = ctx.theme().color("surface.overlay")
                .lerp(ctx.theme().color("surface.stroke"), 0.5f * hover.get());
        ctx.renderer().roundedRect(draw, x, y, width, height, r, bg);
        ctx.renderer().roundedOutline(draw, x, y, width, height, r, 1f,
                listening ? ctx.theme().color("accent.primary") : ctx.theme().color("surface.stroke"));
        String label = keyName();
        Color text = listening ? ctx.theme().color("accent.primary")
                : setting.isBound() ? ctx.theme().color("text.primary") : ctx.theme().color("text.disabled");
        float tw = ctx.renderer().textWidth(label);
        ctx.renderer().text(draw, label, x + (width - tw) / 2f,
                y + (height - ctx.renderer().textHeight()) / 2f, text);
    }

    @Override
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        if (button == 0) {
            listening = true;
            ctx.requestFocus(this);
            return true;
        }
        return false;
    }

    @Override
    protected boolean onKey(UIContext ctx, int key, int modifiers) {
        if (!listening) {
            return false;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ESCAPE -> {
                // cancel, keep old bind
            }
            case GLFW.GLFW_KEY_BACKSPACE, GLFW.GLFW_KEY_DELETE -> setting.unbind();
            default -> setting.set(key);
        }
        listening = false;
        ctx.clearFocus();
        return true;
    }

    @Override
    protected void onFocusChanged(boolean focused) {
        if (!focused) {
            listening = false;
        }
    }
}
