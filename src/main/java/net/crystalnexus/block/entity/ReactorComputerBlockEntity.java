package net.crystalnexus.block.entity;

import net.crystalnexus.util.MachineSync;


import net.crystalnexus.config.CrystalnexusConfig;
import net.crystalnexus.reactor.ReactorLayout;
import net.crystalnexus.reactor.ReactorGraphHistory;
import net.crystalnexus.reactor.ReactorBalance;
import net.crystalnexus.reactor.ReactorSimulation;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.crystalnexus.reactor.ReactorLayoutInvalidation;
import net.crystalnexus.multiblock.MultiblockPortTarget;
import net.crystalnexus.procedures.CenteredMultiblockValidator;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.crystalnexus.energy.GeneratorEnergyStorage;

import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.procedures.ReactorComputerOnTickUpdateProcedure;
import net.crystalnexus.init.CrystalnexusModItems;

import javax.annotation.Nullable;

import java.util.stream.IntStream;

public class ReactorComputerBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer, MultiblockPortTarget {
    public final MachineSync machineSync = new MachineSync(this);
	private NonNullList<ItemStack> stacks = NonNullList.withSize(3, ItemStack.EMPTY);
	private ReactorLayout cachedLayout = ReactorLayout.invalid("Offline");
	private int layoutCheckDelay = 0;
	private int masterControlRodInsertion;
	private long extractedEnergy;
	private final ReactorGraphHistory graphHistory = new ReactorGraphHistory();
	private final ReactorSimulation.Scratch simulationScratch = new ReactorSimulation.Scratch();

	public ReactorComputerBlockEntity(BlockPos position, BlockState state) {
		super(CrystalnexusModBlockEntities.REACTOR_COMPUTER.get(), position, state);
	}

	public static void tick(Level level, BlockPos pos, BlockState state, ReactorComputerBlockEntity blockEntity) {
		if (level.isClientSide())
			return;
        blockEntity.machineSync.tick();
		ReactorComputerOnTickUpdateProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
		var data = blockEntity.getPersistentData();
		boolean valid = data.getBoolean("canOpenInventory") && data.getInt("multiblockRadius") > 0 && blockEntity.cachedLayout.valid;
		blockEntity.graphHistory.tick(valid ? data.getDouble("heatGenerated") : 0, valid ? data.getDouble("maxCooling") : 0,
				Math.max(ReactorBalance.AMBIENT_TEMPERATURE, data.getDouble("heat")), data.getDouble("lastFEOutput"), data.getDouble("maxFEt"));
	}

	public ReactorGraphHistory graphHistory() { return graphHistory; }
	public ReactorSimulation.Scratch simulationScratch() { return simulationScratch; }

	@Override
	public void loadAdditional(CompoundTag compound, HolderLookup.Provider lookupProvider) {
		super.loadAdditional(compound, lookupProvider);
		extractedEnergy = 0;
		if (!this.tryLoadLootTable(compound))
			this.stacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(compound, this.stacks, lookupProvider);
		if (compound.get("energyStorage") instanceof IntTag intTag)
			energyStorage.deserializeNBT(lookupProvider, intTag);
		if (compound.get("fluidTank") instanceof CompoundTag compoundTag)
			fluidTank.readFromNBT(lookupProvider, compoundTag);
		masterControlRodInsertion = net.minecraft.util.Mth.clamp(compound.getInt("masterControlRodInsertion"), 0, 100);
		if (compound.get("hotCoolant") instanceof CompoundTag hot) hotCoolant.readFromNBT(lookupProvider, hot);
		if (compound.get("neutronFlux") instanceof CompoundTag flux) neutronFlux.readFromNBT(lookupProvider, flux);
	}

