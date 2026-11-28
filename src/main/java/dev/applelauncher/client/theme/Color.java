package dev.applelauncher.client.theme;

/**
 * Immutable ARGB color with float-friendly helpers for the render engine.
 * Stored as a packed int ({@code 0xAARRGGBB}) — the format both our shaders
 * and the vanilla gui pipeline consume.
 */
public record Color(int argb) {

    public static Color rgb(int r, int g, int b) {
        return rgba(r, g, b, 255);
    }

    public static Color rgba(int r, int g, int b, int a) {
        return new Color((clamp(a) << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b));
    }

    /** Parse {@code #RRGGBB} or {@code #AARRGGBB}. */
    public static Color hex(String hex) {
        String s = hex.startsWith("#") ? hex.substring(1) : hex;
        long v = Long.parseLong(s, 16);
        if (s.length() == 6) {
            v |= 0xFF000000L;
        }
        return new Color((int) v);
    }

    public int alpha() {
        return (argb >>> 24) & 0xFF;
    }

    public int red() {
        return (argb >>> 16) & 0xFF;
    }

    public int green() {
        return (argb >>> 8) & 0xFF;
    }

    public int blue() {
        return argb & 0xFF;
    }

    /** Same color with alpha scaled by {@code factor in [0,1]}. */
    public Color fade(float factor) {
        return rgba(red(), green(), blue(), Math.round(alpha() * clamp01(factor)));
    }

    /** Same RGB with an explicit alpha. */
    public Color withAlpha(int a) {
        return rgba(red(), green(), blue(), a);
    }

    /** Linear interpolation toward {@code other} in RGBA space. */
    public Color lerp(Color other, float t) {
        float f = clamp01(t);
        return rgba(
                Math.round(red() + (other.red() - red()) * f),
                Math.round(green() + (other.green() - green()) * f),
                Math.round(blue() + (other.blue() - blue()) * f),
                Math.round(alpha() + (other.alpha() - alpha()) * f));
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
