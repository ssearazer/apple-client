package dev.applelauncher.client.hud;

import dev.applelauncher.client.anim.AnimationEngine;
import dev.applelauncher.client.gui.GuiService;

import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.theme.ThemeManager;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import dev.applelauncher.client.ui.UIRoot;


import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

/**
 * The HUD editor tab: a widget panel on the right (enable/disable with
 * switches — no middle-click gymnastics) and a live drag canvas. Drag to
 * move, Shift snaps to an 8px grid, centre guides appear near the axes.
 * Layout saves on close.
 */
public final class HudEditor extends UIRoot {

    private static final int GRID = 8;

    /** Reserved strip at the top for the floating tab switcher. */
    private static final float TOP = 44;

    private final HudManager hud;
    private final GuiService gui;
    private HudWidget dragging;
    private float dragOffX;
    private float dragOffY;
    private boolean snap;

    public HudEditor(Renderer renderer, ThemeManager themes, AnimationEngine animations,
                     HudManager hud, GuiService gui) {
        super("Apple Client HUD Editor", renderer, themes, animations);
        this.hud = hud;
        this.gui = gui;
    }

    @Override
    protected void init() {
        super.init();
        hud.setSuspended(true); // editor draws the widgets itself
    }

    @Override
    public void close() {
        hud.setSuspended(false);
        gui.saveNow();
        super.close();
    }

    @Override
    protected void rebuild(int width, int height) {
        root().clearChildren();
        MinecraftClient client = MinecraftClient.getInstance();

        // Single action, top-center: back to the Widgets tab of the menu.
        // The editor itself is a pure drag canvas — toggling lives there.
        UIComponent back = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                float r = 6f;
                Color bg = ctx.theme().color("surface.raised").fade(0.95f)
                        .lerp(ctx.theme().color("surface.overlay"), hover.get());
                ctx.renderer().shadow(draw, x, y + 2, width, height, r, 8,
                        ctx.theme().color("shadow").fade(0.7f));
                ctx.renderer().roundedRect(draw, x, y, width, height, r, bg);
                ctx.renderer().roundedOutline(draw, x, y, width, height, r, 1f,
                        ctx.theme().color("surface.stroke")
                                .lerp(ctx.theme().color("accent.primary"), 0.6f * hover.get()));
                String label = "<  Back to Widgets";
                float tw = ctx.renderer().textWidth(label);
                ctx.renderer().text(draw, label, x + (width - tw) / 2f,
                        y + (height - ctx.renderer().textHeight()) / 2f,
                        ctx.theme().color("text.secondary")
                                .lerp(ctx.theme().color("text.primary"), hover.get()));
            }

            @Override
            protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                hud.setSuspended(false);
                gui.saveNow();
                gui.openWidgets(client);
                return true;
            }
        };
        back.setBounds((width - 150) / 2f, 10, 150, 24);
        root().addChild(back);
    }

    @Override
    protected void renderBackdrop(UIContext ctx, DrawContext draw) {
        ctx.renderer().rect(draw, 0, 0, width, height, ctx.theme().color("surface.base").fade(0.55f));

        // Faint dot grid communicates snapping.
        Color dot = ctx.theme().color("text.disabled").fade(0.22f);
        for (int gx = GRID * 4; gx < width; gx += GRID * 4) {
            for (int gy = (int) TOP + GRID * 4; gy < height; gy += GRID * 4) {
                ctx.renderer().rect(draw, gx, gy, 1, 1, dot);
            }
        }

        // Widgets + selection chrome.
        for (HudWidget widget : hud.all()) {
            float wx = widget.resolveX(width);
            float wy = widget.resolveY(height);
            widget.render(draw, ctx.renderer(), ctx.theme(), wx, wy, 0f);

            boolean isDragging = widget == dragging;
            boolean hovered = mouseX() >= wx && mouseX() < wx + widget.width()
                    && mouseY() >= wy && mouseY() < wy + widget.height();
            if (isDragging || hovered) {
                Color ring = widget.isEnabled()
                        ? ctx.theme().color("accent.primary")
                        : ctx.theme().color("text.disabled");
                ctx.renderer().roundedOutline(draw, wx - 2, wy - 2,
                        widget.width() + 4, widget.height() + 4,
                        6f, 1.5f, ring.fade(isDragging ? 1f : 0.7f));
            }
            if (!widget.isEnabled()) {
                ctx.renderer().roundedRect(draw, wx, wy, widget.width(), widget.height(),
                        5f, ctx.theme().color("surface.base").fade(0.55f));
            }
        }

        // Alignment guides while dragging.
        if (dragging != null) {
            float wx = dragging.resolveX(width);
            float wy = dragging.resolveY(height);
            Color guide = ctx.theme().color("accent.primary").fade(0.6f);
            float cx = wx + dragging.width() / 2f;
            float cy = wy + dragging.height() / 2f;
            if (Math.abs(cx - width / 2f) < 3) {
                ctx.renderer().rect(draw, width / 2f, TOP, 1, height - TOP, guide);
            }
            if (Math.abs(cy - height / 2f) < 3) {
                ctx.renderer().rect(draw, 0, height / 2f, width, 1, guide);
            }
        }

        // Hint strip.
        String hint = "Drag widgets to move   |   Shift = snap to grid   |   Esc = save & close";
        float hw = ctx.renderer().textWidth(hint);
        ctx.renderer().text(draw, hint, (width - hw) / 2f, height - 18,
                ctx.theme().color("text.secondary"));
    }

    // --- input: component tree first, then canvas drag -------------------

    @Override
    public boolean mouseClicked(net.minecraft.client.gui.Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) {
            return true;
        }
        if (click.button() == 0) {
            HudWidget hit = widgetAt(click.x(), click.y());
            if (hit != null) {
                dragging = hit;
                dragOffX = (float) (click.x() - hit.resolveX(width));
                dragOffY = (float) (click.y() - hit.resolveY(height));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.gui.Click click, double dx, double dy) {
        if (dragging == null) {
            return super.mouseDragged(click, dx, dy);
        }
        float nx = (float) (click.x() - dragOffX);
        float ny = (float) (click.y() - dragOffY);
        if (snap) {
            nx = Math.round(nx / GRID) * GRID;
            ny = Math.round(ny / GRID) * GRID;
        }
        // Center-line snapping.
        float cx = nx + dragging.width() / 2f;
        float cy = ny + dragging.height() / 2f;
        if (Math.abs(cx - width / 2f) < 4) {
            nx = width / 2f - dragging.width() / 2f;
        }
        if (Math.abs(cy - height / 2f) < 4) {
            ny = height / 2f - dragging.height() / 2f;
        }
        nx = Math.max(0, Math.min(width - dragging.width(), nx));
        ny = Math.max(0, Math.min(height - dragging.height(), ny));
        dragging.placeAt(nx, ny, width, height);
        return true;
    }

    @Override
    public boolean mouseReleased(net.minecraft.client.gui.Click click) {
        if (dragging != null) {
            dragging = null;
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_LEFT_SHIFT || input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            snap = true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean keyReleased(net.minecraft.client.input.KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_LEFT_SHIFT || input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            snap = false;
        }
        return super.keyReleased(input);
    }

    private HudWidget widgetAt(double mx, double my) {
        for (HudWidget widget : hud.all()) {
            float wx = widget.resolveX(width);
            float wy = widget.resolveY(height);
            if (mx >= wx && mx < wx + widget.width() && my >= wy && my < wy + widget.height()) {
                return widget;
            }
        }
        return null;
    }
}
