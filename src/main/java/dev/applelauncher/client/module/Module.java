package dev.applelauncher.client.module;

import com.google.gson.JsonObject;
import dev.applelauncher.client.anim.AnimatedValue;
import dev.applelauncher.client.anim.Easing;
import dev.applelauncher.client.event.EventBus;
import dev.applelauncher.client.module.setting.KeybindSetting;
import dev.applelauncher.client.module.setting.Setting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A toggleable client feature. Subclasses declare settings in their
 * constructor via {@link #add} and override {@link #onEnable}/{@link #onDisable}.
 *
 * <p>While enabled, the module is subscribed to the event bus, so any
 * {@code @Listen} methods on it receive events; disabling unsubscribes.
 * Toggling drives {@link #activation}, an animated 0-1 value the UI uses
 * for enable/disable transitions.</p>
 */
public abstract class Module {

    private final String id;
    private final String displayName;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private final KeybindSetting keybind = new KeybindSetting("Keybind", "Toggle key", KeybindSetting.UNBOUND);
    private final AnimatedValue activation = new AnimatedValue(0f);

    private EventBus bus;
    private boolean enabled;

    protected Module(String displayName, String description, Category category) {
        this.displayName = displayName;
        this.description = description;
        this.category = category;
        this.id = displayName.toLowerCase(Locale.ROOT).replace(' ', '-');
    }

    // --- identity --------------------------------------------------------

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public String description() {
        return description;
    }

    public Category category() {
        return category;
    }

    // --- settings --------------------------------------------------------

    /** Declare a setting; call from the subclass constructor. */
    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    public List<Setting<?>> settings() {
        return settings;
    }

    public KeybindSetting keybind() {
        return keybind;
    }

    // --- toggle lifecycle ------------------------------------------------

    public boolean isEnabled() {
        return enabled;
    }

    /** Animated 0 (off) to 1 (on) used by UI and HUD transitions. */
    public AnimatedValue activation() {
        return activation;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean enable) {
        if (this.enabled == enable) {
            return;
        }
        this.enabled = enable;
        activation.animateTo(enable ? 1f : 0f, 0.25f, Easing.CUBIC_OUT);
        try {
            if (enable) {
                if (bus != null) {
                    bus.subscribe(this);
                }
                onEnable();
            } else {
                if (bus != null) {
                    bus.unsubscribe(this);
                }
                onDisable();
            }
        } catch (Throwable t) {
            // A module that throws on toggle is force-disabled, never fatal.
            this.enabled = false;
            activation.snapTo(0f);
            if (bus != null) {
                bus.unsubscribe(this);
            }
            org.slf4j.LoggerFactory.getLogger("AppleClient/Modules")
                    .error("Module '{}' threw during toggle — disabled.", displayName, t);
        }
    }

    /** Called by the manager once so toggling can (un)subscribe listeners. */
    void bindBus(EventBus bus) {
        this.bus = bus;
    }

    protected void onEnable() {
    }

    protected void onDisable() {
    }

    // --- persistence -----------------------------------------------------

    public JsonObject saveState() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.add("keybind", keybind.toJson());
        JsonObject settingsJson = new JsonObject();
        for (Setting<?> setting : settings) {
            settingsJson.add(setting.settingName(), setting.toJson());
        }
        json.add("settings", settingsJson);
        return json;
    }

    public void loadState(JsonObject json) {
        if (json.has("keybind")) {
            keybind.fromJson(json.get("keybind"));
        }
        if (json.has("settings") && json.get("settings").isJsonObject()) {
            JsonObject settingsJson = json.getAsJsonObject("settings");
            for (Setting<?> setting : settings) {
                if (settingsJson.has(setting.settingName())) {
                    setting.fromJson(settingsJson.get(setting.settingName()));
                }
            }
        }
        if (json.has("enabled") && json.get("enabled").getAsBoolean()) {
            setEnabled(true);
            activation.snapTo(1f); // no animation on startup restore
        }
    }
}
