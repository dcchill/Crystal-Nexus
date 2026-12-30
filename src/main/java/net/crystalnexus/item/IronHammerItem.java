package net.crystalnexus.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class IronHammerItem extends Item {
    public IronHammerItem() {
        super(new Item.Properties().durability(128));
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        ItemStack remainder = stack.copyWithCount(1);
        remainder.setDamageValue(remainder.getDamageValue() + 1);
        return remainder.getDamageValue() >= remainder.getMaxDamage() ? ItemStack.EMPTY : remainder;
    }
}
