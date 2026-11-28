package dev.applelauncher.client.core;

/**
 * Lifecycle contract for every Apple Client subsystem (event bus, config manager,
 * render engine, ...). Services are registered with the {@link ServiceRegistry}
 * and started by the {@link AppleClient} kernel in registration order.
 *
 * <p>Both lifecycle methods are invoked under a crash guard: a service that
 * throws is marked degraded and skipped, but never crashes the game or blocks
 * the remaining services.</p>
 */
public interface Service {

    /** Human-readable name used in logs and diagnostics. */
    String name();

    /**
     * Initialise the service. Called once during kernel boot, after all
     * services have been registered — so services may look up their
     * dependencies from the registry here.
     */
    void init(ServiceRegistry registry) throws Exception;

    /** Release resources. Called during kernel shutdown in reverse order. */
    default void shutdown() {
    }
}
