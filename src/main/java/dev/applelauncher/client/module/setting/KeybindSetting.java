package dev.applelauncher.client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** A GLFW key code binding; {@code -1} means unbound. */
public final class KeybindSetting extends Setting<Integer> {

    public static final int UNBOUND = -1;

    public KeybindSetting(String name, String description, int defaultKey) {
        super(name, description, defaultKey);
    }

    public boolean isBound() {
        return get() != UNBOUND;
    }

    public void unbind() {
        set(UNBOUND);
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement json) {
        try {
            set(json.getAsInt());
        } catch (Exception ignored) {
        }
    }
}
