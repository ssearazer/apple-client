package dev.applelauncher.client.hook;

import net.minecraft.client.gui.DrawContext;

/**
 * Paints the Apple Client look over transitional screens ("Loading terrain",
 * "Preparing resources", connect/progress screens). Static like
 * {@link SplashPainter} because these screens outlive any one service, but
 * unlike the splash the kernel IS up here, so TTF text is available.
 */
public final class TransitionPainter {

    private TransitionPainter() {
    }

    /**
     * Full-screen Apple Client backdrop with centered status + optional progress.
     *
     * @param progress 0..1, or -1 for indeterminate
     * @return false if painting failed (caller should fall back to vanilla)
     */
    public static boolean paint(DrawContext ctx, String status, float progress) {
        try {
            var kernel = dev.applelauncher.client.core.AppleClient.get();
            var fonts = kernel == null ? null : kernel.services()
                    .find(dev.applelauncher.client.font.FontManager.class).orElse(null);
            if (fonts == null || !fonts.ready()) {
                return false;
            }

            int w = ctx.getScaledWindowWidth();
            int h = ctx.getScaledWindowHeight();
            ctx.fillGradient(0, 0, w, h, VisualHooks.bgTop, VisualHooks.bgBottom);

            int cx = w / 2;
            int cy = h / 2;

            // Small wordmark above the status: "Apple" semibold + "Client" lighter.
            String a = dev.applelauncher.client.Branding.WORD_1;
            String b = dev.applelauncher.client.Branding.WORD_2;
            float wa = fonts.width(a, 16f, true);
            float wb = fonts.width(b, 16f, true);
            float wx = cx - (wa + 4f + wb) / 2f;
            fonts.draw(ctx, a, wx, cy - 34, 16f, VisualHooks.text, true);
            fonts.draw(ctx, b, wx + wa + 4f, cy - 34, 16f, withAlpha(VisualHooks.text, 0.72f), true);

            float sw = fonts.width(status, 9f, false);
            fonts.draw(ctx, status, cx - sw / 2f, cy - 4, 9f, VisualHooks.muted, false);

            // Progress bar (thin, flat) or indeterminate sweep.
            int barW = Math.min(220, w - 80);
            int barX = cx - barW / 2;
            int barY = cy + 16;
            ctx.fill(barX, barY, barX + barW, barY + 2, VisualHooks.track);
            if (progress >= 0) {
                int fill = Math.round(barW * Math.min(1f, progress));
                if (fill > 0) {
                    ctx.fill(barX, barY, barX + fill, barY + 2, VisualHooks.accent);
                }
            } else {
                // Sweeping segment for unknown duration.
                float t = (System.nanoTime() / 1_000_000_000f) % 1.4f / 1.4f;
                int segW = barW / 4;
                int start = Math.round((barW + segW) * t) - segW;
                int a0 = Math.max(0, start);
                int b0 = Math.min(barW, start + segW);
                if (b0 > a0) {
                    ctx.fill(barX + a0, barY, barX + b0, barY + 2, VisualHooks.accent);
                }
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static int withAlpha(int argb, float alpha) {
        int a = Math.round(((argb >>> 24) & 0xFF) * alpha);
        return (a << 24) | (argb & 0x00FFFFFF);
    }
}
