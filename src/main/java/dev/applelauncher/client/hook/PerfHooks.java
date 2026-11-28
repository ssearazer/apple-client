package dev.applelauncher.client.hook;

/**
 * Static switchboard the performance mixins consult every call. Fields are
 * plain volatile primitives — reads are effectively free on the hot paths
 * (particle spawn, entity render) and the owning modules flip them on
 * toggle/setting change.
 */
public final class PerfHooks {

    private PerfHooks() {
    }

    // --- particle limiting ----------------------------------------------

    /** Max particles allowed to spawn per tick window; <=0 disables the cap. */
    public static volatile int particleCapPerTick;
    private static int particlesThisTick;

    /** Called once per client tick by the owning module. */
    public static void resetParticleWindow() {
        particlesThisTick = 0;
    }

    /** @return true if this spawn should be dropped. */
    public static boolean shouldDropParticle() {
        int cap = particleCapPerTick;
        if (cap <= 0) {
            return false;
        }
        return ++particlesThisTick > cap;
    }

    // --- entity render culling ------------------------------------------

    /** Squared max render distance for entities; <=0 disables culling. */
    public static volatile double entityCullDistanceSq;

    /** @return true if the entity at this distance should be skipped. */
    public static boolean shouldCullEntity(double squaredDistance) {
        double limit = entityCullDistanceSq;
        return limit > 0 && squaredDistance > limit;
    }

    // --- misc optimization switches (Performance module) -----------------

    /** Replace Mojang telemetry with the NOOP sender. */
    public static volatile boolean disableTelemetry = true;

    /** Skip tutorial manager ticking + hints. */
    public static volatile boolean disableTutorial = true;

    /** Skip rain/snow geometry building. */
    public static volatile boolean disableWeatherRender;
}
