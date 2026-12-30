package net.crystalnexus.block.entity;

import java.util.Locale;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** A local, non-networked shielded liquid inventory with portable contents. */
public final class ShieldedFluidCaskBlockEntity extends BlockEntity {
    public static final int CAPACITY = 64_000;
    public static final double TRANSMISSION = .0001;
    private final FluidTank tank = new FluidTank(CAPACITY) {
        @Override protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
    };

    public ShieldedFluidCaskBlockEntity(BlockPos pos, BlockState state) {
        super(CrystalnexusModBlockEntities.SHIELDED_FLUID_CASK.get(), pos, state);
    }
    public FluidTank tank() { return tank; }
    public int comparatorSignal() { return tank.isEmpty() ? 0 : 1 + 14 * tank.getFluidAmount() / CAPACITY; }
    public String status() {
        return String.format(Locale.ROOT, "%s · %,d / %,d mB · shielded",
            tank.isEmpty() ? "Empty" : tank.getFluid().getHoverName().getString(), tank.getFluidAmount(), CAPACITY);
    }
    public void savePortableState(CompoundTag tag, HolderLookup.Provider registries) {
        if (!tank.isEmpty()) tag.put("shieldedFluid", tank.getFluid().save(registries));
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        var fluid = net.neoforged.neoforge.fluids.FluidStack.parseOptional(registries, tag.getCompound("shieldedFluid"));
        tank.setFluid(fluid.copyWithAmount(Math.min(fluid.getAmount(), CAPACITY)));
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        savePortableState(tag, registries);
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveWithFullMetadata(registries); }
}
