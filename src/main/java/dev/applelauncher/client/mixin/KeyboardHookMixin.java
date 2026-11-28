package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.GameHooks;
import net.minecraft.client.Keyboard;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Feeds raw keyboard input into the Apple Client event bus before the game
 * processes it, and swallows the input when a listener cancels.
 */
@Mixin(Keyboard.class)
abstract class KeyboardHookMixin {

    @Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
    private void apple$onKey(long window, int action, KeyInput input, CallbackInfo ci) {
        if (GameHooks.fireKey(input.key(), input.scancode(), input.modifiers(), action)) {
            ci.cancel();
        }
    }
}
