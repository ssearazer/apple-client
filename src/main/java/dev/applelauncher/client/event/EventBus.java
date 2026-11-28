package dev.applelauncher.client.event;

import dev.applelauncher.client.core.Service;
import dev.applelauncher.client.core.ServiceRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Annotation-driven event bus.
 *
 * <p>Listeners are discovered via {@link Listen} on subscription, bound to
 * {@link MethodHandle}s (no per-dispatch reflection), and stored per event
 * type in priority order. Dispatch iterates a {@link CopyOnWriteArrayList},
 * so listeners may subscribe/unsubscribe from inside a callback.</p>
 *
 * <p>A listener that throws is logged and skipped — one broken module never
 * breaks the rest of the pipeline.</p>
 */
public final class EventBus implements Service {

    private static final Logger LOGGER = LoggerFactory.getLogger("AppleClient/EventBus");

    /** One resolved listener method on one subscriber instance. */
    private record Handler(Object owner, MethodHandle handle, Priority priority, boolean receiveCancelled) {
    }

    private final Map<Class<?>, CopyOnWriteArrayList<Handler>> handlers = new ConcurrentHashMap<>();
    private final MethodHandles.Lookup lookup = MethodHandles.lookup();

    @Override
    public String name() {
        return "event-bus";
    }

    @Override
    public void init(ServiceRegistry registry) {
        // Stateless at boot; subscribers arrive as other services start.
    }

    /** Register every {@link Listen}-annotated method on the subscriber. */
    public void subscribe(Object subscriber) {
        for (Method method : subscriber.getClass().getMethods()) {
            Listen listen = method.getAnnotation(Listen.class);
            if (listen == null) {
                continue;
            }
            if (method.getParameterCount() != 1 || !Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
                LOGGER.warn("@Listen method {}#{} must take exactly one Event parameter — ignored.",
                        subscriber.getClass().getSimpleName(), method.getName());
                continue;
            }
            Class<?> eventType = method.getParameterTypes()[0];
            try {
                MethodHandle handle = lookup.unreflect(method).bindTo(subscriber);
                List<Handler> list = handlers.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>());
                list.add(new Handler(subscriber, handle, listen.priority(), listen.receiveCancelled()));
                list.sort(Comparator.comparingInt(h -> h.priority().ordinal()));
            } catch (IllegalAccessException e) {
                LOGGER.error("Cannot bind listener {}#{}.", subscriber.getClass().getSimpleName(), method.getName(), e);
            }
        }
    }

    /** Remove every listener owned by the subscriber. */
    public void unsubscribe(Object subscriber) {
        List<Class<?>> emptied = new ArrayList<>();
        handlers.forEach((type, list) -> {
            list.removeIf(handler -> handler.owner() == subscriber);
            if (list.isEmpty()) {
                emptied.add(type);
            }
        });
        emptied.forEach(handlers::remove);
    }

    /**
     * Dispatch an event to all listeners registered for its exact class,
     * in priority order. Returns the event for fluent cancellation checks:
     * {@code if (bus.post(new PacketSendEvent(p)).isCancelled()) return;}
     */
    public <E extends Event> E post(E event) {
        List<Handler> list = handlers.get(event.getClass());
        if (list == null || list.isEmpty()) {
            return event;
        }
        for (Handler handler : list) {
            if (event.isCancelled() && !handler.receiveCancelled()) {
                continue;
            }
            try {
                handler.handle().invoke(event);
            } catch (Throwable t) {
                LOGGER.error("Listener {} threw handling {} — skipped.",
                        handler.owner().getClass().getName(), event.getClass().getSimpleName(), t);
            }
        }
        return event;
    }
}
