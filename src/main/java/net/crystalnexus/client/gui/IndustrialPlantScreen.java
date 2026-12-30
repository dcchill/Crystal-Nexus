package net.crystalnexus.client.gui;

import net.crystalnexus.block.entity.IndustrialPlantBlockEntity;
import net.crystalnexus.processing.IndustrialPlantKind;
import net.crystalnexus.world.inventory.IndustrialPlantMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class IndustrialPlantScreen extends HolographicMachineScreen<IndustrialPlantMenu> {
    public IndustrialPlantScreen(IndustrialPlantMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 294;
        imageHeight = menu.plant() != null && menu.plant().kind().itemOutputs() > 0 ? 248 : 194;
    }

    @Override protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        machineBackground(graphics);
        IndustrialPlantBlockEntity plant = menu.plant();
        if (plant != null) {
            for (int i = 0; i < plant.kind().inputs(); i++)
                tank(graphics, plant.inputTank(i), 8, 66 + i * 36);
            for (int i = 0; i < plant.kind().outputs(); i++)
                tank(graphics, plant.outputTank(i), 152, 66 + i * 36);
            machineProgress(graphics, plant.progress() / (double) plant.duration());
        }
        MachineGuiWidgets.finishBackground(graphics);
    }

    private void tank(GuiGraphics graphics, FluidTank tank, int x, int y) {
        machineTank(graphics, tank.getFluid(), tank.getCapacity(), leftPos + x, topPos + y, 16, 16);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        IndustrialPlantBlockEntity plant = menu.plant();
        if (plant == null) return;
        int color = plant.isFormed() ? 0xFF6EECA1 : 0xFFFF8080;
        graphics.drawString(font, font.plainSubstrByWidth(plant.status(), imageWidth - 24), 12, 24, color, false);
        if (plant.kind().multiblock()) {
            String parts = plant.kind() == IndustrialPlantKind.DISTILLATION ? "Trays: " : "Rotors: ";
            graphics.drawString(font, parts + plant.sections(), 12, 38, 0xE3F3FF, false);
        }
        graphics.drawString(font, "Inputs", 12, 50, 0xFFFFCE79, false);
        graphics.drawString(font, "Outputs", 147, 50, 0xFF8BD8FF, false);
        // Label each dedicated output so that the tower and side ports are straightforward to plumb.
        for (int i = 0; i < plant.kind().inputs(); i++)
            tankLabel(graphics, plant.inputTank(i), 30, 66 + i * 36, inputLabel(plant.kind(), i));
        for (int i = 0; i < plant.kind().outputs(); i++)
            tankLabel(graphics, plant.outputTank(i), 174, 66 + i * 36, outputLabel(plant.kind(), i));
        if (plant.kind() == IndustrialPlantKind.TURBINE) {
            graphics.drawString(font, "Output: " + plant.lastOutput() + " FE/t", 12, 165, 0xFF6EECA1, false);
            graphics.drawString(font, "Stored: " + plant.generatedEnergy().getEnergyStored() + " FE", 12, 180, 0xE3F3FF, false);
        } else if (plant.kind() != IndustrialPlantKind.BOILER) {
            graphics.drawString(font, "Stored: " + plant.processEnergy().getEnergyStored() + " FE", 12, plant.kind() == IndustrialPlantKind.CENTRIFUGE ? 111 : 180, 0xE3F3FF, false);
        }
        if (plant.kind() == IndustrialPlantKind.CENTRIFUGE) {
            graphics.drawString(font, "Recovered solids", 174, 100, 0xFF8BD8FF, false);
            graphics.drawString(font, "Recovered fluid exits the right port", 12, 140, 0xADBDD0, false);
        } else if (!plant.kind().multiblock())
            graphics.drawString(font, "Left/right ports viewed from the front", 12, 158, 0xADBDD0, false);
    }

    private void tankLabel(GuiGraphics graphics, FluidTank tank, int x, int y, String emptyLabel) {
        String name = tank.isEmpty() ? emptyLabel : tank.getFluid().getHoverName().getString();
        graphics.drawString(font, font.plainSubstrByWidth(name, 112), x, y, 0xE3F3FF, false);
        graphics.drawString(font, tank.getFluidAmount() + " / " + tank.getCapacity() + " mB", x, y + 10, 0xADBDD0, false);
    }

    private static String inputLabel(IndustrialPlantKind kind, int tank) {
        return switch (kind) {
            case DISTILLATION -> "Crude oil";
            case BOILER -> tank == 0 ? "Water" : "Fuel";
            case HEAT_EXCHANGER -> tank == 0 ? "Hot coolant" : "Water";
            case TURBINE -> "Steam";
            case CENTRIFUGE -> "Tailings or residue";
        };
    }

    private static String outputLabel(IndustrialPlantKind kind, int tank) {
        return switch (kind) {
            case DISTILLATION -> switch (tank) {
                case 0 -> "Tray 1: heavy oil";
                case 1 -> "Tray 2: gasoline";
                default -> "Tray 3: gas";
            };
            case BOILER -> tank == 0 ? "Right: steam" : "Left: hot coolant";
            case HEAT_EXCHANGER -> tank == 0 ? "Right: steam" : "Left: water";
            case TURBINE -> "Condensate";
            case CENTRIFUGE -> "Recovered fluid";
        };
    }

    @Override protected net.minecraft.core.BlockPos machinePosition() {
        return menu.plant() == null ? null : menu.plant().getBlockPos();
    }
    @Override protected String machineFallbackId() { return "industrial_plant"; }
}
