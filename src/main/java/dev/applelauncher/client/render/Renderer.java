package dev.applelauncher.client.render;

import dev.applelauncher.client.core.Service;
import dev.applelauncher.client.core.ServiceRegistry;
import dev.applelauncher.client.theme.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.util.Identifier;

/**
 * The Apple Client 2D render engine. Every piece of Apple Client UI draws through this —
 * never through raw {@link DrawContext} — so all chrome shares one visual
 * language and one place to evolve it.
 *
 * <p>Rounded shapes, outlines, shadows and glows are 9-sliced from
 * antialiased alpha masks generated at runtime by {@link TextureFactory}
 * and tinted at draw time, so any radius/color combination is cheap and
 * crisp at any GUI scale.</p>
 */
public final class Renderer implements Service {

    private TextureFactory textures;

    @Override
    public String name() {
        return "render-engine";
    }

    @Override
    public void init(ServiceRegistry registry) {
        textures = new TextureFactory();
    }

    public TextureFactory textures() {
        return textures;
    }

    // --- rectangles ------------------------------------------------------

    /** Plain axis-aligned fill. */
    public void rect(DrawContext ctx, float x, float y, float w, float h, Color color) {
        ctx.fill(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), color.argb());
    }

    /** Window GUI scale — masks are baked at this supersampling factor. */
    private static int guiScale() {
        return Math.max(1, MinecraftClient.getInstance().getWindow().getScaleFactor());
    }

    /** Filled rounded rectangle. */
    public void roundedRect(DrawContext ctx, float x, float y, float w, float h, float radius, Color color) {
        int r = clampRadius(radius, w, h);
        if (r <= 0) {
            rect(ctx, x, y, w, h, color);
            return;
        }
        int s = guiScale();
        nineSlice(ctx, textures.roundedRect(r, s), x, y, w, h, 2 * r + 4, s, color);
    }

    /**
     * True pill (fully semicircular ends): two circle caps + a centre fill.
     * Use for switches/sliders where the 9-slice radius clamp would flatten
     * the ends. Color must be opaque-ish; caps and body overlap slightly.
     */
    public void pill(DrawContext ctx, float x, float y, float w, float h, Color color) {
        float r = h / 2f;
        if (w <= h) {
            circle(ctx, x + w / 2f, y + r, r, color);
            return;
        }
        circle(ctx, x + r, y + r, r, color);
        circle(ctx, x + w - r, y + r, r, color);
        rect(ctx, x + r, y, w - 2 * r, h, color);
    }

    /** Rounded rectangle outline of the given stroke width. */
    public void roundedOutline(DrawContext ctx, float x, float y, float w, float h,
                               float radius, float stroke, Color color) {
        int r = clampRadius(radius, w, h);
        if (r <= 0) {
            // Degenerate to four thin fills.
            rect(ctx, x, y, w, stroke, color);
            rect(ctx, x, y + h - stroke, w, stroke, color);
            rect(ctx, x, y + stroke, stroke, h - 2 * stroke, color);
            rect(ctx, x + w - stroke, y + stroke, stroke, h - 2 * stroke, color);
            return;
        }
        int s = guiScale();
        nineSlice(ctx, textures.roundedOutline(r, stroke, s), x, y, w, h, 2 * r + 4, s, color);
    }

    // --- shadow / glow ---------------------------------------------------

    /**
     * Drop shadow behind a rounded rect of the same geometry. Draw this
     * BEFORE the body. {@code blur} is the falloff distance in pixels.
     */
    public void shadow(DrawContext ctx, float x, float y, float w, float h,
                       float radius, int blur, Color color) {
        int r = Math.max(1, clampRadius(radius, w, h));
        int pad = TextureFactory.pad(blur);
        int s = guiScale();
        int tex = 2 * r + 2 + 2 * pad;
        nineSlice(ctx, textures.shadow(r, blur, s),
                x - pad, y - pad, w + 2 * pad, h + 2 * pad, tex, s, color);
    }

    /** Glow is a shadow in an accent color — alias for readability at call sites. */
    public void glow(DrawContext ctx, float x, float y, float w, float h,
                     float radius, int blur, Color color) {
        shadow(ctx, x, y, w, h, radius, blur, color);
    }

    // --- gradients -------------------------------------------------------

    /** Vertical gradient fill (top color to bottom color). */
    public void gradientV(DrawContext ctx, float x, float y, float w, float h, Color top, Color bottom) {
        ctx.fillGradient(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h),
                top.argb(), bottom.argb());
    }

    /** Horizontal gradient fill, banded — plenty for UI accents. */
    public void gradientH(DrawContext ctx, float x, float y, float w, float h, Color left, Color right) {
        int bands = Math.max(2, Math.min(48, Math.round(w / 4f)));
        float bandW = w / bands;
        for (int i = 0; i < bands; i++) {
            Color c = left.lerp(right, (i + 0.5f) / bands);
            ctx.fill(Math.round(x + i * bandW), Math.round(y),
                    Math.round(x + (i + 1) * bandW), Math.round(y + h), c.argb());
        }
    }

    // --- circles ---------------------------------------------------------

    /** Antialiased filled circle centred at (cx, cy). */
    public void circle(DrawContext ctx, float cx, float cy, float radius, Color color) {
        int r = Math.max(1, Math.round(radius));
        int s = guiScale();
        Identifier id = textures.circle(r, s);
        int logical = 2 * r + 2;
        int tex = logical * s;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, id,
                Math.round(cx - logical / 2f), Math.round(cy - logical / 2f),
                0, 0, logical, logical, tex, tex, tex, tex, color.argb());
    }

    // --- textures --------------------------------------------------------

    /** Draw an arbitrary texture stretched into the given box, tinted white. */
    public void texture(DrawContext ctx, Identifier id, float x, float y, float w, float h) {
        texture(ctx, id, x, y, w, h, Color.rgb(255, 255, 255));
    }

    /** Draw an arbitrary texture stretched into the given box with a tint. */
    public void texture(DrawContext ctx, Identifier id, float x, float y, float w, float h, Color tint) {
        int wi = Math.round(w);
        int hi = Math.round(h);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, id, Math.round(x), Math.round(y),
                0, 0, wi, hi, wi, hi, tint.argb());
    }

    // --- clipping --------------------------------------------------------

    /** Push a scissor region; nested calls intersect. Always pair with {@link #popClip}. */
    public void pushClip(DrawContext ctx, float x, float y, float w, float h) {
        ctx.enableScissor(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h));
    }

    public void popClip(DrawContext ctx) {
        ctx.disableScissor();
    }

    // --- text ------------------------------------------------------------

    /** Default UI text size in logical pixels. */
    public static final float TEXT_SIZE = 9f;

    private dev.applelauncher.client.font.FontManager fonts;

    /** Installed by the FontManager service once TTF fonts are loaded. */
    public void setFontManager(dev.applelauncher.client.font.FontManager fonts) {
        this.fonts = fonts;
    }

    /** Draw a text string; returns its width for layout. */
    public int text(DrawContext ctx, String text, float x, float y, Color color) {
        text = dev.applelauncher.client.lang.Lang.tr(text);
        if (fonts != null && fonts.ready()) {
            return Math.round(fonts.draw(ctx, text, x, y, TEXT_SIZE, color.argb(), false));
        }
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        ctx.drawText(font, text, Math.round(x), Math.round(y), color.argb(), false);
        return font.getWidth(text);
    }

    /** Draw semi-bold text at an arbitrary size (headings, branding). */
    public float title(DrawContext ctx, String text, float x, float y, float size, Color color) {
        text = dev.applelauncher.client.lang.Lang.tr(text);
        if (fonts != null && fonts.ready()) {
            return fonts.draw(ctx, text, x, y, size, color.argb(), true);
        }
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        ctx.drawText(font, text, Math.round(x), Math.round(y), color.argb(), false);
        return font.getWidth(text);
    }

    /** Semi-bold text that is never translated (the Apple Client wordmark). */
    public float brand(DrawContext ctx, String text, float x, float y, float size, Color color) {
        if (fonts != null && fonts.ready()) {
            return fonts.draw(ctx, text, x, y, size, color.argb(), true);
        }
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        ctx.drawText(font, text, Math.round(x), Math.round(y), color.argb(), false);
        return font.getWidth(text);
    }

    public float brandWidth(String text, float size) {
        if (fonts != null && fonts.ready()) {
            return fonts.width(text, size, true);
        }
        return MinecraftClient.getInstance().textRenderer.getWidth(text);
    }

    public float titleWidth(String text, float size) {
        text = dev.applelauncher.client.lang.Lang.tr(text);
        if (fonts != null && fonts.ready()) {
            return fonts.width(text, size, true);
        }
        return MinecraftClient.getInstance().textRenderer.getWidth(text);
    }

    public int textWidth(String text) {
        text = dev.applelauncher.client.lang.Lang.tr(text);
        if (fonts != null && fonts.ready()) {
            return Math.round(fonts.width(text, TEXT_SIZE, false));
        }
        return MinecraftClient.getInstance().textRenderer.getWidth(text);
    }

    public int textHeight() {
        return fonts != null && fonts.ready() ? Math.round(TEXT_SIZE)
                : MinecraftClient.getInstance().textRenderer.fontHeight;
    }

    // --- internals -------------------------------------------------------

    /**
     * Draw a 9-slice of a square mask texture whose LOGICAL layout is
     * {@code logicalTex} px with a 2px stretchable centre strip, baked at
     * {@code s}x supersampling (physical size = logicalTex * s). Destination
     * coordinates are logical GUI px; UVs address the physical texture.
     */
    private void nineSlice(DrawContext ctx, Identifier id, float x, float y, float w, float h,
                           int logicalTex, int s, Color color) {
        int corner = (logicalTex - 2) / 2;
        int xi = Math.round(x);
        int yi = Math.round(y);
        int wi = Math.round(w);
        int hi = Math.round(h);
        int tint = color.argb();
        int tex = logicalTex * s;

        if (wi < 2 * corner || hi < 2 * corner) {
            // Stretch the whole mask into the target (explicit full region).
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, id, xi, yi, 0, 0, wi, hi, tex, tex, tex, tex, tint);
            return;
        }

        int c = corner;
        int midW = wi - 2 * c;
        int midH = hi - 2 * c;
        int pc = c * s;       // physical corner size
        int pm = 2 * s;       // physical middle strip
        int far = (c + 2) * s; // physical offset of the far corner

        // Corners
        slice(ctx, id, xi, yi, c, c, 0, 0, pc, pc, tex, tint);
        slice(ctx, id, xi + wi - c, yi, c, c, far, 0, pc, pc, tex, tint);
        slice(ctx, id, xi, yi + hi - c, c, c, 0, far, pc, pc, tex, tint);
        slice(ctx, id, xi + wi - c, yi + hi - c, c, c, far, far, pc, pc, tex, tint);

        // Edges
        if (midW > 0) {
            slice(ctx, id, xi + c, yi, midW, c, pc, 0, pm, pc, tex, tint);
            slice(ctx, id, xi + c, yi + hi - c, midW, c, pc, far, pm, pc, tex, tint);
        }
        if (midH > 0) {
            slice(ctx, id, xi, yi + c, c, midH, 0, pc, pc, pm, tex, tint);
            slice(ctx, id, xi + wi - c, yi + c, c, midH, far, pc, pc, pm, tex, tint);
        }

        // Center
        if (midW > 0 && midH > 0) {
            slice(ctx, id, xi + c, yi + c, midW, midH, pc, pc, pm, pm, tex, tint);
        }
    }

    private void slice(DrawContext ctx, Identifier id, int x, int y, int w, int h,
                       float u, float v, int regionW, int regionH, int texSize, int tint) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, u, v, w, h,
                regionW, regionH, texSize, texSize, tint);
    }

    private static int clampRadius(float radius, float w, float h) {
        // Corners must fit the 9-slice grid (2*(r+2) <= min side), otherwise
        // the mask gets stretched and looks blurry/distorted. True pills
        // (r == h/2) therefore render at r = h/2 - 2 — visually identical
        // at UI sizes, but always crisp.
        int max = (int) ((Math.min(w, h) - 4) / 2f);
        return Math.max(0, Math.min(Math.round(radius), max));
    }
}
