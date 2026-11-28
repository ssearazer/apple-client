package dev.applelauncher.client.event.events;

import dev.applelauncher.client.event.Event;

/**
 * An incoming chat line, after the game has received it but before it is
 * shown. Cancelling hides the line from the chat HUD.
 */
public final class ChatEvent extends Event {

    private final String message;

    public ChatEvent(String message) {
        this.message = message;
    }

    /** Plain-text content of the chat line. */
    public String message() {
        return message;
    }
}
