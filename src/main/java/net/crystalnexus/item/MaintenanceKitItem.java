package net.crystalnexus.item;

import net.crystalnexus.util.MachineMaintenance;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

import java.util.List;

public final class MaintenanceKitItem extends Item {
    public MaintenanceKitItem() { super(new Properties()); }

    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var player = context.getPlayer();
        var machine = level.getBlockEntity(context.getClickedPos());
        if (!MachineMaintenance.supports(machine)) return InteractionResult.PASS;
        if (!level.isClientSide()) {
            if (player != null && !level.mayInteract(player, context.getClickedPos())) return InteractionResult.FAIL;
            boolean serviced = MachineMaintenance.service(machine);
            if (serviced && (player == null || !player.getAbilities().instabuild)) context.getItemInHand().shrink(1);
            if (player != null) player.displayClientMessage(Component.literal(serviced ? "Machine serviced · condition 100%" : "Machine is already serviced"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Restores industrial machine condition").withColor(0x85E0A3));
    }
}
