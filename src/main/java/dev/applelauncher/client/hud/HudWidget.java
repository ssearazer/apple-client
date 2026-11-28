package dev.applelauncher.client.hud;

import com.google.gson.JsonObject;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.gui.DrawContext;

/**
 * A movable HUD element. Position is stored as an anchor corner plus an
 * offset so widgets keep their intent ("top-right, 10px in") across window
 * resizes and GUI-scale changes.
 */
public abstract class HudWidget {

    public enum Anchor { TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

    private final String id;
    private final String displayName;

    private Anchor anchor = Anchor.TOP_LEFT;
    private float offsetX = 10;
    private float offsetY = 10;
    private boolean enabled = true;

    // Measured each frame by the widget itself.
    protected float width = 60;
    protected float height = 16;

    protected HudWidget(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    /** Set the default placement (used until a saved layout overrides it). */
    protected void defaultPlacement(Anchor anchor, float offsetX, float offsetY) {
        this.anchor = anchor;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public float width() {
        return width;
    }

    public float height() {
        return height;
    }

    /** Record the size measured during render (used for anchoring and editor hit-tests). */
    public void measured(float width, float height) {
        this.width = width;
        this.height = height;
    }

    public Anchor anchor() {
        return anchor;
    }

    // --- placement -------------------------------------------------------

    /** Resolved x for the current screen size. */
    public float resolveX(int screenWidth) {
        return switch (anchor) {
            case TOP_LEFT, BOTTOM_LEFT -> offsetX;
            case TOP_RIGHT, BOTTOM_RIGHT -> screenWidth - offsetX - width;
        };
    }

    /** Resolved y for the current screen size. */
    public float resolveY(int screenHeight) {
        return switch (anchor) {
            case TOP_LEFT, TOP_RIGHT -> offsetY;
            case BOTTOM_LEFT, BOTTOM_RIGHT -> screenHeight - offsetY - height;
        };
    }

    /** Move to an absolute position, re-deriving the nearest anchor + offset. */
    public void placeAt(float x, float y, int screenWidth, int screenHeight) {
        boolean left = x + width / 2f < screenWidth / 2f;
        boolean top = y + height / 2f < screenHeight / 2f;
        anchor = top ? (left ? Anchor.TOP_LEFT : Anchor.TOP_RIGHT)
                : (left ? Anchor.BOTTOM_LEFT : Anchor.BOTTOM_RIGHT);
        offsetX = left ? x : screenWidth - x - width;
        offsetY = top ? y : screenHeight - y - height;
    }

    // --- rendering -------------------------------------------------------

    /**
     * Draw the widget at its resolved position. Implementations should also
     * update {@link #width}/{@link #height} to their measured size.
     */
    public abstract void render(DrawContext draw, Renderer renderer, Theme theme,
                                float x, float y, float tickDelta);

    // --- persistence -----------------------------------------------------

    public JsonObject save() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("anchor", anchor.name());
        json.addProperty("offsetX", offsetX);
        json.addProperty("offsetY", offsetY);
        return json;
    }

    public void load(JsonObject json) {
        try {
            if (json.has("enabled")) {
                enabled = json.get("enabled").getAsBoolean();
            }
            if (json.has("anchor")) {
                anchor = Anchor.valueOf(json.get("anchor").getAsString());
            }
            if (json.has("offsetX")) {
                offsetX = json.get("offsetX").getAsFloat();
            }
            if (json.has("offsetY")) {
                offsetY = json.get("offsetY").getAsFloat();
            }
        } catch (Exception ignored) {
            // Malformed layout entry: keep defaults.
        }
    }
}
