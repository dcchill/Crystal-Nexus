package net.crystalnexus.client.gui;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;

import net.crystalnexus.world.inventory.AcceleratorGuiMenu;
import net.crystalnexus.procedures.ParticleAcceleratorStatusTextProcedureProcedure;
import net.crystalnexus.init.CrystalnexusModScreens;

import com.mojang.blaze3d.systems.RenderSystem;

public class AcceleratorGuiScreen extends HolographicMachineScreen<AcceleratorGuiMenu> implements CrystalnexusModScreens.ScreenAccessor {
	private final Level world;
	private final int x, y, z;
	private final Player entity;
	private boolean menuStateUpdateActive = false;

	public AcceleratorGuiScreen(AcceleratorGuiMenu container, Inventory inventory, Component text) {
		super(container, inventory, text);
		this.world = container.world;
		this.x = container.x;
		this.y = container.y;
		this.z = container.z;
		this.entity = container.entity;
		this.imageWidth = 294;
		this.imageHeight = 166;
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
        if (world.getBlockEntity(machinePosition()) instanceof net.crystalnexus.block.entity.ParticleAcceleratorControllerBlockEntity accelerator) {
            machineTank(guiGraphics, accelerator.coolant().getFluid(), accelerator.coolant().getCapacity(), leftPos + 180, topPos + 28, 16, 20);
            machineTank(guiGraphics, accelerator.reagent().getFluid(), accelerator.reagent().getCapacity(), leftPos + 180, topPos + 64, 16, 20);
            machineTank(guiGraphics, accelerator.hotCoolant().getFluid(), accelerator.hotCoolant().getCapacity(), leftPos + 180, topPos + 100, 16, 20);
        }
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
	protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, ParticleAcceleratorStatusTextProcedureProcedure.execute(world, x, y, z), 7, 67, 0xE3F3FF, false);
        if (world.getBlockEntity(machinePosition()) instanceof net.crystalnexus.block.entity.ParticleAcceleratorControllerBlockEntity accelerator) {
            tankLabel(guiGraphics, accelerator.coolant(), "Cooling water", 28);
            tankLabel(guiGraphics, accelerator.reagent(), "Beam reagent", 64);
            tankLabel(guiGraphics, accelerator.hotCoolant(), "Hot coolant", 100);
            var data = accelerator.getPersistentData();
            guiGraphics.drawString(font, data.getInt("beamFE") + " FE/t", 180, 138, 0xE3F3FF, false);
            guiGraphics.drawString(font, ((int) data.getDouble("magCount")) + " magnets", 180, 150, 0xE3F3FF, false);
        }
	}

    private void tankLabel(GuiGraphics graphics, net.neoforged.neoforge.fluids.capability.templates.FluidTank tank, String empty, int y) {
        String name = tank.isEmpty() ? empty : tank.getFluid().getHoverName().getString();
        graphics.drawString(font, font.plainSubstrByWidth(name, 88), 200, y, 0xE3F3FF, false);
        graphics.drawString(font, tank.getFluidAmount() + " mB", 200, y + 11, 0xADBDD0, false);
    }

    @Override
    public void init() {
		super.init();
	}
    @Override protected net.minecraft.core.BlockPos machinePosition() { return new net.minecraft.core.BlockPos(menu.x, menu.y, menu.z); }
    @Override protected String machineFallbackId() { return "particle_accelerator_controller"; }
}
