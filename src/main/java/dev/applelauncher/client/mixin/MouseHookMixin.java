package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.GameHooks;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Feeds raw mouse input into the Apple Client event bus before the game processes
 * it, and swallows the input when a listener cancels.
 */
@Mixin(Mouse.class)
abstract class MouseHookMixin {

    @Inject(method = "onMouseButton", at = @At("HEAD"), cancellable = true)
    private void apple$onMouseButton(long window, MouseInput input, int action, CallbackInfo ci) {
        if (GameHooks.fireMouseButton(input.button(), action)) {
            ci.cancel();
        }
    }

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void apple$onMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (GameHooks.fireMouseScroll(vertical)) {
            ci.cancel();
        }
    }

    @Inject(method = "onCursorPos", at = @At("HEAD"))
    private void apple$onCursorPos(long window, double x, double y, CallbackInfo ci) {
        GameHooks.fireMouseMove(x, y);
    }
}
