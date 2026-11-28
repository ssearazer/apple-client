package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.event.Listen;
import dev.applelauncher.client.event.events.TickEvent;
import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import net.minecraft.client.MinecraftClient;

/** ToggleSprint: keeps sprint held without holding the key. */
public final class ToggleSprintModule extends Module {

    public ToggleSprintModule() {
        super("Toggle Sprint", "Sprint without holding the key", Category.MOVEMENT);
    }

    @Listen
    public void onTick(TickEvent event) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.currentScreen == null) {
            client.options.sprintKey.setPressed(true);
        }
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) {
            client.options.sprintKey.setPressed(false);
        }
    }
}
