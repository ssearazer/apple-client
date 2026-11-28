package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.PerfHooks;
import net.minecraft.client.session.telemetry.TelemetryManager;
import net.minecraft.client.session.telemetry.TelemetrySender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * No Telemetry: swaps Mojang's telemetry sender for the NOOP sender —
 * no session/world events leave the client, and no worker time is spent
 * building them.
 */
@Mixin(TelemetryManager.class)
abstract class TelemetryMixin {

    @Inject(method = "getSender", at = @At("HEAD"), cancellable = true)
    private void apple$noTelemetry(CallbackInfoReturnable<TelemetrySender> cir) {
        if (PerfHooks.disableTelemetry) {
            cir.setReturnValue(TelemetrySender.NOOP);
        }
    }
}
