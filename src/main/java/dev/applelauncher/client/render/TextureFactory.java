package dev.applelauncher.client.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Generates and caches the white alpha-mask textures the render engine
 * tints at draw time: rounded-rectangle bodies, ring outlines, blurred
 * shadow/glow sprites, and circles.
 *
 * <p>Shapes are computed analytically from the rounded-rect signed distance
 * function. Every mask is baked at {@code scale}x supersampling — the
 * renderer passes the window's GUI scale so one mask texel maps to one
 * physical screen pixel and edges stay antialiased at any resolution.</p>
 */
public final class TextureFactory {

    private static final Logger LOGGER = LoggerFactory.getLogger("AppleClient/Textures");

    private final Map<String, Identifier> cache = new HashMap<>();

    /**
     * Filled rounded square 9-sliceable mask. Logical layout: {@code pad(1)
     * + r + 2px strip + r + pad(1)}; physical size is that times scale.
     */
    public Identifier roundedRect(int radius, int scale) {
        int r = Math.max(1, radius);
        int s = clampScale(scale);
        return cache.computeIfAbsent("rrect/" + r + "@" + s, key -> {
            int size = (2 * r + 4) * s;
            float pr = r * s;
            return build(key, size, size, (x, y) -> coverage(
                    roundedDist(x + 0.5f, y + 0.5f, size, size, pr, s)));
        });
    }

    /** Rounded-square ring of the given stroke width, for outlines. */
    public Identifier roundedOutline(int radius, float stroke, int scale) {
        int r = Math.max(1, radius);
        int s = clampScale(scale);
        int s10 = Math.round(stroke * 10);
        return cache.computeIfAbsent("routline/" + r + "/" + s10 + "@" + s, key -> {
            int size = (2 * r + 4) * s;
            float pr = r * s;
            float ps = stroke * s;
            return build(key, size, size, (x, y) -> {
                float d = roundedDist(x + 0.5f, y + 0.5f, size, size, pr, s);
                return coverage(Math.abs(d + ps / 2f) - ps / 2f);
            });
        });
    }

    /**
     * Soft shadow/glow sprite: rounded square whose alpha falls off over
     * {@code blur} logical px outside the shape. Layout: pad = blur + 1.
     */
    public Identifier shadow(int radius, int blur, int scale) {
        int r = Math.max(1, radius);
        int b = Math.max(1, blur);
        int s = clampScale(scale);
        return cache.computeIfAbsent("shadow/" + r + "/" + b + "@" + s, key -> {
            int pad = b + 1;
            int size = (2 * r + 2 + 2 * pad) * s;
            float pr = r * s;
            float pb = b * s;
            return build(key, size, size, (x, y) -> {
                float d = roundedDist(x + 0.5f, y + 0.5f, size, size, pr, pad * s);
                if (d <= 0) {
                    return 1f;
                }
                float t = Math.min(1f, d / pb);
                float inv = 1f - t;
                return inv * inv;
            });
        });
    }

    /** Antialiased filled circle; texture is {@code (2r+2)*scale} square. */
    public Identifier circle(int radius, int scale) {
        int r = Math.max(1, radius);
        int s = clampScale(scale);
        return cache.computeIfAbsent("circle/" + r + "@" + s, key -> {
            int size = (2 * r + 2) * s;
            float pr = r * s;
            return build(key, size, size, (x, y) -> {
                float c = size / 2f;
                float dx = x + 0.5f - c;
                float dy = y + 0.5f - c;
                return coverage((float) Math.sqrt(dx * dx + dy * dy) - pr);
            });
        });
    }

    /** Texture edge padding (logical px) used by the shadow layout. */
    public static int pad(int blur) {
        return blur + 1;
    }

    private static int clampScale(int scale) {
        return Math.max(1, Math.min(4, scale));
    }

    // --- internals -------------------------------------------------------

    private interface AlphaFn {
        /** Coverage in [0,1] for the pixel at (x, y). */
        float alpha(int x, int y);
    }

    private Identifier build(String key, int width, int height, AlphaFn fn) {
        NativeImage image = new NativeImage(width, height, false);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int a = Math.round(Math.max(0f, Math.min(1f, fn.alpha(x, y))) * 255f);
                image.setColorArgb(x, y, (a << 24) | 0xFFFFFF);
            }
        }
        NativeImageBackedTexture texture = new NativeImageBackedTexture(() -> "applelauncher/" + key, image);
        Identifier id = Identifier.of("applelauncherclient",
                "generated/" + key.replace('@', '_'));
        MinecraftClient.getInstance().getTextureManager().registerTexture(id, texture);
        LOGGER.debug("Generated texture {} ({}x{})", key, width, height);
        return id;
    }

    /**
     * Signed distance (physical px) to a rounded square inset by {@code pad}
     * inside a {@code w x h} texture.
     */
    private static float roundedDist(float px, float py, int w, int h, float radius, float pad) {
        float halfW = (w - 2 * pad) / 2f;
        float halfH = (h - 2 * pad) / 2f;
        float dx = Math.abs(px - w / 2f) - (halfW - radius);
        float dy = Math.abs(py - h / 2f) - (halfH - radius);
        float ox = Math.max(dx, 0);
        float oy = Math.max(dy, 0);
        float outside = (float) Math.sqrt(ox * ox + oy * oy);
        float inside = Math.min(Math.max(dx, dy), 0);
        return outside + inside - radius;
    }

    /** 1px-wide smooth edge from a signed distance. */
    private static float coverage(float dist) {
        return Math.max(0f, Math.min(1f, 0.5f - dist));
    }
}
