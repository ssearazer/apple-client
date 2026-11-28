package dev.applelauncher.client.hud.widget;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Splash/lingering potion count (PvP pots). */
public final class PotCountWidget extends ItemCountWidget {

    public PotCountWidget() {
        super("pots", "Pot Count", "POTS");
        defaultPlacement(Anchor.TOP_RIGHT, 10, 154);
    }

    @Override
    protected boolean matches(ItemStack stack) {
        return isItem(stack, Items.SPLASH_POTION) || isItem(stack, Items.LINGERING_POTION);
    }
}
