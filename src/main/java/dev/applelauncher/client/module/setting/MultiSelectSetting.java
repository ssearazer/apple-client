package dev.applelauncher.client.module.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Multiple choices from a fixed option list. */
public final class MultiSelectSetting extends Setting<Set<String>> {

    private final List<String> options;

    public MultiSelectSetting(String name, String description,
                              List<String> options, Set<String> defaultSelected) {
        super(name, description, new LinkedHashSet<>(defaultSelected));
        this.options = List.copyOf(options);
    }

    public List<String> options() {
        return options;
    }

    public boolean isSelected(String option) {
        return get().contains(option);
    }

    public void toggle(String option) {
        if (!options.contains(option)) {
            return;
        }
        Set<String> next = new LinkedHashSet<>(get());
        if (!next.remove(option)) {
            next.add(option);
        }
        set(next);
    }

    @Override
    protected Set<String> sanitise(Set<String> incoming) {
        Set<String> filtered = new LinkedHashSet<>(incoming);
        filtered.retainAll(options);
        return filtered;
    }

    @Override
    public JsonElement toJson() {
        JsonArray array = new JsonArray();
        get().forEach(array::add);
        return array;
    }

    @Override
    public void fromJson(JsonElement json) {
        try {
            Set<String> selected = new LinkedHashSet<>();
            json.getAsJsonArray().forEach(e -> selected.add(e.getAsString()));
            set(selected);
        } catch (Exception ignored) {
        }
    }
}