	@Override
	public void saveAdditional(CompoundTag compound, HolderLookup.Provider lookupProvider) {
		super.saveAdditional(compound, lookupProvider);
		if (!this.trySaveLootTable(compound)) {
			ContainerHelper.saveAllItems(compound, this.stacks, lookupProvider);
		}
		compound.put("energyStorage", energyStorage.serializeNBT(lookupProvider));
		compound.put("fluidTank", fluidTank.writeToNBT(lookupProvider, new CompoundTag()));
		compound.putInt("masterControlRodInsertion", masterControlRodInsertion);
		compound.put("hotCoolant", hotCoolant.writeToNBT(lookupProvider, new CompoundTag()));
		compound.put("neutronFlux", neutronFlux.writeToNBT(lookupProvider, new CompoundTag()));
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider lookupProvider) {
		return this.saveWithFullMetadata(lookupProvider);
	}

	@Override
	public int getContainerSize() {
		return stacks.size();
	}

	@Override
	public boolean isEmpty() {
		for (ItemStack itemstack : this.stacks)
			if (!itemstack.isEmpty())
				return false;
		return true;
	}

	@Override
	public Component getDefaultName() {
		return Component.literal("reactor_computer");
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inventory) {
		return ChestMenu.threeRows(id, inventory);
	}

	@Override
	public Component getDisplayName() {
		return Component.literal("Reactor Computer");
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.stacks;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> stacks) {
		this.stacks = stacks;
	}

	@Override
	public boolean canPlaceItem(int index, ItemStack stack) {
		return index == 1 && (stack.is(CrystalnexusModItems.REACTOR_UPGRADE.get())
				|| stack.is(CrystalnexusModItems.REACTOR_UPGRADE_PERMAFROST.get()));
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return IntStream.range(0, this.getContainerSize()).toArray();
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemstack, @Nullable Direction direction) {
		return this.canPlaceItem(index, itemstack);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack itemstack, Direction direction) {
		return true;
	}

	private final GeneratorEnergyStorage energyStorage = new GeneratorEnergyStorage(CrystalnexusConfig.MACHINES.REACTOR_COMPUTER.capacity(), CrystalnexusConfig.MACHINES.REACTOR_COMPUTER.maxExtract(), this::syncEnergy) {
		@Override
		public int extractEnergy(int amount, boolean simulate) {
			int extracted = super.extractEnergy(amount, simulate);
			if (!simulate && extracted > 0) extractedEnergy += extracted;
			return extracted;
		}
	};

	public long consumeExtractedEnergy() {
		long extracted = extractedEnergy;
		extractedEnergy = 0;
		return extracted;
	}

	private void syncEnergy() {
		machineSync.dataChanged();
	}

	public GeneratorEnergyStorage getEnergyStorage() {
		return energyStorage;
	}

	private final FluidTank fluidTank = new FluidTank(64000, fs -> fs.is(Fluids.WATER)
			|| fs.is(Fluids.FLOWING_WATER) || fs.is(CrystalnexusModFluids.NITROGEN.get())) {
		@Override
		protected void onContentsChanged() {
			super.onContentsChanged();
			machineSync.dataChanged();
		}
	};

	private final FluidTank hotCoolant = new FluidTank(64000, stack -> stack.is(CrystalnexusModFluids.HOT_COOLANT.get())) {
        @Override protected void onContentsChanged() { machineSync.dataChanged(); }
    };
    private final FluidTank neutronFlux = new FluidTank(16000, stack -> stack.is(CrystalnexusModFluids.NEUTRON_FLUX.get())) {
        @Override protected void onContentsChanged() { machineSync.dataChanged(); }
    };

    public int hotCoolantAmount() { return hotCoolant.getFluidAmount(); }
    public int neutronFluxAmount() { return neutronFlux.getFluidAmount(); }

    public int availableCoolant() {
        int available = fluidTank.getFluidAmount();
        if (!cachedLayout.hotCoolantOutputs().isEmpty() && !fluidTank.getFluid().is(CrystalnexusModFluids.NITROGEN.get()))
            available = Math.min(available, hotCoolant.getSpace());
        return available;
    }

