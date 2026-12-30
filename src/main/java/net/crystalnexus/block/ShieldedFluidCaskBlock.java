package net.crystalnexus.block;

import net.crystalnexus.block.entity.ShieldedFluidCaskBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidUtil;

public final class ShieldedFluidCaskBlock extends Block implements EntityBlock {
    public ShieldedFluidCaskBlock() {
        super(Properties.of().sound(SoundType.METAL).strength(4, 30).requiresCorrectToolForDrops());
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShieldedFluidCaskBlockEntity(pos, state);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ShieldedFluidCaskBlockEntity cask)
            player.displayClientMessage(Component.literal(cask.status()), true);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getCapability(Capabilities.FluidHandler.ITEM) != null
                && (level.isClientSide() || FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection())))
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ShieldedFluidCaskBlockEntity cask ? cask.comparatorSignal() : 0;
    }
}
