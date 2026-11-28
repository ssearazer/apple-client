package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.hook.PerfHooks;
import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import dev.applelauncher.client.module.setting.IntSetting;

/**
 * Entity culling: skips rendering entities beyond a configurable radius.
 * On crowded servers (shops, hubs, farms) distant armor stands and item
 * frames are the top render cost — this removes them from the pipeline
 * before state extraction.
 */
public final class EntityCullModule extends Module {

    private final IntSetting distance =
            add(new IntSetting("Distance", "Entity render radius in blocks", 48, 16, 128));

    public EntityCullModule() {
        super("Entity Culling", "Skip rendering far-away entities", Category.UTILITY);
        distance.onChange(v -> {
            if (isEnabled()) {
                apply(v);
            }
        });
    }

    @Override
    protected void onEnable() {
        apply(distance.get());
    }

    @Override
    protected void onDisable() {
        PerfHooks.entityCullDistanceSq = 0;
    }

    private void apply(int blocks) {
        PerfHooks.entityCullDistanceSq = (double) blocks * blocks;
    }
}
