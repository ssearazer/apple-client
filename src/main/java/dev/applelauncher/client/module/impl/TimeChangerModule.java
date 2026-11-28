package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.hook.VisualHooks;
import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import dev.applelauncher.client.module.setting.EnumSetting;

/** Time Changer: locks the visual time of day (client-side only). */
public final class TimeChangerModule extends Module {

    public enum TimeOfDay {
        SUNRISE(23000), DAY(6000), SUNSET(12500), NIGHT(18000);

        final long ticks;

        TimeOfDay(long ticks) {
            this.ticks = ticks;
        }
    }

    private final EnumSetting<TimeOfDay> time =
            add(new EnumSetting<>("Time", "Visual time of day", TimeOfDay.DAY));

    public TimeChangerModule() {
        super("Time Changer", "Lock the visual time of day", Category.RENDER);
        time.onChange(t -> {
            if (isEnabled()) {
                VisualHooks.timeOverride = t.ticks;
            }
        });
    }

    @Override
    protected void onEnable() {
        VisualHooks.timeOverride = time.get().ticks;
    }

    @Override
    protected void onDisable() {
        VisualHooks.timeOverride = -1;
    }
}
