package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.VisualHooks;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * TimeChanger hook: overrides the CLIENT world's perceived time of day so
 * the sky renders at a fixed hour. Guarded to ClientWorld instances only —
 * the integrated server's world keeps real time.
 */
@Mixin(World.class)
abstract class WorldTimeMixin {

    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void apple$overrideTime(CallbackInfoReturnable<Long> cir) {
        long override = VisualHooks.timeOverride;
        if (override >= 0 && (Object) this instanceof ClientWorld) {
            cir.setReturnValue(override);
        }
    }
}
