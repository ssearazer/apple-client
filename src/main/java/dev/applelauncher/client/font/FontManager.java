package dev.applelauncher.client.font;

import dev.applelauncher.client.core.Service;
import dev.applelauncher.client.core.ServiceRegistry;
import dev.applelauncher.client.render.Renderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.lwjgl.stb.STBTTAlignedQuad;
import org.lwjgl.stb.STBTTBakedChar;
import org.lwjgl.stb.STBTruetype;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;

/**
 * TrueType font renderer for the Apple Client UI. Glyphs are baked with STB at the
 * window's REAL framebuffer resolution (logical size x GUI scale) and drawn
 * under a 1/scale matrix, so text is pixel-perfect at any GUI scale — no
 * more chunky upscaled bitmap font.
 *
 * <p>Ships Inter (SIL OFL) in two weights. Atlases are baked lazily on the
 * render thread and cached per (weight, framebuffer pixel height); a GUI
 * scale change simply bakes a new atlas. If anything fails, {@link #ready()}
 * turns false and the renderer falls back to the vanilla font.</p>
 */
public final class FontManager implements Service {

    private static final Logger LOGGER = LoggerFactory.getLogger("AppleClient/Fonts");

    /** Block 0: ASCII + Latin-1 (includes the middle dot). Block 1: Cyrillic (U+0400..U+04FF). */
    private static final int[] BLOCK_FIRST = {32, 0x400};
    private static final int[] BLOCK_COUNT = {224, 256};
    private static final String[] BLOCK_TAG = {"", "-cyr"};

    /** One baked atlas: texture + glyph metrics at a fixed pixel height. */
    private record Atlas(Identifier texture, STBTTBakedChar.Buffer chars, int size, float ascent) {
    }

    /** Map a UTF-16 char to its glyph block, or -1 when the font has no baked glyph for it. */
    private static int blockOf(int c) {
        if (c >= 32 && c < 32 + 224) {
            return 0;
        }
        if (c >= 0x400 && c < 0x400 + 256) {
            return 1;
        }
        return -1;
    }

    /** Typographic characters outside the baked blocks, mapped to close equivalents. */
    private static int normalise(int c) {
        return switch (c) {
            case 0x2013, 0x2014, 0x2212 -> '-';
            case 0x2018, 0x2019 -> '\'';
            case 0x201C, 0x201D -> '"';
            case 0x2022 -> 0xB7;
            case 0x2026 -> '.';
            default -> c;
        };
    }

    private ByteBuffer regularTtf;
    private ByteBuffer semiboldTtf;
    private final Map<Long, Atlas> atlases = new HashMap<>();
    private boolean broken;

    @Override
    public String name() {
        return "font-manager";
    }

    @Override
    public void init(ServiceRegistry registry) {
        try {
            regularTtf = loadTtf("/assets/applelauncherclient/fonts/Inter-Regular.ttf");
            semiboldTtf = loadTtf("/assets/applelauncherclient/fonts/Inter-SemiBold.ttf");
            registry.get(Renderer.class).setFontManager(this);
            LOGGER.info("Inter font family loaded ({} + {} KB).",
                    regularTtf.capacity() / 1024, semiboldTtf.capacity() / 1024);
        } catch (Exception e) {
            broken = true;
            LOGGER.error("Font load failed — using vanilla font.", e);
        }
    }

    public boolean ready() {
        return !broken && regularTtf != null;
    }

    // --- drawing ---------------------------------------------------------

