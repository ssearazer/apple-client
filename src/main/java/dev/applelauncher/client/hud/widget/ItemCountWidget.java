package dev.applelauncher.client.hud.widget;

import dev.applelauncher.client.hud.HudWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Base for "count how many of item X I'm carrying" widgets (arrows, pots,
 * totems, pearls).
 */
abstract class ItemCountWidget extends HudWidget {

    private final String label;

    protected ItemCountWidget(String id, String displayName, String label) {
        super(id, displayName);
        this.label = label;
        setEnabled(false);
    }

    /** True if this stack counts toward the total. */
    protected abstract boolean matches(ItemStack stack);

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        int count = 0;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            PlayerInventory inventory = client.player.getInventory();
            for (int i = 0; i < inventory.size(); i++) {
                ItemStack stack = inventory.getStack(i);
                if (!stack.isEmpty() && matches(stack)) {
                    count += stack.getCount();
                }
            }
        }
        WidgetChrome.pill(draw, renderer, theme, this, x, y, label, String.valueOf(count));
    }

    static boolean isItem(ItemStack stack, Item item) {
        return stack.getItem() == item;
    }
}
