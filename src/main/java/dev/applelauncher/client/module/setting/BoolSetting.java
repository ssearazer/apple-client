package dev.applelauncher.client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** On/off switch. */
public final class BoolSetting extends Setting<Boolean> {

    public BoolSetting(String name, String description, boolean defaultValue) {
        super(name, description, defaultValue);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement json) {
        try {
            set(json.getAsBoolean());
        } catch (Exception ignored) {
        }
    }
}
