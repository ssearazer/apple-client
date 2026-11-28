package dev.applelauncher.client.fx;

import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Color;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Screen-space seasonal particles: snow (winter), pink petals (spring) and orange
 * petals (autumn). Summer has no effect. State is static so the in-game HUD pass and
 * the menu screens share one simulation; callers only invoke {@link #render}.
 */
public final class SeasonFx {

    public enum Kind { SNOW, SPRING_PETALS, AUTUMN_PETALS }

    private static final class Particle {
        float x, y, vy, drift, swayAmp, swayFreq, phase, size, rot, rotSpeed, time;
        Color color;
    }

    private static final Color[] SPRING = {
            Color.hex("#FFB7D5"), Color.hex("#FF9EC4"), Color.hex("#FFD1E3"), Color.hex("#FFC2DA")
    };
    private static final Color[] AUTUMN = {
            Color.hex("#FF8C1A"), Color.hex("#E8650C"), Color.hex("#F5A623"), Color.hex("#D9541E")
    };
    private static final Color SNOW_CORE = Color.hex("#FFFFFF");
    private static final Color SNOW_HALO = Color.hex("#8FB4E0");

    private static final List<Particle> PARTICLES = new ArrayList<>();
    private static final Random RND = new Random();

    private static volatile Kind kind;
    private static volatile int target = 80;
    private static volatile boolean menus = true;
    private static long lastNanos;

    private SeasonFx() {
    }

    /** Set the active effect; {@code null} turns it off and clears all particles. */
    public static void configure(Kind newKind, int density, boolean menuEffects) {
        if (newKind != kind) {
            synchronized (PARTICLES) {
                PARTICLES.clear();
            }
        }
        kind = newKind;
        target = Math.max(1, density);
        menus = menuEffects;
    }

    public static boolean active() {
        return kind != null;
    }

    /**
     * Winter is drawn with the game's real precipitation in the world (even when it is not
     * snowing); the screen-space flakes of {@link #render} are then used on menus only.
     */
    public static boolean realSnow() {
        return kind == Kind.SNOW;
    }

    /** Opacity (0.25-1) of the real in-world snow, derived from the Intensity setting. */
    public static float worldSnowStrength() {
        return Math.max(0.25f, Math.min(1f, target / 100f));
    }

    public static boolean menuEnabled() {
        return kind != null && menus;
    }

    public static void render(DrawContext ctx, Renderer renderer, int w, int h) {
        Kind k = kind;
        if (k == null || w <= 0 || h <= 0) {
            return;
        }
        long now = System.nanoTime();
        float dt = lastNanos == 0 ? 0f : Math.min(0.1f, (now - lastNanos) / 1_000_000_000f);
        lastNanos = now;

        synchronized (PARTICLES) {
            boolean firstFill = PARTICLES.isEmpty();
            while (PARTICLES.size() < target) {
                Particle p = new Particle();
                init(p, k, w, h, firstFill);
                PARTICLES.add(p);
            }
            while (PARTICLES.size() > target) {
                PARTICLES.remove(PARTICLES.size() - 1);
            }
            for (Particle p : PARTICLES) {
                p.time += dt;
                p.y += p.vy * dt;
                p.x += (p.drift + (float) Math.sin(p.time * p.swayFreq + p.phase) * p.swayAmp) * dt;
                p.rot += p.rotSpeed * dt;
                if (p.y > h + 8 || p.x > w + 30 || p.x < -30) {
                    init(p, k, w, h, false);
                }
                draw(ctx, renderer, k, p);
            }
        }
    }

    private static void init(Particle p, Kind k, int w, int h, boolean anywhere) {
        p.x = RND.nextFloat() * (w + 40) - 20;
        p.y = anywhere ? RND.nextFloat() * h : -6 - RND.nextFloat() * 30;
        p.time = 0;
        p.phase = RND.nextFloat() * 6.2831f;
        p.rot = RND.nextFloat() * 6.2831f;
        switch (k) {
            case SNOW -> {
                p.size = 1f + RND.nextFloat() * 2f;
                p.vy = 22 + p.size * 9 + RND.nextFloat() * 12;
                p.drift = 3 + RND.nextFloat() * 6;
                p.swayAmp = 6 + RND.nextFloat() * 8;
                p.swayFreq = 0.8f + RND.nextFloat() * 1.2f;
                p.rotSpeed = 0;
                p.color = SNOW_CORE;
            }
            case SPRING_PETALS -> {
                p.size = 1f + RND.nextFloat() * 1.6f;
                p.vy = 20 + RND.nextFloat() * 22;
                p.drift = 10 + RND.nextFloat() * 14;
                p.swayAmp = 14 + RND.nextFloat() * 14;
                p.swayFreq = 0.9f + RND.nextFloat() * 1.3f;
                p.rotSpeed = -2f + RND.nextFloat() * 4f;
                p.color = SPRING[RND.nextInt(SPRING.length)];
            }
            case AUTUMN_PETALS -> {
                p.size = 1.2f + RND.nextFloat() * 1.6f;
                p.vy = 26 + RND.nextFloat() * 26;
                p.drift = 12 + RND.nextFloat() * 18;
                p.swayAmp = 16 + RND.nextFloat() * 16;
                p.swayFreq = 0.8f + RND.nextFloat() * 1.2f;
                p.rotSpeed = -2.5f + RND.nextFloat() * 5f;
                p.color = AUTUMN[RND.nextInt(AUTUMN.length)];
            }
        }
    }

    private static void draw(DrawContext ctx, Renderer r, Kind k, Particle p) {
        if (k == Kind.SNOW) {
            int radius = Math.max(1, Math.round(p.size));
            r.circle(ctx, p.x, p.y, radius + 1, SNOW_HALO.withAlpha(34));
            r.circle(ctx, p.x, p.y, radius, SNOW_CORE.withAlpha(235));
            return;
        }
        // Petal: an elongated blob made of three circles along its rotation axis.
        Color c = p.color.withAlpha(225);
        float ux = (float) Math.cos(p.rot) * 1.6f;
        float uy = (float) Math.sin(p.rot) * 1.6f;
        int main = p.size >= 2f ? 2 : 1;
        r.circle(ctx, p.x, p.y, main, c);
        r.circle(ctx, p.x + ux, p.y + uy, 1, c);
        r.circle(ctx, p.x - ux, p.y - uy, 1, c);
    }
}
