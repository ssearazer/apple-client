package dev.applelauncher.client.ui;

import dev.applelauncher.client.anim.AnimatedValue;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Base of the retained-mode component tree. A component owns a rectangle
 * (absolute GUI coordinates), children, hover/press spring animations, and
 * receives input events top-down (children first, front to back).
 *
 * <p>Subclasses override {@link #renderSelf} and the {@code on*} handlers.
 * Handlers return true to consume the event.</p>
 */
public abstract class UIComponent {

    protected float x;
    protected float y;
    protected float width;
    protected float height;

    private UIComponent parent;
    private final List<UIComponent> children = new ArrayList<>();
    private boolean visible = true;

    /** Spring-animated 0-1 hover amount, driven every frame. */
    protected final AnimatedValue hover = new AnimatedValue(0f).spring(420f, 30f);
    /** Spring-animated 0-1 press amount. */
    protected final AnimatedValue press = new AnimatedValue(0f).spring(600f, 34f);

    private boolean hovered;
    private boolean pressed;

    // --- geometry --------------------------------------------------------

    public void setBounds(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        onLayout();
    }

    public void setPosition(float x, float y) {
        setBounds(x, y, width, height);
    }

    public void setSize(float width, float height) {
        setBounds(x, y, width, height);
    }

    public float x() {
        return x;
    }

    public float y() {
        return y;
    }

    public float width() {
        return width;
    }

    public float height() {
        return height;
    }

    public boolean contains(double px, double py) {
        return px >= x && px < x + width && py >= y && py < y + height;
    }

    /** Recompute children bounds; called whenever this component is resized. */
    protected void onLayout() {
    }

    // --- tree ------------------------------------------------------------

    public void addChild(UIComponent child) {
        child.parent = this;
        children.add(child);
    }

    public void removeChild(UIComponent child) {
        if (children.remove(child)) {
            child.parent = null;
        }
    }

    public void clearChildren() {
        children.forEach(c -> c.parent = null);
        children.clear();
    }

    public List<UIComponent> children() {
        return children;
    }

    public UIComponent parent() {
        return parent;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    // --- state -----------------------------------------------------------

    public boolean isHovered() {
        return hovered;
    }

    public boolean isPressed() {
        return pressed;
    }

    public boolean isFocused(UIContext ctx) {
        return ctx.focused() == this;
    }

    // --- frame update ----------------------------------------------------

    /**
     * Advance interaction animations and hover state; called once per frame
     * before rendering. Recurses through visible children.
     */
    public void update(UIContext ctx, float dt) {
        boolean nowHovered = contains(ctx.mouseX(), ctx.mouseY());
        if (nowHovered != hovered) {
            hovered = nowHovered;
            hover.springTo(nowHovered ? 1f : 0f);
        }
        hover.update(dt);
        press.update(dt);
        for (UIComponent child : children) {
            if (child.visible) {
                child.update(ctx, dt);
            }
        }
    }

    // --- rendering -------------------------------------------------------

    /** Render this component then its children. */
    public final void render(UIContext ctx, DrawContext draw) {
        if (!visible) {
            return;
        }
        renderSelf(ctx, draw);
        for (UIComponent child : children) {
            child.render(ctx, draw);
        }
        renderOverlay(ctx, draw);
    }

    /** Draw this component's own visuals (before children). */
    protected abstract void renderSelf(UIContext ctx, DrawContext draw);

    /** Draw above children (tooltips, focus rings). Default: nothing. */
    protected void renderOverlay(UIContext ctx, DrawContext draw) {
    }

    // --- input (return true to consume) ----------------------------------

    public boolean mouseClicked(UIContext ctx, double mx, double my, int button) {
        for (int i = children.size() - 1; i >= 0; i--) {
            UIComponent child = children.get(i);
            if (child.visible && child.mouseClicked(ctx, mx, my, button)) {
                return true;
            }
        }
        if (contains(mx, my)) {
            pressed = true;
            press.springTo(1f);
            return onMouseDown(ctx, mx, my, button);
        }
        return false;
    }

    public boolean mouseReleased(UIContext ctx, double mx, double my, int button) {
        boolean wasPressed = pressed;
        pressed = false;
        press.springTo(0f);
        for (int i = children.size() - 1; i >= 0; i--) {
            UIComponent child = children.get(i);
            if (child.visible && child.mouseReleased(ctx, mx, my, button)) {
                return true;
            }
        }
        if (wasPressed && contains(mx, my)) {
            return onClick(ctx, mx, my, button);
        }
        return false;
    }

    public boolean mouseDragged(UIContext ctx, double mx, double my, double dx, double dy, int button) {
        for (int i = children.size() - 1; i >= 0; i--) {
            UIComponent child = children.get(i);
            if (child.visible && child.mouseDragged(ctx, mx, my, dx, dy, button)) {
                return true;
            }
        }
        return pressed && onDrag(ctx, mx, my, dx, dy, button);
    }

    public boolean mouseScrolled(UIContext ctx, double mx, double my, double delta) {
        for (int i = children.size() - 1; i >= 0; i--) {
            UIComponent child = children.get(i);
            if (child.visible && child.mouseScrolled(ctx, mx, my, delta)) {
                return true;
            }
        }
        return contains(mx, my) && onScroll(ctx, delta);
    }

    public boolean keyPressed(UIContext ctx, int key, int modifiers) {
        if (isFocused(ctx) && onKey(ctx, key, modifiers)) {
            return true;
        }
        for (int i = children.size() - 1; i >= 0; i--) {
            UIComponent child = children.get(i);
            if (child.visible && child.keyPressed(ctx, key, modifiers)) {
                return true;
            }
        }
        return false;
    }

    public boolean charTyped(UIContext ctx, char chr) {
        if (isFocused(ctx) && onChar(ctx, chr)) {
            return true;
        }
        for (int i = children.size() - 1; i >= 0; i--) {
            UIComponent child = children.get(i);
            if (child.visible && child.charTyped(ctx, chr)) {
                return true;
            }
        }
        return false;
    }

    // Subclass hooks — defaults do nothing / don't consume.

    protected boolean onMouseDown(UIContext ctx, double mx, double my, int button) {
        return false;
    }

    /** Full press-release on this component. */
    protected boolean onClick(UIContext ctx, double mx, double my, int button) {
        return false;
    }

    protected boolean onDrag(UIContext ctx, double mx, double my, double dx, double dy, int button) {
        return false;
    }

    protected boolean onScroll(UIContext ctx, double delta) {
        return false;
    }

    protected boolean onKey(UIContext ctx, int key, int modifiers) {
        return false;
    }

    protected boolean onChar(UIContext ctx, char chr) {
        return false;
    }

    protected void onFocusChanged(boolean focused) {
    }
}
