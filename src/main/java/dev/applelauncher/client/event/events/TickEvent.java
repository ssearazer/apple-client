package dev.applelauncher.client.event.events;

import dev.applelauncher.client.event.Event;

/** Fired once per client tick, before the world is ticked. Not cancellable. */
public final class TickEvent extends Event {

    public static final TickEvent INSTANCE = new TickEvent();

    private TickEvent() {
    }
}
