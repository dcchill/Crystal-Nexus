package net.crystalnexus.block;

import net.crystalnexus.block.entity.ReactorSafetyControllerBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.init.CrystalnexusModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class ReactorSafetyControllerBlock extends Block implements EntityBlock {
    public ReactorSafetyControllerBlock() {
        super(Properties.of().sound(SoundType.METAL).strength(4, 12).requiresCorrectToolForDrops()
            .isRedstoneConductor((state, level, pos) -> false));
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new ReactorSafetyControllerBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != CrystalnexusModBlockEntities.REACTOR_SAFETY_CONTROLLER.get()) return null;
        return (world, pos, block, entity) -> ((ReactorSafetyControllerBlockEntity) entity).serverTick();
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ReactorSafetyControllerBlockEntity safety) {
            if (player.isShiftKeyDown()) player.displayClientMessage(Component.literal(safety.adjustOrReset()), true);
            else player.displayClientMessage(Component.literal(safety.status()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.PAPER)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ReactorSafetyControllerBlockEntity safety) {
            if (safety.claimSafetyReport()) {
                stack.consume(1, player);
                ItemStack report = new ItemStack(CrystalnexusModItems.NUCLEAR_SAFETY_REPORT.get());
                if (!player.addItem(report)) player.drop(report, false);
                player.displayClientMessage(Component.literal("Nuclear safety test report recorded"), true);
            } else player.displayClientMessage(Component.literal(safety.status()), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }
    @Override protected boolean isSignalSource(BlockState state) { return true; }
    @Override protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction face) {
        // The underside is the external emergency-stop input, not an alarm output.
        return face != Direction.UP && level.getBlockEntity(pos) instanceof ReactorSafetyControllerBlockEntity safety && safety.alarm() ? 15 : 0;
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ReactorSafetyControllerBlockEntity safety ? safety.reserveSignal() : 0;
    }
    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (state.getBlock() != replacement.getBlock() && !level.isClientSide()) level.updateNeighborsAt(pos, this);
        super.onRemove(state, level, pos, replacement, moving);
    }
}
