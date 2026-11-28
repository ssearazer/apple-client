package dev.applelauncher.client.event.events;

import dev.applelauncher.client.event.Event;

/**
 * Fired when the game is about to open (or close, with {@code null}) a
 * screen. Cancelling keeps the current screen.
 */
public final class GuiOpenEvent extends Event {

    private final Object screen;

    public GuiOpenEvent(Object screen) {
        this.screen = screen;
    }

    /** The screen being opened, or null when closing; typed loosely to keep events MC-agnostic. */
    public Object screen() {
        return screen;
    }
}
