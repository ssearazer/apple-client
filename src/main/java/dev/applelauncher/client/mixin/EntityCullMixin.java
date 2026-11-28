package dev.applelauncher.client.mixin;

import dev.applelauncher.client.hook.PerfHooks;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Distance-based entity render culling: entities beyond the EntityCull
 * module's radius are skipped before any render state is extracted.
 */
@Mixin(EntityRenderManager.class)
abstract class EntityCullMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void apple$cullByDistance(E entity, Frustum frustum,
                                                        double x, double y, double z,
                                                        CallbackInfoReturnable<Boolean> cir) {
        if (PerfHooks.shouldCullEntity(entity.squaredDistanceTo(x, y, z))) {
            cir.setReturnValue(false);
        }
    }
}