    public int consumeCoolant(int requested) {
        boolean recoverHeat = !cachedLayout.hotCoolantOutputs().isEmpty()
            && !fluidTank.getFluid().is(CrystalnexusModFluids.NITROGEN.get());
        int consumed = fluidTank.drain(Math.min(requested, availableCoolant()), IFluidHandler.FluidAction.EXECUTE).getAmount();
        if (recoverHeat && consumed > 0)
            hotCoolant.fill(new FluidStack(CrystalnexusModFluids.HOT_COOLANT.get(), consumed), IFluidHandler.FluidAction.EXECUTE);
        return consumed;
    }

    public int divertPowerToIrradiation(int fe, double activeRods) {
        if (cachedLayout.fluxOutputs().isEmpty()) return fe;
        int amount = Math.min(Math.min(fe / ReactorBalance.IRRADIATION_FE_PER_MB, neutronFlux.getSpace()), (int) Math.ceil(activeRods));
        if (amount <= 0) return fe;
        int made = neutronFlux.fill(new FluidStack(CrystalnexusModFluids.NEUTRON_FLUX.get(), amount), IFluidHandler.FluidAction.EXECUTE);
        return fe - made * ReactorBalance.IRRADIATION_FE_PER_MB;
    }

    @Override public IFluidHandler multiblockFluidOutput(BlockPos port) {
        if (!cachedLayout.valid || !getPersistentData().getBoolean("canOpenInventory")) return null;
        if (cachedLayout.fluxOutputs().contains(port)) return neutronFlux;
        if (cachedLayout.hotCoolantOutputs().contains(port)) return hotCoolant;
        return null;
    }

    public boolean isScrammed() { return getPersistentData().getBoolean("scrammed"); }

    public void scram() {
        var data = getPersistentData();
        data.putBoolean("scrammed", true);
        data.putDouble("maxFEt", 0);
        data.putDouble("lastFEt", 0);
        setAllControlRodInsertion(100);
        machineSync.dataChanged();
    }

    public boolean resetScram() {
        var data = getPersistentData();
        if (!isScrammed() || !cachedLayout.valid || !data.getBoolean("canOpenInventory")
                || data.getDouble("heat") > ReactorBalance.RESET_TEMPERATURE) return false;
        for (ReactorLayout.FuelRod rod : cachedLayout.fuelRods()) {
            if (!(level.getBlockEntity(rod.controlRodPos()) instanceof ReactorControlRodBlockEntity control)
                    || control.getInsertion() != 100) return false;
        }
        data.putBoolean("scrammed", false);
        data.putInt("overheatTicks", 0);
        machineSync.dataChanged();
        return true;
    }

    public FluidTank getFluidTank() {
		return fluidTank;
	}

	@Override public boolean acceptsMultiblockPort(BlockPos pos) { return CenteredMultiblockValidator.acceptsPort(this, pos); }
	@Override public FluidTank multiblockFluidInput() { return fluidTank; }
	@Override public GeneratorEnergyStorage multiblockEnergyOutput() { return energyStorage; }
	public int masterControlRodInsertion() {
		if (level == null || cachedLayout.fuelRods().isEmpty()) return masterControlRodInsertion;
		int total = 0, count = 0;
		for (ReactorLayout.FuelRod rod : cachedLayout.fuelRods())
			if (level.getBlockEntity(rod.controlRodPos()) instanceof ReactorControlRodBlockEntity control) {
				total += control.getInsertion();
				count++;
			}
		return count == 0 ? masterControlRodInsertion : Math.round(total / (float) count);
	}
	public void setAllControlRodInsertion(int insertion) {
		masterControlRodInsertion = isScrammed() ? 100 : net.minecraft.util.Mth.clamp(insertion, 0, 100);
		setChanged();
		if (level == null) return;
		for (ReactorLayout.FuelRod rod : cachedLayout.fuelRods())
			if (level.getBlockEntity(rod.controlRodPos()) instanceof ReactorControlRodBlockEntity control)
				control.setInsertion(masterControlRodInsertion);
	}
	public void pushEnergyOutputs() {
		if (level == null || !cachedLayout.valid || !getPersistentData().getBoolean("canOpenInventory")) return;
		for (BlockPos pos : cachedLayout.energyOutputs())
			if (level.getBlockEntity(pos) instanceof MachineEnergyOutputBlockEntity output) output.pushEnergy();
	}

