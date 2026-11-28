package dev.applelauncher.client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Free-form text value. */
public final class TextSetting extends Setting<String> {

    public TextSetting(String name, String description, String defaultValue) {
        super(name, description, defaultValue);
    }

    @Override
    protected String sanitise(String incoming) {
        return incoming == null ? "" : incoming;
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement json) {
        try {
            set(json.getAsString());
        } catch (Exception ignored) {
        }
    }
}
