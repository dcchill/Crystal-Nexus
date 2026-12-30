package net.crystalnexus.block.entity;

import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class DevFluidTankBlockEntity extends BlockEntity {
    private final FluidTank tank = new FluidTank(Integer.MAX_VALUE) {
        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || !isEmpty() || !isFluidValid(resource)) return 0;
            if (action.execute()) {
                setFluid(resource.copyWithAmount(getCapacity()));
                onContentsChanged();
            }
            return resource.getAmount();
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || !FluidStack.isSameFluidSameComponents(resource, getFluid())) {
                return FluidStack.EMPTY;
            }
            return drain(resource.getAmount(), action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return maxDrain <= 0 || isEmpty() ? FluidStack.EMPTY : getFluid().copyWithAmount(maxDrain);
        }

        @Override
        protected void onContentsChanged() {
            sync();
        }
    };

    public DevFluidTankBlockEntity(BlockPos pos, BlockState state) {
        super(CrystalnexusModBlockEntities.DEV_FLUID_TANK.get(), pos, state);
    }

    public FluidTank tank() { return tank; }

    public void clearFluid() {
        tank.setFluid(FluidStack.EMPTY);
        sync();
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    public Component status() {
        return tank.isEmpty()
                ? Component.translatable("block.crystalnexus.dev_fluid_tank.empty")
                : Component.translatable("block.crystalnexus.dev_fluid_tank.contents", tank.getFluid().getHoverName());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        tag.put("Tank", tank.writeToNBT(lookup, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        tank.readFromNBT(lookup, tag.getCompound("Tank"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        return saveWithFullMetadata(lookup);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
