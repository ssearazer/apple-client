package dev.applelauncher.client.event.events;

import dev.applelauncher.client.event.Event;

/** Client world lifecycle notifications. Not cancellable. */
public final class WorldEvent extends Event {

    public enum State { LOAD, UNLOAD }

    private final State state;

    public WorldEvent(State state) {
        this.state = state;
    }

    public State state() {
        return state;
    }
}
