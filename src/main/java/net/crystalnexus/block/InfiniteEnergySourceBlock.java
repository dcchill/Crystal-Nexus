package net.crystalnexus.block;

import net.crystalnexus.block.entity.InfiniteEnergySourceBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class InfiniteEnergySourceBlock extends Block implements EntityBlock {
    public InfiniteEnergySourceBlock() {
        super(Properties.of().sound(SoundType.METAL).strength(3f).lightLevel(state -> 12));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new InfiniteEnergySourceBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != CrystalnexusModBlockEntities.INFINITE_ENERGY_SOURCE.get()) {
            return null;
        }
        return (tickLevel, pos, tickState, entity) -> ((InfiniteEnergySourceBlockEntity) entity).serverTick();
    }
}
