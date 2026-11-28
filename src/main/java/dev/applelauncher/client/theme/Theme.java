package dev.applelauncher.client.theme;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A named set of design tokens: colors, radii, spacing. Everything the UI
 * draws resolves through a theme so switching themes restyles the entire
 * client live.
 *
 * <p>Token keys are dot-namespaced strings ({@code "surface.raised"},
 * {@code "accent.primary"}) rather than fields, so themes can be extended
 * or loaded from JSON without code changes.</p>
 */
public final class Theme {

    private final String id;
    private final String displayName;
    private final boolean dark;
    private final Map<String, Color> colors = new LinkedHashMap<>();

    // Shape tokens shared across the UI. Apple Client uses 10px controls and
    // 14px popovers; one logical GUI px is ~2 CSS px, so 5 / 7 / 9 here.
    private float radiusSmall = 4f;
    private float radiusMedium = 5f;
    private float radiusLarge = 9f;

    public Theme(String id, String displayName, boolean dark) {
        this.id = id;
        this.displayName = displayName;
        this.dark = dark;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public boolean isDark() {
        return dark;
    }

    public Theme set(String token, Color color) {
        colors.put(token, color);
        return this;
    }

    /** Resolve a color token; loud magenta fallback makes missing tokens obvious. */
    public Color color(String token) {
        return colors.getOrDefault(token, Color.rgb(255, 0, 255));
    }

    public boolean has(String token) {
        return colors.containsKey(token);
    }

    public float radiusSmall() {
        return radiusSmall;
    }

    public float radiusMedium() {
        return radiusMedium;
    }

    public float radiusLarge() {
        return radiusLarge;
    }

    public Theme radii(float small, float medium, float large) {
        this.radiusSmall = small;
        this.radiusMedium = medium;
        this.radiusLarge = large;
        return this;
    }

    /**
     * Apple Client dark: the monochrome palette (#0b0b0b page, #141414 cards, #222 hairlines,
     * #8e8e93 muted text). The accent is the text colour itself, so primary
     * buttons, switches and progress are white on black, never coloured.
     */
    public static Theme appleDark() {
        return new Theme("apple-dark", "Apple Dark", true)
                .set("surface.base", Color.hex("#0B0B0B"))
                .set("surface.sidebar", Color.hex("#0E0E0E"))
                .set("surface.raised", Color.hex("#141414"))
                .set("surface.overlay", Color.hex("#1E1E1E"))
                .set("surface.stroke", Color.hex("#222222"))
                .set("surface.glass", Color.hex("#C7141414"))
                .set("text.primary", Color.hex("#FFFFFF"))
                .set("text.secondary", Color.hex("#8E8E93"))
                .set("text.disabled", Color.hex("#5A5A5F"))
                .set("accent.primary", Color.hex("#FFFFFF"))
                .set("accent.soft", Color.hex("#262626"))
                .set("accent.contrast", Color.hex("#0B0B0B"))
                .set("state.success", Color.hex("#30D158"))
                .set("state.warning", Color.hex("#FFD60A"))
                .set("state.danger", Color.hex("#FF453A"))
                .set("shadow", Color.rgba(0, 0, 0, 150));
    }

    /** Apple Client light: white page, #f5f5f7 sidebar, #fafafa cards, #e5e5e7 hairlines. */
    public static Theme appleLight() {
        return new Theme("apple-light", "Apple Light", false)
                .set("surface.base", Color.hex("#FFFFFF"))
                .set("surface.sidebar", Color.hex("#F5F5F7"))
                .set("surface.raised", Color.hex("#FAFAFA"))
                .set("surface.overlay", Color.hex("#EFEFF1"))
                .set("surface.stroke", Color.hex("#E5E5E7"))
                .set("surface.glass", Color.hex("#B8FFFFFF"))
                .set("text.primary", Color.hex("#111111"))
                .set("text.secondary", Color.hex("#737373"))
                .set("text.disabled", Color.hex("#A8A8AD"))
                .set("accent.primary", Color.hex("#111111"))
                .set("accent.soft", Color.hex("#E6E6E8"))
                .set("accent.contrast", Color.hex("#FFFFFF"))
                .set("state.success", Color.hex("#248A3D"))
                .set("state.warning", Color.hex("#B25000"))
                .set("state.danger", Color.hex("#D70015"))
                .set("shadow", Color.rgba(0, 0, 0, 46));
    }
}
