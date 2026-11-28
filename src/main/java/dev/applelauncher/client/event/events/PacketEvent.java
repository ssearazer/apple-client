package dev.applelauncher.client.event.events;

import dev.applelauncher.client.event.Event;

/**
 * A packet crossing the client's network layer. {@code SEND} events fire
 * before the packet leaves; {@code RECEIVE} before it is handled. Cancelling
 * drops the packet.
 */
public final class PacketEvent extends Event {

    public enum Direction { SEND, RECEIVE }

    private final Direction direction;
    private final Object packet;

    public PacketEvent(Direction direction, Object packet) {
        this.direction = direction;
        this.packet = packet;
    }

    public Direction direction() {
        return direction;
    }

    /**
     * The raw packet object. Typed as {@link Object} so event definitions
     * stay independent of Minecraft's network classes; listeners downcast
     * to the packet types they care about.
     */
    public Object packet() {
        return packet;
    }
}
