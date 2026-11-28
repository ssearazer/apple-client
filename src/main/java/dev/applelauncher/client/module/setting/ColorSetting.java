package dev.applelauncher.client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.applelauncher.client.theme.Color;

/** ARGB color picker value. */
public final class ColorSetting extends Setting<Color> {

    public ColorSetting(String name, String description, Color defaultValue) {
        super(name, description, defaultValue);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get().argb());
    }

    @Override
    public void fromJson(JsonElement json) {
        try {
            set(new Color(json.getAsInt()));
        } catch (Exception ignored) {
        }
    }
}
