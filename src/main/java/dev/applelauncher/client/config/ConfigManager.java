package dev.applelauncher.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.applelauncher.client.core.Service;
import dev.applelauncher.client.core.ServiceRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Profile-based JSON persistence.
 *
 * <p>All state lives under {@code <game dir>/applelauncher/profiles/<name>.json} as a
 * single JSON document keyed by {@link ConfigSection#configId()}. Writes go
 * through a temp file + atomic move so a crash mid-save can never corrupt a
 * profile; loads that hit malformed JSON are quarantined (renamed to
 * {@code .broken}) instead of crashing.</p>
 */
public final class ConfigManager implements Service {

    private static final Logger LOGGER = LoggerFactory.getLogger("AppleClient/Config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String DEFAULT_PROFILE = "default";

    private final Map<String, ConfigSection> sections = new LinkedHashMap<>();
    private Path profilesDir;
    private String activeProfile = DEFAULT_PROFILE;

    @Override
    public String name() {
        return "config-manager";
    }

    @Override
    public void init(ServiceRegistry registry) throws IOException {
        // Resolve the game directory without touching MC classes: Fabric sets
        // the working directory to the game dir on the client.
        profilesDir = Paths.get("applelauncher", "profiles").toAbsolutePath();
        Files.createDirectories(profilesDir);
        LOGGER.info("Profiles directory: {}", profilesDir);
    }

    @Override
    public void shutdown() {
        save();
    }

    /** Register a section and immediately hydrate it from the active profile. */
    public void attach(ConfigSection section) {
        sections.put(section.configId(), section);
        JsonObject profile = readProfile(activeProfile);
        if (profile != null && profile.has(section.configId())) {
            hydrate(section, profile);
        }
    }

    public String activeProfile() {
        return activeProfile;
    }

    /** All profile names present on disk (always includes the active one). */
    public List<String> listProfiles() {
        List<String> names = new ArrayList<>();
        try (var stream = Files.list(profilesDir)) {
            stream.filter(p -> p.getFileName().toString().endsWith(".json"))
                    .forEach(p -> {
                        String file = p.getFileName().toString();
                        names.add(file.substring(0, file.length() - ".json".length()));
                    });
        } catch (IOException e) {
            LOGGER.error("Cannot list profiles.", e);
        }
        if (!names.contains(activeProfile)) {
            names.add(activeProfile);
        }
        return names;
    }

    /** Persist the current profile, then load {@code name} into all sections. */
    public void switchProfile(String name) {
        save();
        activeProfile = name;
        load();
    }

    /** Load the active profile into every registered section. */
    public void load() {
        JsonObject profile = readProfile(activeProfile);
        if (profile == null) {
            return;
        }
        for (ConfigSection section : sections.values()) {
            hydrate(section, profile);
        }
    }

    /** Save every registered section into the active profile (atomic write). */
    public void save() {
        if (sections.isEmpty() || profilesDir == null) {
            return;
        }
        JsonObject profile = new JsonObject();
        for (ConfigSection section : sections.values()) {
            try {
                profile.add(section.configId(), section.saveConfig());
            } catch (Throwable t) {
                LOGGER.error("Section '{}' failed to serialise — its state is not saved.", section.configId(), t);
            }
        }
        Path target = profilePath(activeProfile);
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");
        try {
            Files.writeString(temp, GSON.toJson(profile), StandardCharsets.UTF_8);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            LOGGER.error("Cannot save profile '{}'.", activeProfile, e);
        }
    }

    private void hydrate(ConfigSection section, JsonObject profile) {
        if (!profile.has(section.configId())) {
            return;
        }
        try {
            section.loadConfig(profile.getAsJsonObject(section.configId()));
        } catch (Throwable t) {
            LOGGER.error("Section '{}' failed to load — keeping defaults.", section.configId(), t);
        }
    }

    private JsonObject readProfile(String name) {
        Path path = profilePath(name);
        if (!Files.exists(path)) {
            return null;
        }
        try {
            String raw = Files.readString(path, StandardCharsets.UTF_8);
            return JsonParser.parseString(raw).getAsJsonObject();
        } catch (Exception e) {
            // Corrupt profile: quarantine it so defaults load and the user's
            // broken file is preserved for inspection rather than overwritten.
            LOGGER.error("Profile '{}' is corrupt — quarantining and using defaults.", name, e);
            try {
                Files.move(path, path.resolveSibling(path.getFileName() + ".broken"),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException io) {
                LOGGER.error("Could not quarantine corrupt profile.", io);
            }
            return null;
        }
    }

    private Path profilePath(String name) {
        // Guard against path traversal in profile names.
        String safe = name.replaceAll("[^a-zA-Z0-9-_ ]", "_");
        return profilesDir.resolve(safe + ".json");
    }
}
