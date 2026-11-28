package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import dev.applelauncher.client.module.setting.BoolSetting;
import dev.applelauncher.client.module.setting.ColorSetting;
import dev.applelauncher.client.module.setting.EnumSetting;
import dev.applelauncher.client.module.setting.IntSetting;
import dev.applelauncher.client.theme.Color;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Custom crosshair: replaces the vanilla crosshair HUD element with a
 * Apple Client-drawn dot / cross / circle in a configurable color. The element is
 * swapped once at construction; while the module is disabled the original
 * vanilla element renders untouched.
 */
public final class CrosshairModule extends Module {

    public enum Style { DOT, CROSS, CIRCLE }

    private final EnumSetting<Style> style =
            add(new EnumSetting<>("Style", "Crosshair shape", Style.CROSS));
    private final IntSetting size =
            add(new IntSetting("Size", "Crosshair size", 4, 2, 10));
    private final ColorSetting color =
            add(new ColorSetting("Color", "Crosshair color", Color.rgb(255, 255, 255)));
    private final BoolSetting outline =
            add(new BoolSetting("Outline", "Dark outline for visibility", true));

    public CrosshairModule() {
        super("Crosshair", "Custom crosshair styles", Category.RENDER);
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla ->
                (context, tickCounter) -> {
                    if (!isEnabled()) {
                        vanilla.render(context, tickCounter);
                        return;
                    }
                    try {
                        drawCrosshair(context);
                    } catch (Throwable t) {
                        vanilla.render(context, tickCounter);
                    }
                });
    }

    private void drawCrosshair(DrawContext ctx) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.options.hudHidden || client.player == null) {
            return;
        }
        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;
        int s = size.get();
        int argb = color.get().argb();
        int shadow = 0xAA000000;

        switch (style.get()) {
            case DOT -> {
                if (outline.get()) {
                    ctx.fill(cx - 2, cy - 2, cx + 2, cy + 2, shadow);
                }
                ctx.fill(cx - 1, cy - 1, cx + 1, cy + 1, argb);
            }
            case CROSS -> {
                if (outline.get()) {
                    ctx.fill(cx - s - 1, cy - 1, cx + s + 1, cy + 2, shadow);
                    ctx.fill(cx - 1, cy - s - 1, cx + 2, cy + s + 1, shadow);
                }
                ctx.fill(cx - s, cy, cx + s + 1, cy + 1, argb);
                ctx.fill(cx, cy - s, cx + 1, cy + s + 1, argb);
            }
            case CIRCLE -> {
                // Small drawn ring from fills (kept chunky-free by symmetry).
                for (int i = -s; i <= s; i++) {
                    for (int j = -s; j <= s; j++) {
                        double d = Math.sqrt(i * i + j * j);
                        if (d >= s - 0.6 && d <= s + 0.4) {
                            ctx.fill(cx + i, cy + j, cx + i + 1, cy + j + 1, argb);
                        }
                    }
                }
            }
        }
    }
}
