package dev.applelauncher.client.hook;

import net.minecraft.client.gui.DrawContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Draws the Apple Client loading screen: flat page colour, the apple mark,
 * the "Apple Client" wordmark and a hairline progress bar. Static because
 * the splash renders before the kernel's services exist.
 *
 * <p>IMPORTANT: this runs while core shaders are still compiling, so it
 * must use ONLY plain fills — no fonts, no textures. Drawing text here
 * poisons the {@code gui_text} pipeline for the whole session. The apple is
 * therefore a small anti-aliased alpha bitmap drawn with fills (asset-free,
 * safe this early); the TTF wordmark only appears once fonts are ready.</p>
 */
public final class SplashPainter {

    private static final Logger LOGGER = LoggerFactory.getLogger("AppleClient/Splash");

    /**
     * Apple silhouette (body, stem, leaf) rendered from the
     * app icon: one row per string, one hex digit (0-f) of alpha per cell.
     */
    private static final String[] APPLE = {
            "000000000000000000000010038abb4000000000",
            "0000000000000000000009f3affffe1000000000",
            "000000000000000000005fdcfffff50000000000",
            "00000000000000000000dfaffffe500000000000",
            "00000000000000000004fbbdda61000000000000",
            "00000000000000000008f5000000000000000000",
            "0000000000000000000bf2000000000000000000",
            "000000000017bdeca61cf16acedb710000000000",
            "0000000008ffffffffeeeeffffffff7000000000",
            "000000009ffffffffffffffffffffff900000000",
            "00000006ffffffffffffffffffffffff60000000",
            "0000000effffffffffffffffffffffffd0000000",
            "0000005ffffffffffffffffffffffffff4000000",
            "0000008ffffffffffffffffffffffffff8000000",
            "000000affffffffffffffffffffffffffa000000",
            "000000cffffffffffffffffffffffffffb000000",
            "000000dffffffffffffffffffffffffffc000000",
            "000000cffffffffffffffffffffffffffc000000",
            "000000bffffffffffffffffffffffffffa000000",
            "0000009ffffffffffffffffffffffffff9000000",
            "0000006ffffffffffffffffffffffffff6000000",
            "0000003ffffffffffffffffffffffffff3000000",
            "0000000effffffffffffffffffffffffe0000000",
            "00000009ffffffffffffffffffffffff80000000",
            "00000003ffffffffffffffffffffffff30000000",
            "00000000cffffffffffffffffffffffc00000000",
            "000000004ffffffffffffffffffffff400000000",
            "000000000bffffffffffffffffffffa000000000",
            "0000000002effffffffffffffffffe2000000000",
            "00000000005ffffffffffffffffff40000000000",
            "000000000006ffffffffffffffff600000000000",
            "0000000000005effffffffffffe5000000000000",
            "00000000000002aefffddfffea20000000000000",
            "0000000000000000110000110000000000000000"
    };

    private static float smoothed;
    private static long fadeStart = -1;
    private static boolean broken;

    private SplashPainter() {
    }

    /** Paint the loading screen; silently disables itself if drawing fails. */
    public static void paint(DrawContext ctx, float progress, boolean complete) {
        if (broken) {
            return;
        }
        try {
            int w = ctx.getScaledWindowWidth();
            int h = ctx.getScaledWindowHeight();

            // Fade out over 500ms once loading completes.
            float alpha = 1f;
            if (complete) {
                if (fadeStart < 0) {
                    fadeStart = System.nanoTime();
                }
                alpha = 1f - Math.min(1f, (System.nanoTime() - fadeStart) / 500_000_000f);
                if (alpha <= 0f) {
                    return;
                }
            }

            smoothed = smoothed + (progress - smoothed) * 0.12f;

            // Backdrop: flat page colour with a faint lift at the top.
            ctx.fillGradient(0, 0, w, h, withAlpha(VisualHooks.bgTop, alpha),
                    withAlpha(VisualHooks.bgBottom, alpha));

            int cx = w / 2;
            int cy = h / 2 - 16;

            // Apple mark: 1 bitmap cell = `cell` GUI px (kept small on tiny windows).
            int cell = h < 200 ? 1 : 2;
            int markW = APPLE[0].length() * cell;
            int markH = APPLE.length * cell;
            drawApple(ctx, cx - markW / 2, cy - markH / 2, cell, VisualHooks.text, alpha);

            // Wordmark below the mark, once the TTF fonts are available.
            int textY = cy + markH / 2 + 10;
            drawTtfWordmark(ctx, cx, textY, alpha);

            // Progress bar: thin track + accent fill (white on black / black on white).
            int barW = Math.min(180, w - 80);
            int barX = cx - barW / 2;
            int barY = textY + 30;
            ctx.fill(barX, barY, barX + barW, barY + 2, withAlpha(VisualHooks.track, alpha));
            int fill = Math.round(barW * Math.max(0f, Math.min(1f, smoothed)));
            if (fill > 0) {
                ctx.fill(barX, barY, barX + fill, barY + 2, withAlpha(VisualHooks.accent, alpha));
            }

            // Percentage in crisp TTF once fonts are up; nothing before that.
            drawTtfPercent(ctx, cx, barY + 9, Math.round(smoothed * 100), alpha);
        } catch (Throwable t) {
            broken = true;
            LOGGER.error("Splash painter failed — falling back to vanilla splash.", t);
        }
    }

