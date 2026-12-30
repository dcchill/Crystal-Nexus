package net.crystalnexus.client.gui;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;

import net.crystalnexus.world.inventory.MatterTransmutationGUIMenu;
import net.crystalnexus.procedures.EnergyDisplayProcedure;
import net.crystalnexus.init.CrystalnexusModScreens;

import com.mojang.blaze3d.systems.RenderSystem;

public class MatterTransmutationGUIScreen extends HolographicMachineScreen<MatterTransmutationGUIMenu> implements CrystalnexusModScreens.ScreenAccessor {
	private final Level world;
	private final int x, y, z;
	private final Player entity;
	private boolean menuStateUpdateActive = false;

	public MatterTransmutationGUIScreen(MatterTransmutationGUIMenu container, Inventory inventory, Component text) {
		super(container, inventory, text);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
		this.imageWidth = 294;
		this.imageHeight = 208;
	}

	@Override
	public void updateMenuState(int elementType, String name, Object elementState) {
		menuStateUpdateActive = true;
		menuStateUpdateActive = false;
	}

	@Override
	protected void renderMachine(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.renderMachine(guiGraphics, mouseX, mouseY, partialTicks);
		this.renderTooltip(guiGraphics, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		machineBackground(guiGraphics);

		machineProgress(guiGraphics, MachineGuiWidgets.progress(world, new net.minecraft.core.BlockPos(menu.x, menu.y, menu.z)));

		RenderSystem.disableBlend();

        MachineGuiWidgets.finishBackground(guiGraphics);
    }

	@Override
	public boolean keyPressed(int key, int b, int c) {
		if (key == 256) {
			this.minecraft.player.closeContainer();
			return true;
		}
		return super.keyPressed(key, b, c);
	}

	@Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!(world.getBlockEntity(machinePosition()) instanceof net.crystalnexus.block.entity.MatterTransmutationTableBlockEntity table)) return;
        var data = table.getPersistentData();
        graphics.drawWordWrap(font, Component.literal(data.getString("transmuteStatus")), 182, 25, 106, 0xE3F3FF);
        graphics.drawString(font, "Batch FE", 182, 52, 0xFF8BD8FF, false);
        graphics.drawString(font, String.format(java.util.Locale.ROOT, "%,d", data.getInt("transmutePaid")), 182, 65, 0xE3F3FF, false);
        graphics.drawString(font, "/ " + String.format(java.util.Locale.ROOT, "%,d", data.getInt("transmuteCost")), 182, 77, 0xADBDD0, false);
    }

	@Override
	public void init() {
		super.init();
	}
    @Override protected net.minecraft.core.BlockPos machinePosition() { return new net.minecraft.core.BlockPos(menu.x, menu.y, menu.z); }
    @Override protected String machineFallbackId() { return "matter_transmutation_table"; }
}
