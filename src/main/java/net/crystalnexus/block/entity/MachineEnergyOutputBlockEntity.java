package net.crystalnexus.block.entity;

import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.multiblock.MultiblockPortTarget;
import net.crystalnexus.energy.PowerPortTier;
import net.crystalnexus.energy.RatedPowerPort;
import net.crystalnexus.energy.TickTransferBudget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

import javax.annotation.Nullable;

public final class MachineEnergyOutputBlockEntity extends BlockEntity implements RatedPowerPort {
    private PowerPortTier powerTier = PowerPortTier.STANDARD;
    private final TickTransferBudget transfer = new TickTransferBudget();

    @Override public PowerPortTier powerTier() { return powerTier; }
    @Override public boolean upgradePowerTier(PowerPortTier tier) {
        if (tier.ordinal() != powerTier.ordinal() + 1) return false;
        powerTier = tier;
        sync();
        return true;
    }

    private final IEnergyStorage energy = new IEnergyStorage() {
		@Override public int receiveEnergy(int amount, boolean simulate) { return 0; }
		@Override public int extractEnergy(int amount, boolean simulate) {
            IEnergyStorage target = target();
            if (target == null || level == null || level.isClientSide()) return 0;
            int requested = Math.min(Math.max(0, amount), transfer.remaining(level.getGameTime(), powerTier.rate()));
            int moved = target.extractEnergy(requested, simulate);
            if (!simulate && moved > 0) transfer.spend(level.getGameTime(), moved);
            return moved;
		}
		@Override public int getEnergyStored() { IEnergyStorage target = target(); return target == null ? 0 : target.getEnergyStored(); }
		@Override public int getMaxEnergyStored() { IEnergyStorage target = target(); return target == null ? 0 : target.getMaxEnergyStored(); }
		@Override public boolean canExtract() { IEnergyStorage target = target(); return target != null && target.canExtract(); }
		@Override public boolean canReceive() { return false; }
	};
	@Nullable private BlockPos controller;

	public MachineEnergyOutputBlockEntity(BlockPos pos, BlockState state) {
		super(CrystalnexusModBlockEntities.MACHINE_ENERGY_OUTPUT.get(), pos, state);
	}

	public IEnergyStorage getEnergyStorage() { return energy; }
	public void bindController(BlockPos pos) { if (!pos.equals(controller)) { controller = pos.immutable(); sync(); } }
	public void unbindController(BlockPos pos) { if (pos.equals(controller)) { controller = null; sync(); } }
	public boolean isBoundTo(BlockPos pos) { return pos.equals(controller); }
	@Nullable public BlockPos controllerPos() { return controller; }
	@Nullable private IEnergyStorage target() {
		if (level == null || controller == null || !level.hasChunkAt(controller)
			|| !(level.getBlockEntity(controller) instanceof MultiblockPortTarget target)
			|| !target.acceptsMultiblockPort(worldPosition)) return null;
		return target.multiblockEnergyOutput();
	}

	public void pushEnergy() {
		if (level == null || level.isClientSide || energy.getEnergyStored() == 0) return;
		for (Direction direction : Direction.values()) {
			IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK,
				worldPosition.relative(direction), direction.getOpposite());
			if (target == null || !target.canReceive()) continue;
			int offered = energy.extractEnergy(Integer.MAX_VALUE, true);
			int accepted = target.receiveEnergy(offered, true);
			if (accepted > 0) target.receiveEnergy(energy.extractEnergy(accepted, false), false);
			if (energy.getEnergyStored() == 0) break;
		}
	}

	@Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
        controller = tag.contains("controller", Tag.TAG_LONG) ? BlockPos.of(tag.getLong("controller")) : null;
        powerTier = PowerPortTier.read(tag.getString(RatedPowerPort.TIER_TAG));
	}
	@Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
        if (controller != null) tag.putLong("controller", controller.asLong());
        tag.putString(RatedPowerPort.TIER_TAG, powerTier.name());
	}
	private void sync() {
		setChanged();
		if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
	}
	@Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
	@Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveWithFullMetadata(registries); }
}
