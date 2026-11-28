package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import net.minecraft.client.MinecraftClient;

/** No Hurt Cam: removes the screen tilt when you take damage. */
public final class NoHurtCamModule extends Module {

    private Double saved;

    public NoHurtCamModule() {
        super("No Hurt Cam", "Remove the damage screen shake", Category.RENDER);
    }

    @Override
    protected void onEnable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null) {
            saved = client.options.getDamageTiltStrength().getValue();
            client.options.getDamageTiltStrength().setValue(0.0);
        }
    }

    @Override
    protected void onDisable() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options != null && saved != null) {
            client.options.getDamageTiltStrength().setValue(saved);
            saved = null;
        }
    }
}
