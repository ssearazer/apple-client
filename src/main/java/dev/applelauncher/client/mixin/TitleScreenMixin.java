package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.GameHooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Catch-all replacement of the vanilla title screen: the game's initial
 * screen is installed without going through {@code setScreen}, so the
 * swap in {@link ScreenHookMixin} alone can miss it. Intercepting
 * {@code TitleScreen.init} covers every path.
 */
@Mixin(TitleScreen.class)
abstract class TitleScreenMixin {

    @Inject(method = "init()V", at = @At("HEAD"), cancellable = true)
    private void apple$swapForMainMenu(CallbackInfo ci) {
        Object replacement = GameHooks.replaceScreen(this);
        if (replacement != this && replacement instanceof Screen screen) {
            ci.cancel();
            MinecraftClient.getInstance().setScreen(screen);
        }
    }
}
