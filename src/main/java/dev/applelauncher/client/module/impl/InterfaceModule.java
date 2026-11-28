package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.hook.VisualHooks;
import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import dev.applelauncher.client.module.setting.BoolSetting;

/**
 * Interface: controls how far Apple Client restyles vanilla UI — themed screen
 * backdrops everywhere and the terrain-loading preview. On by default;
 * each piece can be turned off individually.
 */
public final class InterfaceModule extends Module {

    private final BoolSetting backdrops =
            add(new BoolSetting("Themed screens", "Apple Client backdrop on all vanilla menus", true));
    private final BoolSetting hideChunkMap =
            add(new BoolSetting("Hide chunk preview", "Skip the terrain-loading chunk map", true));

    public InterfaceModule() {
        super("Interface", "How much of the game UI Apple Client restyles", Category.CLIENT);
        backdrops.onChange(v -> apply());
        hideChunkMap.onChange(v -> apply());
        setEnabled(true);
        activation().snapTo(1f);
        apply();
    }

    private void apply() {
        boolean on = isEnabled();
        VisualHooks.customScreenBackdrops = on && backdrops.get();
        VisualHooks.skipChunkMapPreview = on && hideChunkMap.get();
    }

    @Override
    protected void onEnable() {
        apply();
    }

    @Override
    protected void onDisable() {
        VisualHooks.customScreenBackdrops = false;
        VisualHooks.skipChunkMapPreview = false;
    }
}
