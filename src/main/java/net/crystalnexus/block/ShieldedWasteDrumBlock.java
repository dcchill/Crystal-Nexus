package net.crystalnexus.block;

import net.crystalnexus.block.entity.ShieldedWasteDrumBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class ShieldedWasteDrumBlock extends Block implements EntityBlock {
    public ShieldedWasteDrumBlock() {
        super(Properties.of().sound(SoundType.METAL).strength(4, 30).requiresCorrectToolForDrops());
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShieldedWasteDrumBlockEntity(pos, state);
    }

    @Override public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof MenuProvider menu) player.openMenu(menu);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock()) && level.getBlockEntity(pos) instanceof ShieldedWasteDrumBlockEntity drum) {
            Containers.dropContents(level, pos, drum);
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, replacement, moving);
    }

    @Override public boolean hasAnalogOutputSignal(BlockState state) { return true; }
    @Override public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ShieldedWasteDrumBlockEntity drum
            ? AbstractContainerMenu.getRedstoneSignalFromContainer(drum) : 0;
    }
}
