package net.crystalnexus.block.entity;

import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class InfiniteEnergySourceBlockEntity extends BlockEntity {
    private final IEnergyStorage energy = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) { return 0; }
        @Override public int extractEnergy(int amount, boolean simulate) { return Math.max(0, amount); }
        @Override public int getEnergyStored() { return Integer.MAX_VALUE; }
        @Override public int getMaxEnergyStored() { return Integer.MAX_VALUE; }
        @Override public boolean canExtract() { return true; }
        @Override public boolean canReceive() { return false; }
    };

    public InfiniteEnergySourceBlockEntity(BlockPos pos, BlockState state) {
        super(CrystalnexusModBlockEntities.INFINITE_ENERGY_SOURCE.get(), pos, state);
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public void serverTick() {
        if (level == null || level.isClientSide) return;

        for (Direction direction : Direction.values()) {
            BlockPos neighbor = worldPosition.relative(direction);
            if (!level.hasChunkAt(neighbor)) continue;

            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, neighbor, direction.getOpposite());
            if (target != null && target.canReceive()) {
                target.receiveEnergy(Integer.MAX_VALUE, false);
            }
        }
    }
}
