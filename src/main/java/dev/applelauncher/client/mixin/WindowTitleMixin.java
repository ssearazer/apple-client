package dev.applelauncher.client.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Brands the OS window/tab title as Apple Client instead of "Minecraft". */
@Mixin(MinecraftClient.class)
abstract class WindowTitleMixin {

    @Inject(method = "getWindowTitle", at = @At("RETURN"), cancellable = true)
    private void apple$brandTitle(CallbackInfoReturnable<String> cir) {
        // Keep vanilla's state suffix (e.g. "- Singleplayer") for context.
        String vanilla = cir.getReturnValue();
        String suffix = "";
        int dash = vanilla.indexOf(" - ");
        if (dash >= 0) {
            suffix = vanilla.substring(dash);
        }
        cir.setReturnValue("Apple Client" + suffix);
    }
}
