package net.crystalnexus.world.inventory;

import net.crystalnexus.block.entity.IndustrialPlantBlockEntity;
import net.crystalnexus.init.CrystalnexusModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;

public final class IndustrialPlantMenu extends AbstractContainerMenu {
    private final IndustrialPlantBlockEntity plant;
    private final ContainerLevelAccess access;

    public IndustrialPlantMenu(int id, Inventory inventory, FriendlyByteBuf data) {
        this(id, inventory, inventory.player.level().getBlockEntity(data.readBlockPos()) instanceof IndustrialPlantBlockEntity controller
            ? controller : null);
    }

    public IndustrialPlantMenu(int id, Inventory inventory, IndustrialPlantBlockEntity plant) {
        super(CrystalnexusModMenus.INDUSTRIAL_PLANT.get(), id);
        this.plant = plant;
        access = ContainerLevelAccess.create(inventory.player.level(), plant == null ? BlockPos.ZERO : plant.getBlockPos());
        if (plant != null && plant.kind().itemOutputs() > 0) {
            for (int i = 0; i < plant.products().getSlots(); i++)
                addSlot(new SlotItemHandler(plant.products(), i, 174 + i * 18, 112));
            for (int row = 0; row < 3; row++)
                for (int col = 0; col < 9; col++)
                    addSlot(new Slot(inventory, col + (row + 1) * 9, 66 + col * 18, 166 + row * 18));
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 66 + col * 18, 224));
        }
    }

    public IndustrialPlantBlockEntity plant() { return plant; }
    @Override public boolean stillValid(Player player) {
        return plant != null && !plant.isRemoved() && stillValid(access, player, plant.getBlockState().getBlock());
    }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (plant == null || index < 0 || index >= slots.size() || index >= plant.products().getSlots()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack original = slot.getItem().copy();
        ItemStack remaining = original.copy();
        if (!moveItemStackTo(remaining, plant.products().getSlots(), slots.size(), true)) return ItemStack.EMPTY;
        plant.products().extractItem(index, original.getCount() - remaining.getCount(), false);
        slot.onTake(player, original);
        return original;
    }
}
