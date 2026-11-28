package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.TransitionPainter;
import dev.applelauncher.client.hook.VisualHooks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.MessageScreen;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restyles the plain "message" screens ("Preparing resources...", saving,
 * connection waits) with the Apple Client transition look and a sweep bar.
 *
 * <p>MessageScreen inherits {@code render} from Screen, so the hooks live
 * on the methods it actually declares: {@code renderBackground} paints the
 * whole look (status text included, in TTF), and {@code init} is cancelled
 * so the vanilla text widget never draws over it.</p>
 */
@Mixin(MessageScreen.class)
abstract class MessageScreenMixin extends Screen {

    private MessageScreenMixin() {
        super(null);
    }

    @Inject(method = "init", at = @At("HEAD"), cancellable = true)
    private void apple$skipVanillaWidgets(CallbackInfo ci) {
        if (VisualHooks.customScreenBackdrops) {
            ci.cancel();
        }
    }

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void apple$customBackground(DrawContext context, int mouseX, int mouseY, float delta,
                                       CallbackInfo ci) {
        if (!VisualHooks.customScreenBackdrops) {
            return;
        }
        if (TransitionPainter.paint(context, getTitle().getString(), -1f)) {
            ci.cancel();
        }
    }
}
