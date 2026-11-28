package dev.applelauncher.client.ui;

import dev.applelauncher.client.anim.AnimationEngine;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.ThemeManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Host screen for an Apple Client component tree. This is the only place the UI
 * framework touches Minecraft's {@link Screen}: it is used purely as an
 * input/render surface — no vanilla widgets, layouts, or textures. All
 * visuals come from {@link UIComponent}s drawing through the Apple Client renderer.
 */
public abstract class UIRoot extends Screen {

    protected final UIContext ctx;
    private final UIComponent root;
    private double lastMouseX;
    private double lastMouseY;
    private long lastFrameNanos = -1;
    /** Delta of the frame currently rendering; valid inside renderBackdrop. */
    protected float lastDt = 1f / 60f;

    protected UIRoot(String title, Renderer renderer, ThemeManager themes, AnimationEngine animations) {
        super(Text.literal(title));
        this.ctx = new UIContext(renderer, themes, animations);
        this.root = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
            }
        };
    }

    /**
     * Screen-local wall-clock delta. Screens can't rely on the animation
     * engine's clock (it ticks in the in-game HUD pass, which doesn't run
     * on menus), so each UIRoot times its own frames.
     */
    protected float frameDelta() {
        long now = System.nanoTime();
        float dt = lastFrameNanos < 0 ? 1f / 60f
                : Math.min((now - lastFrameNanos) / 1_000_000_000f, 0.1f);
        lastFrameNanos = now;
        return dt;
    }

    /** The invisible root container; build your UI by adding children. */
    public UIComponent root() {
        return root;
    }

    public UIContext context() {
        return ctx;
    }

    @Override
    protected void init() {
        root.setBounds(0, 0, this.width, this.height);
        rebuild(this.width, this.height);
    }

    /** (Re)build the component tree for the given screen size. */
    protected abstract void rebuild(int width, int height);

    /** Backdrop painting before the tree renders (blur, dim, ...). */
    protected void renderBackdrop(UIContext ctx, DrawContext draw) {
    }

    @Override
    public void render(DrawContext draw, int mouseX, int mouseY, float deltaTicks) {
        ctx.setMouse(mouseX, mouseY);
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        float dt = frameDelta();
        this.lastDt = dt;
        try {
            renderBackdrop(ctx, draw);
            // Seasonal particles on menus (in a world the HUD pass already draws them).
            if (dev.applelauncher.client.fx.SeasonFx.menuEnabled()
                    && net.minecraft.client.MinecraftClient.getInstance().world == null) {
                dev.applelauncher.client.fx.SeasonFx.render(draw, ctx.renderer(), this.width, this.height);
            }
            root.update(ctx, dt);
            root.render(ctx, draw);
        } catch (Throwable t) {
            // A broken component must never crash the game loop.
            org.slf4j.LoggerFactory.getLogger("AppleClient/UI").error("UI render failed.", t);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        ctx.clearFocus();
        return root.mouseClicked(ctx, click.x(), click.y(), click.button());
    }

    @Override
    public boolean mouseReleased(Click click) {
        return root.mouseReleased(ctx, click.x(), click.y(), click.button());
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        return root.mouseDragged(ctx, click.x(), click.y(), dx, dy, click.button());
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        return root.mouseScrolled(ctx, mx, my, vertical);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (root.keyPressed(ctx, input.key(), input.modifiers())) {
            return true;
        }
        if (input.key() == GLFW.GLFW_KEY_ESCAPE && ctx.focused() != null) {
            ctx.clearFocus();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (input.isValidChar()) {
            String s = input.asString();
            boolean consumed = false;
            for (int i = 0; i < s.length(); i++) {
                consumed |= root.charTyped(ctx, s.charAt(i));
            }
            return consumed;
        }
        return false;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    protected double mouseX() {
        return lastMouseX;
    }

    protected double mouseY() {
        return lastMouseY;
    }
}
