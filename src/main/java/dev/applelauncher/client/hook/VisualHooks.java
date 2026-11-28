package dev.applelauncher.client.hook;

/**
 * Static switchboard for visual mixin hooks (same pattern as {@link PerfHooks}):
 * volatile primitives the owning modules flip, read cheaply from render paths.
 */
public final class VisualHooks {

    private VisualHooks() {
    }

    /** Client world time override in ticks; -1 = off (TimeChanger module). */
    public static volatile long timeOverride = -1;

    /** FOV multiplier applied by the Zoom module; 1 = no zoom. */
    public static volatile float zoomFactor = 1f;

    /** Damage-tilt strength override; -1 = leave vanilla (NoHurtCam module). */
    public static volatile double hurtCamOverride = -1;

    /** Gamma override for Fullbright; -1 = off (never writes options.txt). */
    public static volatile double gammaOverride = -1;

    /** Replace vanilla screen backgrounds with the Apple Client backdrop (Interface module). */
    public static volatile boolean customScreenBackdrops = true;

    // Backdrop / splash palette. ThemeManager republishes these on every theme
    // switch; the defaults are Apple Dark so the splash is right before any
    // service exists. Plain ARGB ints so the splash can read them without fonts.
    public static volatile int bgTop = 0xFF141414;
    public static volatile int bgBottom = 0xFF0B0B0B;
    public static volatile int dim = 0x700B0B0B;
    public static volatile int text = 0xFFFFFFFF;
    public static volatile int muted = 0xFF8E8E93;
    public static volatile int track = 0xFF222222;
    public static volatile int accent = 0xFFFFFFFF;

    /** Skip the "Loading terrain" chunk-map preview (Interface module). */
    public static volatile boolean skipChunkMapPreview = true;
}
