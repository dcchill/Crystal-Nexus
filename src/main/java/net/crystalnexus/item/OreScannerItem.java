package net.crystalnexus.item;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.network.chat.Component;
import net.crystalnexus.block.entity.RegionalDepositBlockEntity;

import net.crystalnexus.procedures.OreScannerRightclickedProcedure;

public class OreScannerItem extends Item {

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) { return ToolEnergy.barWidth(stack); }

    @Override
    public int getBarColor(ItemStack stack) { return 0x00FF00; }
	public OreScannerItem() {
		super(new Item.Properties().stacksTo(1));
	}

	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		return slotChanged || oldStack.getItem() != newStack.getItem();
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player entity, InteractionHand hand) {
		InteractionResultHolder<ItemStack> ar = super.use(world, entity, hand);
		OreScannerRightclickedProcedure.execute(world, entity, entity.getItemInHand(hand));
		return ar;
	}

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown()
                || !(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof RegionalDepositBlockEntity deposit))
            return InteractionResult.PASS;
        if (!context.getLevel().isClientSide()) {
            if (ToolEnergy.consume(player, context.getItemInHand(), 256, false))
                player.displayClientMessage(Component.literal(deposit.survey()), true);
            else player.displayClientMessage(Component.literal("Survey requires 256 FE"), true);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }
}
