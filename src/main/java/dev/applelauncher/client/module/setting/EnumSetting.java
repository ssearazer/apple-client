package dev.applelauncher.client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Single choice from an enum's constants. */
public final class EnumSetting<E extends Enum<E>> extends Setting<E> {

    private final Class<E> enumClass;

    public EnumSetting(String name, String description, E defaultValue) {
        super(name, description, defaultValue);
        this.enumClass = defaultValue.getDeclaringClass();
    }

    public E[] options() {
        return enumClass.getEnumConstants();
    }

    /** Cycle to the next constant (wraps). */
    public void next() {
        E[] values = options();
        set(values[(get().ordinal() + 1) % values.length]);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get().name());
    }

    @Override
    public void fromJson(JsonElement json) {
        try {
            set(Enum.valueOf(enumClass, json.getAsString()));
        } catch (Exception ignored) {
        }
    }
}
