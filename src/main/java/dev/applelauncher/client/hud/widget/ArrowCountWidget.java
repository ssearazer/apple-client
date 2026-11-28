package dev.applelauncher.client.hud.widget;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Arrow count in inventory. */
public final class ArrowCountWidget extends ItemCountWidget {

    public ArrowCountWidget() {
        super("arrows", "Arrow Count", "ARROWS");
        defaultPlacement(Anchor.TOP_RIGHT, 10, 130);
    }

    @Override
    protected boolean matches(ItemStack stack) {
        return isItem(stack, Items.ARROW)
                || isItem(stack, Items.TIPPED_ARROW)
                || isItem(stack, Items.SPECTRAL_ARROW);
    }
}
