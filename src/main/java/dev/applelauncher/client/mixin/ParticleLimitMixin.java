package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.PerfHooks;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Particle cap: drops spawns beyond the per-tick budget set by the
 * ParticleLimit module. Zero overhead when the cap is off.
 */
@Mixin(ParticleManager.class)
abstract class ParticleLimitMixin {

    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V",
            at = @At("HEAD"), cancellable = true)
    private void apple$capParticles(Particle particle, CallbackInfo ci) {
        if (PerfHooks.shouldDropParticle()) {
            ci.cancel();
        }
    }
}
