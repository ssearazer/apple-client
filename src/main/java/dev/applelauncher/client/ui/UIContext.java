package dev.applelauncher.client.ui;

import dev.applelauncher.client.anim.AnimationEngine;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Theme;
import dev.applelauncher.client.theme.ThemeManager;

/**
 * Per-frame context handed down the component tree: services the UI needs
 * plus the current mouse position. One instance lives per {@link UIRoot}.
 */
public final class UIContext {

    private final Renderer renderer;
    private final ThemeManager themes;
    private final AnimationEngine animations;

    private double mouseX;
    private double mouseY;
    private UIComponent focused;

    public UIContext(Renderer renderer, ThemeManager themes, AnimationEngine animations) {
        this.renderer = renderer;
        this.themes = themes;
        this.animations = animations;
    }

    public Renderer renderer() {
        return renderer;
    }

    public Theme theme() {
        return themes.active();
    }

    public ThemeManager themes() {
        return themes;
    }

    public AnimationEngine animations() {
        return animations;
    }

    public double mouseX() {
        return mouseX;
    }

    public double mouseY() {
        return mouseY;
    }

    void setMouse(double x, double y) {
        this.mouseX = x;
        this.mouseY = y;
    }

    /** The component with keyboard focus, or null. */
    public UIComponent focused() {
        return focused;
    }

    public void requestFocus(UIComponent component) {
        if (focused == component) {
            return;
        }
        UIComponent previous = focused;
        focused = component;
        if (previous != null) {
            previous.onFocusChanged(false);
        }
        if (component != null) {
            component.onFocusChanged(true);
        }
    }

    public void clearFocus() {
        requestFocus(null);
    }
}
