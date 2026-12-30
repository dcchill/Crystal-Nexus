package net.crystalnexus.block;

import net.crystalnexus.block.entity.RadiationMonitorBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class RadiationMonitorBlock extends Block implements EntityBlock {
    public RadiationMonitorBlock() {
        super(Properties.of().sound(SoundType.METAL).strength(3, 8).requiresCorrectToolForDrops()
            .isRedstoneConductor((state, level, pos) -> false));
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RadiationMonitorBlockEntity(pos, state);
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != CrystalnexusModBlockEntities.RADIATION_MONITOR.get()) return null;
        return (world, pos, block, entity) -> ((RadiationMonitorBlockEntity) entity).serverTick();
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof RadiationMonitorBlockEntity monitor) {
            if (player.isShiftKeyDown()) monitor.cycleThreshold();
            player.displayClientMessage(Component.literal(monitor.status()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
    @Override protected boolean isSignalSource(BlockState state) { return true; }
    @Override protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return level.getBlockEntity(pos) instanceof RadiationMonitorBlockEntity monitor && monitor.alarm() ? 15 : 0;
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof RadiationMonitorBlockEntity monitor ? monitor.analogSignal() : 0;
    }
    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (state.getBlock() != replacement.getBlock() && !level.isClientSide()) level.updateNeighborsAt(pos, this);
        super.onRemove(state, level, pos, replacement, moving);
    }
}
