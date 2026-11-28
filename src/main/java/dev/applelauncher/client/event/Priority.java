package dev.applelauncher.client.event;

/**
 * Dispatch order for {@link Listen} listeners. Higher runs earlier, so
 * {@code FIRST} sees the event before anyone else and {@code MONITOR} sees
 * the final state (and should never mutate or cancel).
 */
public enum Priority {
    FIRST,
    HIGH,
    NORMAL,
    LOW,
    MONITOR
}
