package net.crystalnexus.client.gui;

import net.crystalnexus.block.entity.ZeroPointBlockEntity;
import net.crystalnexus.multiblock.ZeroPointLayout;
import net.crystalnexus.world.inventory.ZeroPointMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Locale;

public final class ZeroPointScreen extends AbstractContainerScreen<ZeroPointMenu> {
    private static final int ACCENT = 0x6FE8FF;
    public ZeroPointScreen(ZeroPointMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 194;
        imageHeight = 204;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        MachineGuiTheme.frame(graphics, leftPos, topPos, imageWidth, imageHeight, ACCENT);
        menu.slots.forEach(slot -> MachineGuiTheme.slotFrame(graphics, leftPos + slot.x - 1, topPos + slot.y - 1, ACCENT));
        var machine = menu.controller();
        if (machine == null || machine.isLegacy()) return;
        bar(graphics, 42, 43, 136, machine.matchingBlocks() / (double) ZeroPointLayout.blocks().size(), 0xFF52B6D7);
        bar(graphics, 42, 66, 136, machine.startupEnergy() / (double) ZeroPointBlockEntity.STARTUP_COST, 0xFFB78BFF);
        bar(graphics, 42, 89, 136, machine.synchronization() / (double) ZeroPointBlockEntity.SYNC_TICKS, 0xFF66E8A5);
    }

    private void bar(GuiGraphics graphics, int x, int y, int width, double fraction, int color) {
        x += leftPos;
        y += topPos;
        graphics.fill(x, y, x + width, y + 5, 0xFF263D50);
        graphics.fill(x, y, x + (int) (width * Math.clamp(fraction, 0, 1)), y + 5, color);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, 10, 9, ACCENT, false);
        var machine = menu.controller();
        if (machine == null) return;
        graphics.drawString(font, machine.status(), 10, 21, 0xFFE2EDF7, false);
        if (machine.isLegacy()) {
            graphics.drawString(font, "Original containment layout", 42, 45, 0xFFBBD1E0, false);
        } else {
            graphics.drawString(font, machine.matchingBlocks() + " / " + ZeroPointLayout.blocks().size() + " blocks", 42, 33, 0xFFE2EDF7, false);
            graphics.drawString(font, String.format(Locale.ROOT, "%.3f / 4.000 GFE", machine.startupEnergy() / 1e9), 42, 56, 0xFFE2EDF7, false);
            graphics.drawString(font, "Synchronization " + machine.synchronization() * 100 / ZeroPointBlockEntity.SYNC_TICKS + "%", 42, 79, 0xFFE2EDF7, false);
            graphics.drawString(font, String.format(Locale.ROOT, "%,d FE/t max", machine.outputLimit()), 42, 99, ACCENT, false);
            graphics.drawString(font, "Star", 14, 34, 0xFFE2EDF7, false);
        }
        graphics.drawString(font, playerInventoryTitle, 16, 112, 0xFFE2EDF7, false);
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        var machine = menu.controller();
        if (machine != null && !machine.isLegacy() && !machine.isCommissioned()
                && isHovering(42, 56, 136, 15, mouseX, mouseY)) {
            var center = machine.getBlockPos();
            var upper = center.above(ZeroPointLayout.RADIUS);
            var lower = center.below(ZeroPointLayout.RADIUS);
            graphics.renderComponentTooltip(font, java.util.List.of(
                Component.literal("Supply FE to the vertical Machine Energy Inputs"),
                Component.literal("Upper input: " + upper.toShortString()),
                Component.literal("Lower input: " + lower.toShortString()),
                Component.literal("Upgrade inputs for faster charging")
            ), mouseX, mouseY);
        }
    }
}