    /**
     * Draw {@code text} with its TOP-LEFT at (x, y) in logical GUI pixels,
     * at {@code size} logical pixels tall. Returns the advance width in
     * logical pixels.
     */
    public float draw(DrawContext ctx, String text, float x, float y, float size, int argb, boolean bold) {
        if (!ready() || text.isEmpty()) {
            return 0;
        }
        try {
            int gs = guiScale();
            int px = Math.round(size * gs);
            Atlas[] atlases = {atlas(bold, px, 0), null};
            if (atlases[0] == null) {
                return 0;
            }
            Atlas first = atlases[0];
            var matrices = ctx.getMatrices();
            matrices.pushMatrix();
            matrices.scale(1f / gs, 1f / gs);
            float advance;
            try (MemoryStack stack = MemoryStack.stackPush()) {
                FloatBuffer xb = stack.floats(x * gs);
                FloatBuffer yb = stack.floats(y * gs + first.ascent());
                STBTTAlignedQuad quad = STBTTAlignedQuad.malloc(stack);
                for (int i = 0; i < text.length(); i++) {
                    int c = normalise(text.charAt(i));
                    int block = blockOf(c);
                    if (block < 0) {
                        c = '?';
                        block = 0;
                    }
                    if (atlases[block] == null) {
                        atlases[block] = atlas(bold, px, block);
                        if (atlases[block] == null) {
                            continue;
                        }
                    }
                    Atlas atlas = atlases[block];
                    STBTruetype.stbtt_GetBakedQuad(atlas.chars(), atlas.size(), atlas.size(),
                            c - BLOCK_FIRST[block], xb, yb, quad, true);
                    int gw = Math.round((quad.s1() - quad.s0()) * atlas.size());
                    int gh = Math.round((quad.t1() - quad.t0()) * atlas.size());
                    if (gw > 0 && gh > 0) {
                        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, atlas.texture(),
                                Math.round(quad.x0()), Math.round(quad.y0()),
                                quad.s0() * atlas.size(), quad.t0() * atlas.size(),
                                gw, gh, gw, gh, atlas.size(), atlas.size(), argb);
                    }
                }
                advance = xb.get(0) - x * gs;
            }
            matrices.popMatrix();
            return advance / gs;
        } catch (Throwable t) {
            broken = true;
            LOGGER.error("Font draw failed — using vanilla font.", t);
            return 0;
        }
    }

    /** Advance width of {@code text} at {@code size} logical px. */
    public float width(String text, float size, boolean bold) {
        if (!ready() || text.isEmpty()) {
            return 0;
        }
        try {
            int gs = guiScale();
            int px = Math.round(size * gs);
            Atlas[] atlases = {atlas(bold, px, 0), null};
            if (atlases[0] == null) {
                return 0;
            }
            float total = 0;
            for (int i = 0; i < text.length(); i++) {
                int c = normalise(text.charAt(i));
                int block = blockOf(c);
                if (block < 0) {
                    c = '?';
                    block = 0;
                }
                if (atlases[block] == null) {
                    atlases[block] = atlas(bold, px, block);
                    if (atlases[block] == null) {
                        continue;
                    }
                }
                total += atlases[block].chars().get(c - BLOCK_FIRST[block]).xadvance();
            }
            return total / gs;
        } catch (Throwable t) {
            broken = true;
            return 0;
        }
    }

    // --- internals -------------------------------------------------------

    private int guiScale() {
        return Math.max(1, MinecraftClient.getInstance().getWindow().getScaleFactor());
    }

    private Atlas atlas(boolean bold, int pixelHeight, int block) {
        long key = ((long) block << 33) | (bold ? 1L << 32 : 0) | pixelHeight;
        Atlas cached = atlases.get(key);
        if (cached != null) {
            return cached;
        }
        Atlas baked = bake(bold ? semiboldTtf : regularTtf, pixelHeight, bold, block);
        if (baked != null) {
            atlases.put(key, baked);
        }
        return baked;
    }

    private Atlas bake(ByteBuffer ttf, int pixelHeight, boolean bold, int block) {
        int firstChar = BLOCK_FIRST[block];
        int charCount = BLOCK_COUNT[block];
        // Pick an atlas size that fits; grow until BakeFontBitmap succeeds.
        for (int size = 256; size <= 4096; size *= 2) {
            ByteBuffer bitmap = MemoryUtil.memAlloc(size * size);
            STBTTBakedChar.Buffer chars = STBTTBakedChar.malloc(charCount);
            try {
                int result = STBTruetype.stbtt_BakeFontBitmap(ttf, pixelHeight, bitmap, size, size,
                        firstChar, chars);
                if (result <= 0 && size < 4096) {
                    chars.free();
                    continue; // didn't fit — try the next size up
                }

                // Ascent for top-left anchored drawing.
                float ascent;
                try (MemoryStack stack = MemoryStack.stackPush()) {
                    var info = org.lwjgl.stb.STBTTFontinfo.malloc(stack);
                    STBTruetype.stbtt_InitFont(info, ttf);
                    var a = stack.mallocInt(1);
                    var d = stack.mallocInt(1);
                    var g = stack.mallocInt(1);
                    STBTruetype.stbtt_GetFontVMetrics(info, a, d, g);
                    ascent = a.get(0) * STBTruetype.stbtt_ScaleForPixelHeight(info, pixelHeight);
                }

                // Alpha bitmap -> white RGBA texture.
                NativeImage image = new NativeImage(size, size, false);
                for (int y = 0; y < size; y++) {
                    for (int x = 0; x < size; x++) {
                        int a = bitmap.get(y * size + x) & 0xFF;
                        image.setColorArgb(x, y, (a << 24) | 0xFFFFFF);
                    }
                }
                String name = (bold ? "inter-semibold-" : "inter-regular-") + pixelHeight + BLOCK_TAG[block];
                Identifier id = Identifier.of("applelauncherclient", "font/" + name);
                MinecraftClient.getInstance().getTextureManager()
                        .registerTexture(id, new NativeImageBackedTexture(() -> "applelauncher/" + name, image));
                LOGGER.debug("Baked atlas {} ({}x{}).", name, size, size);
                return new Atlas(id, chars, size, ascent);
            } catch (Throwable t) {
                chars.free();
                LOGGER.error("Atlas bake failed at {}px.", pixelHeight, t);
                broken = true;
                return null;
            } finally {
                MemoryUtil.memFree(bitmap);
            }
        }
        return null;
    }

    private static ByteBuffer loadTtf(String resource) throws Exception {
        try (InputStream in = FontManager.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Missing font resource " + resource);
            }
            byte[] bytes = in.readAllBytes();
            ByteBuffer buffer = MemoryUtil.memAlloc(bytes.length);
            buffer.put(bytes).flip();
            return buffer;
        }
    }
}
