package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.VisualHooks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimpleOption.class)
abstract class GammaMixin {

    @SuppressWarnings("unchecked")
    @Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
    private <T> void apple$fullbrightGamma(CallbackInfoReturnable<T> cir) {
        double override = VisualHooks.gammaOverride;
        if (override < 0) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.options != null
                && (Object) this == client.options.getGamma()) {
            cir.setReturnValue((T) Double.valueOf(override));
        }
    }
}
