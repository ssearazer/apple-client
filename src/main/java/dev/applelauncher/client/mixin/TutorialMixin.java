package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.PerfHooks;
import net.minecraft.client.tutorial.TutorialManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * No Tutorial: skips the tutorial manager's per-tick work (and with it the
 * "Press W to move" style toasts) for players who don't need them.
 */
@Mixin(TutorialManager.class)
abstract class TutorialMixin {

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void apple$skipTutorial(ClientWorld world, HitResult target, CallbackInfo ci) {
        if (PerfHooks.disableTutorial) {
            ci.cancel();
        }
    }
}
