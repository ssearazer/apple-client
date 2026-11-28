package dev.applelauncher.client.hud.widget;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Totem of Undying count. */
public final class TotemCountWidget extends ItemCountWidget {

    public TotemCountWidget() {
        super("totems", "Totem Count", "TOTEMS");
        defaultPlacement(Anchor.TOP_RIGHT, 10, 178);
    }

    @Override
    protected boolean matches(ItemStack stack) {
        return isItem(stack, Items.TOTEM_OF_UNDYING);
    }
}
