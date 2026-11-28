package dev.applelauncher.client.hud.widget;

import dev.applelauncher.client.hud.HudWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

/** Armor durability: the four armor pieces with durability bars. */
public final class ArmorStatusWidget extends HudWidget {

    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public ArmorStatusWidget() {
        super("armor-status", "Armor Status");
        defaultPlacement(Anchor.TOP_RIGHT, 10, 260);
        setEnabled(false);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        float cell = 20;
        float pad = 5;
        float w = pad * 2 + SLOTS.length * cell;
        float h = pad * 2 + cell + 3;
        measured(w, h);

        renderer.roundedRect(draw, x, y, w, h, 5f, theme.color("surface.raised").fade(0.85f));
        renderer.roundedOutline(draw, x, y, w, h, 5f, 1f, theme.color("surface.stroke").fade(0.6f));

        if (client.player == null) {
            return;
        }
        float ix = x + pad + 2;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = client.player.getEquippedStack(slot);
            if (!stack.isEmpty()) {
                draw.drawItem(stack, Math.round(ix), Math.round(y + pad));
                // Durability bar under the item.
                if (stack.getMaxDamage() > 0) {
                    float frac = 1f - (float) stack.getDamage() / stack.getMaxDamage();
                    Color bar = frac > 0.5f ? theme.color("state.success")
                            : frac > 0.2f ? theme.color("state.warning") : theme.color("state.danger");
                    renderer.rect(draw, ix, y + pad + 17, 16 * frac, 2, bar);
                }
            }
            ix += cell;
        }
    }
}
