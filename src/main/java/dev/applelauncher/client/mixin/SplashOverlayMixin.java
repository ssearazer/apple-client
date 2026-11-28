package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.SplashPainter;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.resource.ResourceReload;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Paints the Apple Client web-style loading screen over the vanilla splash.
 *
 * <p>Deliberately injected at TAIL without cancelling: vanilla's render is
 * also its completion state machine (fade-out, overlay removal, exception
 * handling), so we never interrupt it. Our full-screen paint simply covers
 * the vanilla art while loading and fades away in step with the handoff.
 * If the painter ever throws, players just see the vanilla splash.</p>
 */
@Mixin(SplashOverlay.class)
abstract class SplashOverlayMixin {

    @Shadow
    @Final
    private ResourceReload reload;

    @Inject(method = "render", at = @At("TAIL"))
    private void apple$paint(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        SplashPainter.paint(context, reload.getProgress(), reload.isComplete());
    }
}
