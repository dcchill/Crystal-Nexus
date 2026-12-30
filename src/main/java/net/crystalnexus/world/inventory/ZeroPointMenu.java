package net.crystalnexus.world.inventory;

import net.crystalnexus.block.entity.ZeroPointBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ZeroPointMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final ZeroPointBlockEntity controller;

    public ZeroPointMenu(int id, Inventory inventory, FriendlyByteBuf data) {
        this(id, inventory, data != null && data.readableBytes() >= Long.BYTES
            && inventory.player.level().getBlockEntity(data.readBlockPos()) instanceof ZeroPointBlockEntity machine ? machine : null);
    }

    public ZeroPointMenu(int id, Inventory inventory, ZeroPointBlockEntity controller) {
        super(CrystalnexusModMenus.ZERO_POINT.get(), id);
        this.controller = controller;
        access = ContainerLevelAccess.create(inventory.player.level(), controller == null ? BlockPos.ZERO : controller.getBlockPos());
        Container container = controller == null ? new SimpleContainer(1) : controller;
        addSlot(new Slot(container, 0, 16, 45) {
            @Override public boolean mayPlace(ItemStack stack) { return controller != null && controller.canPlaceItem(0, stack); }
        });
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col + (row + 1) * 9, 16 + col * 18, 122 + row * 18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 16 + col * 18, 180));
    }

    public ZeroPointBlockEntity controller() { return controller; }

    @Override public boolean stillValid(Player player) {
        return controller != null && stillValid(access, player, CrystalnexusModBlocks.ZERO_POINT.get());
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem(), copy = stack.copy();
        if (index == 0 ? !moveItemStackTo(stack, 1, slots.size(), true) : !moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        return copy;
    }
}
