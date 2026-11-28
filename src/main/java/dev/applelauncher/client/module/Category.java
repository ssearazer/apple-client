package dev.applelauncher.client.module;

/** Feature grouping shown as the Click GUI sidebar. */
public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    RENDER("Render"),
    HUD("HUD"),
    UTILITY("Utility"),
    CLIENT("Client");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
