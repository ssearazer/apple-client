package dev.applelauncher.client;

import net.minecraft.util.Identifier;

/**
 * Single source for the client's name, version and artwork, so the home
 * screen, menu header, window title and splash never drift apart.
 */
public final class Branding {

    public static final String NAME = "Apple Client";
    /** Wordmark parts: "Apple" in semibold, "Client" lighter. */
    public static final String WORD_1 = "Apple";
    public static final String WORD_2 = "Client";
    public static final String VERSION = "1.1.0";
    public static final String MINECRAFT = "1.21.11";

    /** White apple + orbit ring on transparent, tinted by the theme at draw time. */
    public static final Identifier LOGO =
            Identifier.of(AppleLauncherClient.MOD_ID, "textures/gui/logo.png");

    private Branding() {
    }
}
