package dev.applelauncher.client.module.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

/** Float slider with min/max bounds and a display step. */
public final class FloatSetting extends Setting<Float> {

    private final float min;
    private final float max;
    private final float step;

    public FloatSetting(String name, String description, float defaultValue,
                        float min, float max, float step) {
        super(name, description, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    public float min() {
        return min;
    }

    public float max() {
        return max;
    }

    public float step() {
        return step;
    }

    @Override
    protected Float sanitise(Float incoming) {
        return Math.max(min, Math.min(max, incoming));
    }

    @Override
    public JsonElement toJson() {
        return new JsonPrimitive(get());
    }

    @Override
    public void fromJson(JsonElement json) {
        try {
            set(json.getAsFloat());
        } catch (Exception ignored) {
        }
    }
}
