package net.crystalnexus.block;

import net.crystalnexus.block.entity.DevFluidTankBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class DevFluidTankBlock extends TankBlock {
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DevFluidTankBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof DevFluidTankBlockEntity tank) {
            if (player.isShiftKeyDown()) {
                tank.clearFluid();
            }
            player.displayClientMessage(tank.status(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof DevFluidTankBlockEntity tank && !tank.tank().isEmpty() ? 15 : 0;
    }
}
