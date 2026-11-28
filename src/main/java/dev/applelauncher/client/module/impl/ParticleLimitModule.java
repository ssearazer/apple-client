package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.event.Listen;
import dev.applelauncher.client.event.events.TickEvent;
import dev.applelauncher.client.hook.PerfHooks;
import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import dev.applelauncher.client.module.setting.IntSetting;

/**
 * Particle limit: caps how many particles may spawn per tick. Big AoE
 * effects, TNT chains, and cosmetic-heavy servers stop tanking the frame
 * rate; the mixin drops the overflow before objects are even allocated.
 */
public final class ParticleLimitModule extends Module {

    private final IntSetting cap =
            add(new IntSetting("Max per tick", "Particle spawns allowed per tick", 200, 25, 2000));

    public ParticleLimitModule() {
        super("Particle Limit", "Cap particle spawns to protect FPS", Category.UTILITY);
        cap.onChange(v -> {
            if (isEnabled()) {
                PerfHooks.particleCapPerTick = v;
            }
        });
    }

    @Override
    protected void onEnable() {
        PerfHooks.particleCapPerTick = cap.get();
    }

    @Override
    protected void onDisable() {
        PerfHooks.particleCapPerTick = 0;
    }

    @Listen
    public void onTick(TickEvent event) {
        PerfHooks.resetParticleWindow();
    }
}
