package dev.applelauncher.client.module.setting;

import com.google.gson.JsonElement;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Base class for all module settings. A setting is a named, typed value
 * with JSON round-tripping, change listeners, and an optional visibility
 * condition (for settings that only apply when another setting is on).
 */
public abstract class Setting<T> {

    private final String name;
    private final String description;
    private final T defaultValue;
    private T value;
    private final List<Consumer<T>> listeners = new ArrayList<>();
    private java.util.function.BooleanSupplier visibleWhen = () -> true;

    protected Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public String settingName() {
        return name;
    }

    public String description() {
        return description;
    }

    public T get() {
        return value;
    }

    public T defaultValue() {
        return defaultValue;
    }

    public void set(T newValue) {
        T sanitised = sanitise(newValue);
        if (!sanitised.equals(this.value)) {
            this.value = sanitised;
            listeners.forEach(l -> l.accept(sanitised));
        }
    }

    public void reset() {
        set(defaultValue);
    }

    public Setting<T> onChange(Consumer<T> listener) {
        listeners.add(listener);
        return this;
    }

    /** Hide this setting in the UI unless the condition holds. */
    public Setting<T> visibleWhen(java.util.function.BooleanSupplier condition) {
        this.visibleWhen = condition;
        return this;
    }

    public boolean isVisible() {
        return visibleWhen.getAsBoolean();
    }

    /** Clamp/validate an incoming value; default accepts as-is. */
    protected T sanitise(T incoming) {
        return incoming;
    }

    /** Serialise the current value. */
    public abstract JsonElement toJson();

    /** Restore from JSON; must tolerate malformed input by keeping the current value. */
    public abstract void fromJson(JsonElement json);
}
