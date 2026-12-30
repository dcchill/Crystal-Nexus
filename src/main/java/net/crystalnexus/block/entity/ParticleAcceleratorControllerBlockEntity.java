package net.crystalnexus.block.entity;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.crystalnexus.world.inventory.AcceleratorGuiMenu;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.procedures.ParticleAcceleratorControllerOnTickUpdateProcedure;
import net.crystalnexus.jei_recipes.AcceleratorJeiRecipe;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.util.MachineSync;
import net.crystalnexus.util.DirectionalFluidHandler;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

import javax.annotation.Nullable;


import io.netty.buffer.Unpooled;

public class ParticleAcceleratorControllerBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer {
	private static final int[] OUTPUT_SLOTS = new int[] {1, 5, 6, 7};
	private final MachineSync sync = new MachineSync(this);
    private final FluidTank coolant = tank(stack -> stack.is(Fluids.WATER));
    private final FluidTank reagent = tank(stack -> level == null || level.getRecipeManager()
        .getAllRecipesFor(AcceleratorJeiRecipe.Type.INSTANCE).stream().anyMatch(holder -> holder.value().beam().reagent()
            .filter(required -> FluidStack.isSameFluidSameComponents(required, stack)).isPresent()));
    private final FluidTank hotCoolant = tank(stack -> stack.is(CrystalnexusModFluids.HOT_COOLANT.get()));
    private final IFluidHandler fluidHandler = new BeamFluidHandler();
    private final IFluidHandler fluidInput = DirectionalFluidHandler.input(fluidHandler);
    private final IFluidHandler fluidOutput = DirectionalFluidHandler.output(hotCoolant);
    private final IFluidHandler reagentReturn = DirectionalFluidHandler.output(reagent);
    private final IItemHandler automation = new InvWrapper(this) {
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (!isOutputSlot(slot) || amount <= 0) return ItemStack.EMPTY;
            ItemStack current = getItem(slot);
            int moved = Math.min(amount, current.getCount());
            if (moved <= 0) return ItemStack.EMPTY;
            return simulate ? current.copyWithCount(moved) : removeItem(slot, moved);
        }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || !canPlaceItem(slot, stack)) return stack;
            return net.crystalnexus.util.MachineItemStorage.insert(ParticleAcceleratorControllerBlockEntity.this, slot, stack, simulate);
        }
    };

    private FluidTank tank(java.util.function.Predicate<FluidStack> accepts) {
        return new FluidTank(AcceleratorJeiRecipe.TANK_CAPACITY, accepts) {
            @Override protected void onContentsChanged() { sync.dataChanged(); }
        };
    }

    public IItemHandler automationItems() { return automation; }
    public FluidTank coolant() { return coolant; }
    public FluidTank reagent() { return reagent; }
    public FluidTank hotCoolant() { return hotCoolant; }
    public void beamChanged() { sync.dataChanged(); }

    public IFluidHandler automationFluids(@Nullable Direction side) {
        if (side == null) return fluidHandler;
        Direction facing = getBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        if (side == facing.getCounterClockWise()) return fluidOutput;
        if (side == facing.getClockWise()) return reagentReturn;
        return fluidInput;
    }

    private final class BeamFluidHandler implements IFluidHandler {
        private FluidTank tank(int index) { return switch (index) { case 0 -> coolant; case 1 -> reagent; case 2 -> hotCoolant; default -> null; }; }
        @Override public int getTanks() { return 3; }
        @Override public FluidStack getFluidInTank(int index) { FluidTank tank = tank(index); return tank == null ? FluidStack.EMPTY : tank.getFluid().copy(); }
        @Override public int getTankCapacity(int index) { return tank(index) == null ? 0 : AcceleratorJeiRecipe.TANK_CAPACITY; }
        @Override public boolean isFluidValid(int index, FluidStack stack) { return index >= 0 && index < 2 && tank(index).isFluidValid(stack); }
        @Override public int fill(FluidStack stack, FluidAction action) { return stack.is(Fluids.WATER) ? coolant.fill(stack, action) : reagent.fill(stack, action); }
        @Override public FluidStack drain(FluidStack stack, FluidAction action) { return hotCoolant.drain(stack, action); }
        @Override public FluidStack drain(int amount, FluidAction action) { return hotCoolant.drain(amount, action); }
    }
	private NonNullList<ItemStack> stacks = NonNullList.withSize(8, ItemStack.EMPTY);

	public ParticleAcceleratorControllerBlockEntity(BlockPos position, BlockState state) {
		super(CrystalnexusModBlockEntities.PARTICLE_ACCELERATOR_CONTROLLER.get(), position, state);
	}

	public static void tick(Level level, BlockPos pos, BlockState state, ParticleAcceleratorControllerBlockEntity blockEntity) {
		if (level.isClientSide())
			return;
		blockEntity.returnLegacyUpgrades();
        blockEntity.sync.tick();
		ParticleAcceleratorControllerOnTickUpdateProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
	}

	@Override
	public void loadAdditional(CompoundTag compound, HolderLookup.Provider lookupProvider) {
		super.loadAdditional(compound, lookupProvider);
		if (!this.tryLoadLootTable(compound))
			// Read the retired slots too, so existing upgrades can be returned to the world.
			this.stacks = NonNullList.withSize(12, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(compound, this.stacks, lookupProvider);
        coolant.readFromNBT(lookupProvider, compound.getCompound("beamCoolant"));
        reagent.readFromNBT(lookupProvider, compound.getCompound("beamReagent"));
        hotCoolant.readFromNBT(lookupProvider, compound.getCompound("beamHotCoolant"));
	}

	@Override
	public void saveAdditional(CompoundTag compound, HolderLookup.Provider lookupProvider) {
		super.saveAdditional(compound, lookupProvider);
		if (!this.trySaveLootTable(compound)) {
            ContainerHelper.saveAllItems(compound, this.stacks, lookupProvider);
        }
        compound.put("beamCoolant", coolant.writeToNBT(lookupProvider, new CompoundTag()));
        compound.put("beamReagent", reagent.writeToNBT(lookupProvider, new CompoundTag()));
        compound.put("beamHotCoolant", hotCoolant.writeToNBT(lookupProvider, new CompoundTag()));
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
		return 8;
	}

	@Override
	public void onLoad() {
		super.onLoad();
		returnLegacyUpgrades();
	}

	private void returnLegacyUpgrades() {
		if (level == null || level.isClientSide() || stacks.size() <= 8) return;
		for (int slot = 8; slot < stacks.size(); slot++) {
			net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + 0.5,
				worldPosition.getY() + 1, worldPosition.getZ() + 0.5, stacks.get(slot));
		}
		NonNullList<ItemStack> retained = NonNullList.withSize(8, ItemStack.EMPTY);
		for (int slot = 0; slot < 8; slot++) retained.set(slot, stacks.get(slot));
		stacks = retained;
		setChanged();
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
		return Component.literal("particle_accelerator_controller");
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inventory) {
		return new AcceleratorGuiMenu(id, inventory, new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(this.worldPosition));
	}

	@Override
	public Component getDisplayName() {
		return Component.literal("Particle Accelerator Controller");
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
		return index >= 0 && index < getContainerSize() && !isOutputSlot(index);
	}

	@Override
	public int[] getSlotsForFace(Direction side) {
		return new int[] {0, 1, 2, 3, 4, 5, 6, 7};
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack itemstack, @Nullable Direction direction) {
		return !isOutputSlot(index) && this.canPlaceItem(index, itemstack);
	}

	@Override
	public boolean canTakeItemThroughFace(int index, ItemStack itemstack, Direction direction) {
		return isOutputSlot(index);
	}

	private static boolean isOutputSlot(int index) {
		for (int slot : OUTPUT_SLOTS) if (slot == index) return true;
		return false;
	}
}
