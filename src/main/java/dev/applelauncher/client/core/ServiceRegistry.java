package dev.applelauncher.client.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Dependency-injection style service registry — the alternative to global
 * static managers. Subsystems are registered by interface type and looked up
 * by any consumer that holds a reference to the registry.
 *
 * <p>Registration order is preserved: services are initialised in the order
 * they were registered and shut down in reverse.</p>
 */
public final class ServiceRegistry {

    private final Map<Class<?>, Service> services = new LinkedHashMap<>();

    /**
     * Register a service under a key type (usually the service's interface).
     * Re-registering a key replaces the previous binding.
     */
    public <T extends Service> T register(Class<T> type, T service) {
        services.put(type, service);
        return service;
    }

    /**
     * Look up a required service. Throws if absent — use {@link #find} for
     * services that may be degraded/unavailable.
     */
    public <T extends Service> T get(Class<T> type) {
        Service service = services.get(type);
        if (service == null) {
            throw new IllegalStateException("No service registered for " + type.getName());
        }
        return type.cast(service);
    }

    /** Look up an optional service; empty if never registered or removed. */
    public <T extends Service> Optional<T> find(Class<T> type) {
        return Optional.ofNullable(type.cast(services.get(type)));
    }

    /** Remove a binding (used by the kernel to evict services that failed to init). */
    void evict(Class<?> type) {
        services.remove(type);
    }

    /** Registration-ordered snapshot of all bindings. */
    List<Map.Entry<Class<?>, Service>> entries() {
        return Collections.unmodifiableList(new ArrayList<>(services.entrySet()));
    }
}
