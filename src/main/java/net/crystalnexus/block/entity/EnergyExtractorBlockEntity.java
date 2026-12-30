package net.crystalnexus.block.entity;

import net.crystalnexus.util.MachineSync;


import net.crystalnexus.config.CrystalnexusConfig;
import net.crystalnexus.energy.GeneratorEnergyStorage;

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
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.crystalnexus.world.inventory.EnergyExtractorGUIMenu;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.procedures.EnergyExtractorOnTickUpdateProcedure;

import javax.annotation.Nullable;

import java.util.stream.IntStream;

import io.netty.buffer.Unpooled;

public class EnergyExtractorBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer {
    public final MachineSync machineSync = new MachineSync(this);
	private NonNullList<ItemStack> stacks = NonNullList.withSize(3, ItemStack.EMPTY);

	public EnergyExtractorBlockEntity(BlockPos position, BlockState state) {
		super(CrystalnexusModBlockEntities.ENERGY_EXTRACTOR.get(), position, state);
	}

	public static void tick(Level level, BlockPos pos, BlockState state, EnergyExtractorBlockEntity blockEntity) {
		if (level.isClientSide())
			return;
        blockEntity.machineSync.tick();
		EnergyExtractorOnTickUpdateProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
	}

	@Override
	public void loadAdditional(CompoundTag compound, HolderLookup.Provider lookupProvider) {
		super.loadAdditional(compound, lookupProvider);
		if (!this.tryLoadLootTable(compound))
			this.stacks = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(compound, this.stacks, lookupProvider);
		if (compound.get("energyStorage") instanceof IntTag intTag)
			energyStorage.deserializeNBT(lookupProvider, intTag);
	}

	@Override
	public void saveAdditional(CompoundTag compound, HolderLookup.Provider lookupProvider) {
		super.saveAdditional(compound, lookupProvider);
		if (!this.trySaveLootTable(compound)) {
			ContainerHelper.saveAllItems(compound, this.stacks, lookupProvider);
		}
		compound.put("energyStorage", energyStorage.serializeNBT(lookupProvider));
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
		return Component.literal("energy_extractor");
	}

	@Override
	public int getMaxStackSize() {
		return 64;
	}

	@Override
	public AbstractContainerMenu createMenu(int id, Inventory inventory) {
		return new EnergyExtractorGUIMenu(id, inventory, new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(this.worldPosition));
	}

	@Override
	public Component getDisplayName() {
		return Component.literal("Chlorophyte Energy Extractor");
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
        if (index == 1 && net.crystalnexus.util.MachineUpgradeHelper.isZeroChip(stack)
                && !getItem(index).isEmpty()) return false;
		if (index == 1)
			return net.crystalnexus.util.MachineUpgradeHelper.isZeroChip(stack)
                    || stack.is(net.crystalnexus.init.CrystalnexusModItems.ACCELERATION_UPGRADE.get())
					|| stack.is(net.crystalnexus.init.CrystalnexusModItems.CARBON_ACCELERATION_UPGRADE.get());
		if (index == 2)
			return false;
		return true;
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
		return index == 2;
	}

    public net.neoforged.neoforge.items.IItemHandler automationItems(@Nullable Direction side) {
        return new net.crystalnexus.world.inventory.MachineUpgradeItemHandler(this, side, 1, Integer.MAX_VALUE) {
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (slot != 2 || amount <= 0) return ItemStack.EMPTY;
                ItemStack stored = EnergyExtractorBlockEntity.this.getItem(slot);
                int count = Math.min(amount, stored.getCount());
                if (count == 0) return ItemStack.EMPTY;
                return simulate ? stored.copyWithCount(count) : EnergyExtractorBlockEntity.this.removeItem(slot, count);
            }
        };
    }

	private final GeneratorEnergyStorage energyStorage = new GeneratorEnergyStorage(CrystalnexusConfig.MACHINES.ENERGY_EXTRACTOR.capacity(), CrystalnexusConfig.MACHINES.ENERGY_EXTRACTOR.maxExtract(), this::syncEnergy);

	private void syncEnergy() {
		machineSync.changed();
	}

	public GeneratorEnergyStorage getEnergyStorage() {
		return energyStorage;
	}
}
