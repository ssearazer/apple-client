package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.event.Listen;
import dev.applelauncher.client.event.events.TickEvent;
import dev.applelauncher.client.fx.SeasonFx;
import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import dev.applelauncher.client.module.setting.BoolSetting;
import dev.applelauncher.client.module.setting.EnumSetting;
import dev.applelauncher.client.module.setting.IntSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.TintedParticleEffect;
import net.minecraft.world.Heightmap;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Seasons: snow (winter), pink petals (spring), orange leaves (autumn). Summer shows nothing.
 * Optionally switches the colour theme to match.
 * <ul>
 *   <li>Menu screens: flat screen-space flakes / petals ({@link SeasonFx}).</li>
 *   <li>In the world: winter is the game's real snow (see WeatherMixin); spring and autumn
 *   spawn real falling-leaf particles around the player that drift down and land on the ground.</li>
 * </ul>
 */
public final class SeasonsModule extends Module {

    public enum SeasonChoice { WINTER, SPRING, SUMMER, AUTUMN }

    private final AppearanceModule appearance;
    private final EnumSetting<SeasonChoice> season =
            add(new EnumSetting<>("Season", "Which season effect to show (summer = no effect)", SeasonChoice.WINTER));
    private final IntSetting intensity =
            add(new IntSetting("Intensity", "How many snowflakes or petals are on screen", 80, 10, 300));
    private final BoolSetting menuEffects =
            add(new BoolSetting("Menu effects", "Also show the effect on menu screens", true));
    private final BoolSetting matchTheme =
            add(new BoolSetting("Match theme", "Switch to the matching season theme when the season changes", false));

    private static final int[] AUTUMN_COLORS = {
            0xFFFF8C1A, 0xFFE8650C, 0xFFF5A623, 0xFFD9541E, 0xFFB5651D
    };

    private float spawnBudget;

    public SeasonsModule(AppearanceModule appearance) {
        super("Seasons", "Snow, falling petals and leaves", Category.RENDER);
        this.appearance = appearance;
        // The season is picked from the pill in the bottom-left corner of the menu (left click
        // = next season, right click = extra settings). The setting stays registered so it is
        // still saved in the config, it is just not listed in the module pane.
        season.visibleWhen(() -> false);
        season.onChange(s -> {
            apply();
            if (isEnabled() && matchTheme.get()) {
                matchTheme(s);
            }
        });
        intensity.onChange(v -> apply());
        menuEffects.onChange(v -> apply());
        matchTheme.onChange(v -> {
            if (v && isEnabled()) {
                matchTheme(season.get());
            }
        });
    }

    public EnumSetting<SeasonChoice> seasonSetting() {
        return season;
    }

    public IntSetting intensitySetting() {
        return intensity;
    }

    public BoolSetting menuEffectsSetting() {
        return menuEffects;
    }

    public BoolSetting matchThemeSetting() {
        return matchTheme;
    }

    private void apply() {
        if (!isEnabled()) {
            SeasonFx.configure(null, intensity.get(), menuEffects.get());
            return;
        }
        SeasonFx.Kind kind = switch (season.get()) {
            case WINTER -> SeasonFx.Kind.SNOW;
            case SPRING -> SeasonFx.Kind.SPRING_PETALS;
            case AUTUMN -> SeasonFx.Kind.AUTUMN_PETALS;
            case SUMMER -> null;
        };
        SeasonFx.configure(kind, intensity.get(), menuEffects.get());
    }

    private void matchTheme(SeasonChoice s) {
        if (appearance == null) {
            return;
        }
        appearance.themeSetting().set(switch (s) {
            case WINTER -> AppearanceModule.ThemeChoice.WINTER;
            case SPRING -> AppearanceModule.ThemeChoice.SPRING;
            case SUMMER -> AppearanceModule.ThemeChoice.SUMMER;
            case AUTUMN -> AppearanceModule.ThemeChoice.AUTUMN;
        });
    }

    @Override
    protected void onEnable() {
        apply();
        if (matchTheme.get()) {
            matchTheme(season.get());
        }
    }

    @Override
    protected void onDisable() {
        SeasonFx.configure(null, intensity.get(), menuEffects.get());
    }

    /**
     * Spring / autumn in the world: real leaf particles that start above the ground around the
     * player and fall down onto it. Only spawned in open air (not under roofs or in caves).
     */
    @Listen
    public void onTick(TickEvent event) {
        try {
            SeasonChoice choice = season.get();
            if (choice != SeasonChoice.SPRING && choice != SeasonChoice.AUTUMN) {
                return;
            }
            MinecraftClient client = MinecraftClient.getInstance();
            ClientWorld world = client.world;
            if (world == null || client.player == null || client.isPaused()) {
                return;
            }
            // Intensity 80 (default) = about 2 leaves per tick.
            spawnBudget += intensity.get() / 40f;
            int count = Math.min(16, (int) spawnBudget);
            spawnBudget -= count;

            ThreadLocalRandom rnd = ThreadLocalRandom.current();
            double px = client.player.getX();
            double py = client.player.getY();
            double pz = client.player.getZ();
            for (int i = 0; i < count; i++) {
                double x = px + (rnd.nextDouble() * 2 - 1) * 16;
                double z = pz + (rnd.nextDouble() * 2 - 1) * 16;
                int ground = world.getTopY(Heightmap.Type.MOTION_BLOCKING,
                        (int) Math.floor(x), (int) Math.floor(z));
                double y = ground + 3 + rnd.nextDouble() * 5;
                if (Math.abs(y - py) > 18) {
                    continue; // player is underground / far below the surface here
                }
                ParticleEffect effect = choice == SeasonChoice.SPRING
                        ? ParticleTypes.CHERRY_LEAVES
                        : TintedParticleEffect.create(ParticleTypes.TINTED_LEAVES,
                                AUTUMN_COLORS[rnd.nextInt(AUTUMN_COLORS.length)]);
                world.addParticleClient(effect, x, y, z, 0.0, 0.0, 0.0);
            }
        } catch (Throwable ignored) {
            // Visual sugar must never crash the game.
        }
    }
}
