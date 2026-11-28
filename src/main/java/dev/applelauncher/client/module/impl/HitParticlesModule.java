package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.module.setting.IntSetting;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;

/** Hit Particles: particles when you hit an entity. Off = particle count 0. */
public final class HitParticlesModule extends ExternalMod {

    private final IntSetting count =
            add(new IntSetting("Count", "Particles per hit", 25, 1, 100));

    public HitParticlesModule() {
        super("Hit Particles", "Particles on hit", "hit_particles");
        count.onChange(v -> {
            if (isEnabled()) {
                sync();
            }
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void apply(boolean on) throws Throwable {
        Field f = cls("kr.icetang0123.mods.hit_particles.config.ConfigScreenFactory").getField("particleCount");
        ((AtomicReference<Integer>) f.get(null)).set(on ? count.get() : 0);
    }
}