    private static boolean ttfBroken;

    /** "Apple" (semibold) + "Client" (lighter), centred; skipped until fonts are ready. */
    private static void drawTtfWordmark(DrawContext ctx, int cx, int y, float alpha) {
        if (ttfBroken) {
            return;
        }
        try {
            var kernel = dev.applelauncher.client.core.AppleClient.get();
            if (kernel == null) {
                return;
            }
            var fonts = kernel.services()
                    .find(dev.applelauncher.client.font.FontManager.class).orElse(null);
            if (fonts == null || !fonts.ready()) {
                return;
            }
            int h = ctx.getScaledWindowHeight();
            float size = h < 200 ? 14f : 20f;
            String a = dev.applelauncher.client.Branding.WORD_1;
            String b = dev.applelauncher.client.Branding.WORD_2;
            float gap = 4f;
            float wa = fonts.width(a, size, true);
            float wb = fonts.width(b, size, true);
            float x = cx - (wa + gap + wb) / 2f;
            fonts.draw(ctx, a, x, y, size, withAlpha(VisualHooks.text, alpha), true);
            fonts.draw(ctx, b, x + wa + gap, y, size,
                    withAlpha(VisualHooks.text, alpha * 0.72f), true);
        } catch (Throwable t) {
            ttfBroken = true;
        }
    }

    /** Percentage readout in TTF; silently skipped before fonts load. */
    private static void drawTtfPercent(DrawContext ctx, int cx, int y, int percent, float alpha) {
        if (ttfBroken) {
            return;
        }
        try {
            var kernel = dev.applelauncher.client.core.AppleClient.get();
            if (kernel == null) {
                return;
            }
            var fonts = kernel.services()
                    .find(dev.applelauncher.client.font.FontManager.class).orElse(null);
            if (fonts == null || !fonts.ready()) {
                return;
            }
            String s = percent + "%";
            float sw = fonts.width(s, 8f, false);
            fonts.draw(ctx, s, cx - sw / 2f, y, 8f, withAlpha(VisualHooks.muted, alpha), false);
        } catch (Throwable t) {
            ttfBroken = true;
        }
    }

    /** Draw the alpha bitmap with fills, merging runs of equal alpha into one fill per row. */
    private static void drawApple(DrawContext ctx, int x, int y, int cell, int rgb, float alpha) {
        for (int row = 0; row < APPLE.length; row++) {
            String line = APPLE[row];
            int col = 0;
            while (col < line.length()) {
                int level = Character.digit(line.charAt(col), 16);
                int end = col + 1;
                while (end < line.length() && Character.digit(line.charAt(end), 16) == level) {
                    end++;
                }
                if (level > 0) {
                    int a = Math.round(level / 15f * 255f * alpha);
                    ctx.fill(x + col * cell, y + row * cell, x + end * cell, y + (row + 1) * cell,
                            (a << 24) | (rgb & 0x00FFFFFF));
                }
                col = end;
            }
        }
    }

    private static int withAlpha(int argb, float alpha) {
        int a = Math.round(((argb >>> 24) & 0xFF) * alpha);
        return (a << 24) | (argb & 0x00FFFFFF);
    }
}
