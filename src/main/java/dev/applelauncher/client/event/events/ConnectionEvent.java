package dev.applelauncher.client.event.events;

import dev.applelauncher.client.event.Event;

/**
 * Connection lifecycle: {@code JOIN} fires when the play connection is
 * established, {@code DISCONNECT} when it closes. Not cancellable.
 */
public final class ConnectionEvent extends Event {

    public enum State { JOIN, DISCONNECT }

    private final State state;

    public ConnectionEvent(State state) {
        this.state = state;
    }

    public State state() {
        return state;
    }
}
