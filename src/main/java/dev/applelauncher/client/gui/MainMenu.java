package dev.applelauncher.client.gui;

import dev.applelauncher.client.Branding;
import dev.applelauncher.client.anim.AnimatedValue;
import dev.applelauncher.client.anim.AnimationEngine;
import dev.applelauncher.client.anim.Easing;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.theme.ThemeManager;
import dev.applelauncher.client.ui.UIComponent;
import dev.applelauncher.client.ui.UIContext;
import dev.applelauncher.client.ui.UIRoot;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;

/**
 * The Apple Client home screen: a flat monochrome page with the apple mark
 * (orbit ring included), the "Apple Client" wordmark and a column of
 * flat buttons — one filled primary, the rest hairline cards.
 * Pure custom rendering: no vanilla widgets, textures or panorama.
 */
public final class MainMenu extends UIRoot {

    private final AnimatedValue entrance = new AnimatedValue(0f);

    public MainMenu(Renderer renderer, ThemeManager themes, AnimationEngine animations) {
        super("Apple Client Home", renderer, themes, animations);
        entrance.animateTo(1f, 0.7f, Easing.CUBIC_OUT);
    }

    /** Layout: the logo + button stack is one vertically centered block. */
    private static final float BTN_H = 24;
    private static final float BTN_GAP = 8;
    private static final int BTN_COUNT = 4;
    private static final float LOGO_SIZE = 52;  // apple mark
    private static final float LOGO_H = 104;    // mark + wordmark + subtitle
    private static final float BLOCK_GAP = 22;  // subtitle to first button

    /** Shrink factor for small windows: 1 = full size, down to 0.55. */
    private float layoutScale() {
        float full = LOGO_H + BLOCK_GAP + BTN_COUNT * (BTN_H + BTN_GAP) - BTN_GAP;
        float available = height - 36; // top+bottom margins
        return Math.max(0.55f, Math.min(1f, available / full));
    }

    private float blockHeight() {
        float s = layoutScale();
        return (LOGO_H + BLOCK_GAP) * s + BTN_COUNT * (BTN_H + BTN_GAP) * s - BTN_GAP * s;
    }

    private float blockTop() {
        // Bias slightly upward, clamp so nothing ever clips.
        return Math.max(18, (height - blockHeight()) * 0.42f);
    }

    @Override
    protected void renderBackdrop(UIContext ctx, DrawContext draw) {
        entrance.update(lastDt);
        float in = entrance.get();

        // Flat page colour with the faintest lift at the top (card -> page).
        ctx.renderer().gradientV(draw, 0, 0, width, height,
                ctx.theme().color("surface.raised"), ctx.theme().color("surface.base"));

        float s = layoutScale();
        float cx = width / 2f;
        float top = blockTop();

        // Apple mark: eases in from 88% size, as a soft intro.
        float mark = LOGO_SIZE * s * (0.88f + 0.12f * in);
        ctx.renderer().texture(draw, Branding.LOGO, cx - mark / 2f,
                top + (LOGO_SIZE * s - mark) / 2f, mark, mark,
                ctx.theme().color("text.primary").fade(in));

        // Wordmark: "Apple" semibold + "Client" lighter, centred as one line.
        float titleSize = 22f * s;
        float w1 = ctx.renderer().brandWidth(Branding.WORD_1, titleSize);
        float gap = 5f * s;
        float w2 = ctx.renderer().brandWidth(Branding.WORD_2, titleSize);
        float wx = cx - (w1 + gap + w2) / 2f;
        float wy = top + (LOGO_SIZE + 12) * s;
        ctx.renderer().brand(draw, Branding.WORD_1, wx, wy, titleSize,
                ctx.theme().color("text.primary").fade(in));
        ctx.renderer().brand(draw, Branding.WORD_2, wx + w1 + gap, wy, titleSize,
                ctx.theme().color("text.primary").fade(0.72f * in));

        // Subtitle in muted text.
        String sub = "Minecraft " + Branding.MINECRAFT;
        float subSize = 9f * s;
        float sw = ctx.renderer().brandWidth(sub, subSize);
        ctx.renderer().brand(draw, sub, cx - sw / 2f, wy + 30 * s, subSize,
                ctx.theme().color("text.secondary").fade(in));
    }

