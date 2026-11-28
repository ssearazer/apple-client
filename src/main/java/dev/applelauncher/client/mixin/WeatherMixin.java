package dev.applelauncher.client.mixin;

import dev.applelauncher.client.fx.SeasonFx;
import dev.applelauncher.client.hook.PerfHooks;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.client.render.state.WeatherRenderState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Weather hooks:
 * <ul>
 *   <li>Performance: skips building rain/snow geometry entirely when disabled — precipitation
 *   is one of the worst per-frame allocators during storms. Splash particles/sounds are left
 *   alone (cheap, and useful cues).</li>
 *   <li>Seasons (winter): in the world the game's real snow is drawn in every biome, even when
 *   it is not snowing. The flat screen-space snow is only used on menu screens.</li>
 * </ul>
 */
@Mixin(WeatherRendering.class)
abstract class WeatherMixin {

    @Inject(method = "buildPrecipitationPieces", at = @At("HEAD"), cancellable = true)
    private void apple$skipPrecipitation(World world, int ticks, float tickProgress,
                                        Vec3d cameraPos, WeatherRenderState state, CallbackInfo ci) {
        // Winter snow is an explicit choice, so it wins over the "skip weather" optimisation.
        if (PerfHooks.disableWeatherRender && !SeasonFx.realSnow()) {
            ci.cancel();
        }
    }

    /**
     * Winter: pretend there is always precipitation (so the renderer has something to draw),
     * only inside the weather renderer, so sky colour and fog are not darkened like in a storm.
     */
    @Redirect(method = "buildPrecipitationPieces",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getRainGradient(F)F"),
            require = 0)
    private float apple$rainGradient(World world, float tickProgress) {
        float real = world.getRainGradient(tickProgress);
        return SeasonFx.realSnow() ? Math.max(real, SeasonFx.worldSnowStrength()) : real;
    }

    /** Winter: every loaded column gets snow, whatever the biome says (rain, desert, ocean, ...). */
    @Inject(method = "getPrecipitationAt", at = @At("RETURN"), cancellable = true, require = 0)
    private void apple$forceSnow(World world, BlockPos pos, CallbackInfoReturnable<Biome.Precipitation> cir) {
        if (SeasonFx.realSnow()
                && cir.getReturnValue() != Biome.Precipitation.SNOW
                && world.getChunkManager().isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) {
            cir.setReturnValue(Biome.Precipitation.SNOW);
        }
    }
}
