package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.VisualHooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces every vanilla screen background (panorama, dirt, darkening)
 * with the Apple Client backdrop, so Select World / Multiplayer / Options match
 * the client. Toggleable via the Interface module; Apple Client's own screens
 * never call renderBackground, so they're unaffected.
 */
@Mixin(Screen.class)
abstract class ScreenBackdropMixin {

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void apple$customBackdrop(DrawContext context, int mouseX, int mouseY, float delta,
                                     CallbackInfo ci) {
        if (!VisualHooks.customScreenBackdrops) {
            return;
        }
        int w = context.getScaledWindowWidth();
        int h = context.getScaledWindowHeight();
        boolean inWorld = MinecraftClient.getInstance().world != null;
        if (inWorld) {
            // Translucent dim over the (blurred) game.
            context.fill(0, 0, w, h, VisualHooks.dim);
        } else {
            // Full menu backdrop: deep vertical ramp, no panorama.
            context.fillGradient(0, 0, w, h, VisualHooks.bgTop, VisualHooks.bgBottom);
        }
        ci.cancel();
    }
}
