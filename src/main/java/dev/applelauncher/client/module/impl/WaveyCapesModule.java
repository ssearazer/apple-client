package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.module.setting.EnumSetting;
import dev.applelauncher.client.module.setting.IntSetting;

import java.lang.reflect.Field;

/**
 * Wavey Capes: physics cape. The mod has no master switch, so "off" puts it in its
 * calmest mode (blocky, no wind) and "on" applies the settings below.
 */
public final class WaveyCapesModule extends ExternalMod {

    public enum Style { SMOOTH, BLOCKY }

    public enum Wind { NONE, WAVES }

    private final EnumSetting<Style> style =
            add(new EnumSetting<>("Style", "Cape shape", Style.SMOOTH));
    private final EnumSetting<Wind> wind =
            add(new EnumSetting<>("Wind", "Wind effect", Wind.NONE));
    private final IntSetting gravity =
            add(new IntSetting("Gravity", "Cape weight", 25, 0, 50));
    private final IntSetting height =
            add(new IntSetting("Height", "Cape swing height", 6, 1, 12));
    private final IntSetting strave =
            add(new IntSetting("Side swing", "Sideways movement", 2, 0, 10));

    public WaveyCapesModule() {
        super("Wavey Capes", "Physics-based cape", "waveycapes");
        Runnable resync = () -> {
            if (isEnabled()) {
                sync();
            }
        };
        style.onChange(v -> resync.run());
        wind.onChange(v -> resync.run());
        gravity.onChange(v -> resync.run());
        height.onChange(v -> resync.run());
        strave.onChange(v -> resync.run());
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    protected void apply(boolean on) throws Throwable {
        Object config = cls("dev.tr7zw.waveycapes.versionless.ModBase").getField("config").get(null);
        if (config == null) {
            return;
        }
        Class<?> c = config.getClass();
        Field s = c.getField("capeStyle");
        Field w = c.getField("windMode");
        s.set(config, Enum.valueOf((Class) s.getType(), on ? style.get().name() : "BLOCKY"));
        w.set(config, Enum.valueOf((Class) w.getType(), on ? wind.get().name() : "NONE"));
        if (on) {
            c.getField("gravity").setInt(config, gravity.get());
            c.getField("heightMultiplier").setInt(config, height.get());
            c.getField("straveMultiplier").setInt(config, strave.get());
        }
    }
}
