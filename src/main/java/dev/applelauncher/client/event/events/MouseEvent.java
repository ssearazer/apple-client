package dev.applelauncher.client.event.events;

import dev.applelauncher.client.event.Event;

/**
 * Raw mouse interaction, in GLFW terms. Cancelling swallows the input before
 * the game sees it (honoured by the input hooks).
 */
public final class MouseEvent extends Event {

    public enum Action { PRESS, RELEASE, SCROLL, MOVE }

    private final Action action;
    private final int button;
    private final double x;
    private final double y;
    private final double scrollDelta;

    public MouseEvent(Action action, int button, double x, double y, double scrollDelta) {
        this.action = action;
        this.button = button;
        this.x = x;
        this.y = y;
        this.scrollDelta = scrollDelta;
    }

    public Action action() {
        return action;
    }

    /** GLFW mouse button index; -1 for pure move/scroll events. */
    public int button() {
        return button;
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    /** Vertical scroll amount; 0 unless {@code action == SCROLL}. */
    public double scrollDelta() {
        return scrollDelta;
    }
}