	public void pullFuelInputs() {
		if (level == null || !getPersistentData().getBoolean("canOpenInventory")) return;
		ReactorLayout layout = getCachedLayout();
		if (!layout.valid) return;
		for (BlockPos pos : layout.itemInputs()) {
			if (!(level.getBlockEntity(pos) instanceof MultiblockItemInputBlockEntity input)) continue;
			for (int slot = 0; slot < input.getContainerSize(); slot++) {
				ItemStack offered = input.getItem(slot);
				if (!ReactorSimulation.isFuel(offered)) continue;
				for (ReactorLayout.FuelRod rod : layout.fuelRods()) {
					if (!(level.getBlockEntity(rod.pos()) instanceof ReactorCoreBlockEntity core)) continue;
					for (int cell = 0; cell < 3; cell++) {
						if (offered.isEmpty()) break;
						if (core.getItem(cell).isEmpty()) core.setItem(cell, input.removeItem(slot, 1));
					}
					if (offered.isEmpty()) break;
				}
			}
		}
	}

	public void pushSpentCells() {
		if (level == null || !getPersistentData().getBoolean("canOpenInventory") || !cachedLayout.valid) return;
		ItemStack waste = getItem(2);
		if (!waste.isEmpty()) {
			for (BlockPos pos : cachedLayout.wasteOutputs()) {
				if (level.getBlockEntity(pos) instanceof ReactorWasteOutputBlockEntity output
						&& output.insert(waste.copyWithCount(1), true)) {
					output.insert(waste.copyWithCount(1), false);
					waste.shrink(1);
					setChanged();
					break;
				}
			}
		}
		java.util.List<MultiblockItemOutputBlockEntity> outputs = new java.util.ArrayList<>();
		for (BlockPos pos : cachedLayout.itemOutputs())
			if (level.getBlockEntity(pos) instanceof MultiblockItemOutputBlockEntity output) outputs.add(output);
		if (outputs.isEmpty()) return;
		for (ReactorLayout.FuelRod rod : cachedLayout.fuelRods()) {
			if (!(level.getBlockEntity(rod.pos()) instanceof ReactorCoreBlockEntity core)) continue;
			for (int slot = 0; slot < 3; slot++) {
				ItemStack spent = core.getItem(slot);
				if (!spent.is(CrystalnexusModItems.SPENT_REACTOR_CELL.get())) continue;
				for (MultiblockItemOutputBlockEntity output : outputs) {
					if (output.insert(spent, true)) {
						output.insert(spent, false);
						core.setItem(slot, ItemStack.EMPTY);
						break;
					}
				}
			}
		}
	}

	public ReactorLayout getCachedLayout() {
		return cachedLayout;
	}

	public void updateLayoutCache(ReactorLayout layout) {
		this.cachedLayout = layout;
		if (level instanceof net.minecraft.server.level.ServerLevel serverLevel)
			ReactorLayoutInvalidation.register(serverLevel, worldPosition, layout);
		setChanged();
	}

	public void invalidateLayout() {
		layoutCheckDelay = 0;
	}

	public boolean shouldRecheckLayout(int interval) {
		if (layoutCheckDelay-- <= 0) {
			layoutCheckDelay = interval;
			return true;
		}
		return false;
	}

	@Override
	public void setRemoved() {
		if (level instanceof net.minecraft.server.level.ServerLevel serverLevel)
			ReactorLayoutInvalidation.unregister(serverLevel, worldPosition);
		super.setRemoved();
	}

    private net.neoforged.neoforge.fluids.capability.IFluidHandler automationFluidHandler;
    public net.neoforged.neoforge.fluids.capability.IFluidHandler getAutomationFluidHandler() {
        if (automationFluidHandler == null) automationFluidHandler = net.crystalnexus.util.DirectionalFluidHandler.input(getFluidTank());
        return automationFluidHandler;
    }
}
