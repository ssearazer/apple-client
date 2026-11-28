package dev.applelauncher.client.config;

import com.google.gson.JsonObject;

/**
 * Anything that can persist state into the active profile. Sections register
 * with the {@link ConfigManager} under a unique id and are round-tripped
 * through JSON on save/load.
 */
public interface ConfigSection {

    /** Unique id — becomes the key inside the profile JSON. */
    String configId();

    /** Serialise current state. */
    JsonObject saveConfig();

    /**
     * Restore state from a previously saved object. Implementations must
     * tolerate missing/extra keys so old profiles load on newer versions.
     */
    void loadConfig(JsonObject json);
}
