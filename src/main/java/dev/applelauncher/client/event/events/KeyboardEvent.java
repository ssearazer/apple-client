package dev.applelauncher.client.event.events;

import dev.applelauncher.client.event.Event;

/**
 * Raw keyboard interaction, in GLFW terms. Cancelling swallows the input
 * before the game sees it (honoured by the input hooks).
 */
public final class KeyboardEvent extends Event {

    public enum Action { PRESS, RELEASE, REPEAT }

    private final Action action;
    private final int key;
    private final int scancode;
    private final int modifiers;

    public KeyboardEvent(Action action, int key, int scancode, int modifiers) {
        this.action = action;
        this.key = key;
        this.scancode = scancode;
        this.modifiers = modifiers;
    }

    public Action action() {
        return action;
    }

    /** GLFW key code. */
    public int key() {
        return key;
    }

    public int scancode() {
        return scancode;
    }

    /** GLFW modifier bitfield (shift/ctrl/alt/super). */
    public int modifiers() {
        return modifiers;
    }
}
