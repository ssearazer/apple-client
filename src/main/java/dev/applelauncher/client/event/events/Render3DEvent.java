package dev.applelauncher.client.event.events;

import dev.applelauncher.client.event.Event;

/**
 * 3D world render pass, fired after entities/level rendering with the world
 * matrices still active. Used for in-world visuals. Not cancellable.
 */
public final class Render3DEvent extends Event {

    private final Object matrices;
    private final float tickDelta;

    public Render3DEvent(Object matrices, float tickDelta) {
        this.matrices = matrices;
        this.tickDelta = tickDelta;
    }

    /** The active matrix stack; typed loosely to keep events MC-agnostic. */
    public Object matrices() {
        return matrices;
    }

    public float tickDelta() {
        return tickDelta;
    }
}