    @Override
    protected void rebuild(int width, int height) {
        root().clearChildren();
        MinecraftClient client = MinecraftClient.getInstance();

        float s = layoutScale();
        float cx = width / 2f;
        float btnW = 200 * s;
        float btnH = BTN_H * s;
        float btnGap = BTN_GAP * s;
        float firstY = blockTop() + (LOGO_H + BLOCK_GAP) * s;

        String[][] buttons = {
                {"Singleplayer", "sp", "1"},
                {"Multiplayer", "mp", "0"},
                {"Settings", "opts", "0"},
                {"Quit", "quit", "0"},
        };
        float y = firstY;
        for (String[] entry : buttons) {
            final String label = entry[0];
            final String action = entry[1];
            final boolean primary = entry[2].equals("1");
            UIComponent pill = new UIComponent() {
                @Override
                protected void renderSelf(UIContext ctx, DrawContext draw) {
                    float r = 6f;
                    // active:scale-[0.98] — a hair of grow on hover, shrink on press.
                    float grow = 1f * hover.get() - 1f * press.get();
                    float bx = x - grow;
                    float bw = width + 2 * grow;

                    if (primary) {
                        // bg-accent text-accent-fg, hover:opacity-90
                        Color bg = ctx.theme().color("accent.primary")
                                .lerp(ctx.theme().color("surface.base"), 0.10f * hover.get());
                        ctx.renderer().roundedRect(draw, bx, y, bw, height, r, bg);
                    } else {
                        // border-line bg-card, hover:bg-hover
                        Color bg = ctx.theme().color("surface.raised")
                                .lerp(ctx.theme().color("surface.overlay"), hover.get());
                        ctx.renderer().roundedRect(draw, bx, y, bw, height, r, bg);
                        ctx.renderer().roundedOutline(draw, bx, y, bw, height, r, 1f,
                                ctx.theme().color("surface.stroke"));
                    }

                    Color text = primary ? ctx.theme().color("accent.contrast")
                            : ctx.theme().color("text.primary");
                    float tw = ctx.renderer().titleWidth(label, 9f);
                    ctx.renderer().title(draw, label, x + (width - tw) / 2f,
                            y + (height - 9f) / 2f, 9f, text);
                }

                @Override
                protected boolean onClick(UIContext ctx, double mx, double my, int button) {
                    navigate(client, action);
                    return true;
                }
            };
            pill.setBounds(cx - btnW / 2, y, btnW, btnH);
            root().addChild(pill);
            y += btnH + btnGap;
        }

        // Corner strip: build stamp, bottom left. The component has
        // no bounds of its own (it must not catch clicks), so the screen size is
        // captured here instead of read from the component's zero-sized fields.
        final float screenH = height;
        UIComponent strip = new UIComponent() {
            @Override
            protected void renderSelf(UIContext ctx, DrawContext draw) {
                ctx.renderer().text(draw, Branding.NAME + " " + Branding.VERSION
                                + " (" + Branding.MINECRAFT + ")", 10, screenH - 16,
                        ctx.theme().color("text.disabled"));
            }
        };
        strip.setBounds(0, 0, 0, 0); // draws directly; no hit area
        root().addChild(strip);
    }

    private void navigate(MinecraftClient client, String action) {
        switch (action) {
            case "sp" -> client.setScreen(new SelectWorldScreen(this));
            case "mp" -> client.setScreen(new MultiplayerScreen(this));
            case "opts" -> client.setScreen(new OptionsScreen(this, client.options));
            case "quit" -> client.scheduleStop();
            default -> {
            }
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        // Home is the root screen; Esc does nothing here.
    }
}
