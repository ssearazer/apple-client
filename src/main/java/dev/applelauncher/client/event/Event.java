package dev.applelauncher.client.event;

/**
 * Base type for everything dispatched through the {@link EventBus}.
 *
 * <p>Events are plain mutable objects; listeners may read and (where the
 * event supports it) cancel them. Cancellation short-circuits dispatch to
 * lower-priority listeners only if the publisher honours it.</p>
 */
public abstract class Event {

    private boolean cancelled;

    /** Whether some listener has cancelled this event. */
    public boolean isCancelled() {
        return cancelled;
    }

    /**
     * Cancel the event. Only meaningful for events whose publisher checks
     * {@link #isCancelled()} — e.g. packet and input events.
     */
    public void cancel() {
        this.cancelled = true;
    }
}
