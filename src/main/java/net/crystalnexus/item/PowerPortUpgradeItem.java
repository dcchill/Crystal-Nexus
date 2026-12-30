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
    private final PowerPortTier tier;
    public PowerPortUpgradeItem(PowerPortTier tier) { super(new Properties()); this.tier = tier; }

    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var player = context.getPlayer();
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof RatedPowerPort port)) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            if (player != null && !level.mayInteract(player, context.getClickedPos())) return InteractionResult.FAIL;
            boolean installed = port.upgradePowerTier(tier);
            if (installed && (player == null || !player.getAbilities().instabuild)) context.getItemInHand().shrink(1);
            if (player != null) player.displayClientMessage(Component.literal(installed ? "Power port upgraded to " + tier.rate() + " FE/t" : "Install the next power-port tier in order"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(String.format(java.util.Locale.ROOT, "%,d FE/t across all port faces", tier.rate())).withColor(0x80DCFF));
    }
}
