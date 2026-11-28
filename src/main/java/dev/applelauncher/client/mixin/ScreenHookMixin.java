package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.GameHooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fires {@code GuiOpenEvent} whenever the game swaps screens (cancelling
 * keeps the current screen), and swaps vanilla's TitleScreen for the Apple Client
 * main menu.
 */
@Mixin(MinecraftClient.class)
abstract class ScreenHookMixin {

    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen apple$swapTitle(Screen screen) {
        return GameHooks.replaceScreen(screen);
    }

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void apple$onSetScreen(Screen screen, CallbackInfo ci) {
        if (GameHooks.fireGuiOpen(screen)) {
            ci.cancel();
        }
    }
}
