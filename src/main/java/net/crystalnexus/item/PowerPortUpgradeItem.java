package net.crystalnexus.item;

import net.crystalnexus.energy.PowerPortTier;
import net.crystalnexus.energy.RatedPowerPort;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

import java.util.List;

public final class PowerPortUpgradeItem extends Item {
    public PowerPortUpgradeItem(PowerPortTier tier) { super(new Properties()); }

    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var player = context.getPlayer();
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof RatedPowerPort)) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            if (player != null && !level.mayInteract(player, context.getClickedPos())) return InteractionResult.FAIL;
            if (player != null) player.displayClientMessage(Component.literal("Power ports already use the controller transfer rate"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Legacy upgrade · Power ports use the controller transfer rate").withColor(0x80DCFF));
    }
}
