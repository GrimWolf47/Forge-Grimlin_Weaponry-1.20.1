package grim_zarall.grimlin_weaponry.registry.items.tools;

import grim_zarall.grimlin_weaponry.registry.core.api.GWTiers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import org.jetbrains.annotations.NotNull;

public class SanguiniteKnife extends SwordItem {
    public SanguiniteKnife() {
        super(GWTiers.SANGUINITE, 1, -2.0f, new Item.Properties()
                .defaultDurability(500)
                .rarity(Rarity.EPIC));
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack itemstack) {
        ItemStack retval = new ItemStack(this);
        retval.setDamageValue(itemstack.getDamageValue() + 1);
        if (retval.getDamageValue() >= retval.getMaxDamage()) {
            return ItemStack.EMPTY;
        }
        return retval;
    }

    @Override
    public boolean isRepairable(@NotNull ItemStack itemstack) {
        return false;
    }
}