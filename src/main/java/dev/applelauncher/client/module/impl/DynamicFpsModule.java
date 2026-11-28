package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.event.Listen;
import dev.applelauncher.client.event.events.TickEvent;
import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import dev.applelauncher.client.module.setting.IntSetting;
import net.minecraft.client.MinecraftClient;

/**
 * Dynamic FPS: caps the frame rate while the window is unfocused so the
 * game stops burning GPU in the background, restoring the user's cap on
 * refocus/disable.
 */
public final class DynamicFpsModule extends Module {

    private final IntSetting unfocusedFps =
            add(new IntSetting("Unfocused FPS", "Frame cap while the window is in the background", 15, 5, 60));

    private Integer savedCap;
    private boolean capApplied;

    public DynamicFpsModule() {
        super("Dynamic FPS", "Save GPU when the game is in the background", Category.UTILITY);
    }

    @Listen
    public void onTick(TickEvent event) {
        MinecraftClient client = MinecraftClient.getInstance();
        boolean focused = client.isWindowFocused();
        if (!focused && !capApplied) {
            savedCap = client.options.getMaxFps().getValue();
            client.options.getMaxFps().setValue(unfocusedFps.get());
            capApplied = true;
        } else if (focused && capApplied) {
            restore(client);
        }
    }

    @Override
    protected void onDisable() {
        restore(MinecraftClient.getInstance());
    }

    private void restore(MinecraftClient client) {
        if (capApplied && savedCap != null) {
            client.options.getMaxFps().setValue(savedCap);
        }
        capApplied = false;
        savedCap = null;
    }
}
