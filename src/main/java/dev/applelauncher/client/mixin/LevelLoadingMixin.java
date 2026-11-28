package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.TransitionPainter;
import dev.applelauncher.client.hook.VisualHooks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fully replaces the world-entry loading screen ("Loading terrain") with
 * the Apple Client transition look: themed backdrop, TTF status, real chunk-load
 * progress bar. Falls through to vanilla if the painter can't run.
 */
@Mixin(LevelLoadingScreen.class)
abstract class LevelLoadingMixin {

    @Shadow
    private float loadProgress;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void apple$customRender(DrawContext context, int mouseX, int mouseY, float delta,
                                   CallbackInfo ci) {
        if (!VisualHooks.customScreenBackdrops) {
            return;
        }
        if (TransitionPainter.paint(context, "Loading terrain", loadProgress)) {
            ci.cancel();
        }
    }
}
