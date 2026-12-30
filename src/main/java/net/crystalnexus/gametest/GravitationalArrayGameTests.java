package net.crystalnexus.gametest;

import net.crystalnexus.block.entity.GravitationalArrayControllerBlockEntity;
import net.crystalnexus.block.entity.MachineEnergyInputBlockEntity;
import net.crystalnexus.block.entity.MachineFluidInputBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.recipe.GravitationalArrayRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("crystalnexus_cosmic")
@PrefixGameTestTemplate(false)
public final class GravitationalArrayGameTests {
    
    private static final BlockPos CONTROLLER = new BlockPos(0, 3, 5);
    private static final BlockPos OBSIDRAX = new BlockPos(2, 3, 1);
    private static final BlockPos CENTER_BLOCK = new BlockPos(5, 4, 5);

    private GravitationalArrayGameTests() {
    }

    @GameTest(template = "gravitational_array_new")
    public static void validatesNbtWithEnergyInputAtObsidraxPosition(GameTestHelper helper) {
        verify(helper);
    }

    @GameTest(template = "gravitational_array_new", rotationSteps = 1)
    public static void validatesRotatedNbtFromControllerFacing(GameTestHelper helper) {
        verify(helper);
    }

    @GameTest(template = "zero_point")
    public static void yellowDwarfRecipeLoadsSpecifiedInputsAndCosts(GameTestHelper helper) {
        GravitationalArrayRecipe recipe = helper.getLevel().getRecipeManager()
            .getAllRecipesFor(GravitationalArrayRecipe.Type.INSTANCE).stream()
            .filter(holder -> holder.id().getPath().equals("yellow_dwarf_star"))
            .findFirst().orElseThrow().value();
        int[] plan = recipe.consumptionPlan(List.of(
            new ItemStack(CrystalnexusModItems.ENERGY_SINGULARITY.get()),
            new ItemStack(CrystalnexusModItems.COAL_SINGULARITY.get()),
            new ItemStack(CrystalnexusModItems.IRON_SINGULARITY.get()),
            new ItemStack(CrystalnexusModItems.GOLD_SINGULARITY.get())));
        helper.assertTrue(plan.length == 4 && plan[0] == 1 && plan[1] == 1 && plan[2] == 1 && plan[3] == 1,
            "Yellow Dwarf inputs must work in any slot order");
        helper.assertTrue(recipe.temporalFluid() == 250_000 && recipe.energy() == 50_000_000L
                && recipe.duration() == 1200 && recipe.output().is(CrystalnexusModItems.YELLOW_DWARF_STAR.get()),
            "Yellow Dwarf fluid, FE, duration, and output must match the balance data");
        helper.succeed();
    }

    private static void verify(GameTestHelper helper) {
        BlockState controllerState = helper.getBlockState(CONTROLLER);
        helper.assertTrue(controllerState.is(CrystalnexusModBlocks.GRAVITATIONAL_ARRAY_CONTROLLER.get()),
            "The Structure NBT must provide the controller anchor");
        
        helper.setBlock(CONTROLLER, Blocks.AIR);
        helper.setBlock(CONTROLLER, controllerState);
        helper.setBlock(OBSIDRAX, CrystalnexusModBlocks.MACHINE_ENERGY_INPUT.get());
        GravitationalArrayControllerBlockEntity controller = helper.getBlockEntity(CONTROLLER);
        controller.serverTick();
        helper.assertTrue(!controller.isFormed(),
            "The array must remain invalid until both an Energy Input and a Fluid Input are installed");
        BlockPos fluidPos = findObsidrax(helper);
        helper.setBlock(fluidPos, CrystalnexusModBlocks.MACHINE_FLUID_INPUT.get());
        MachineEnergyInputBlockEntity energyInput = helper.getBlockEntity(OBSIDRAX);
        MachineFluidInputBlockEntity fluidInput = helper.getBlockEntity(fluidPos);
        helper.assertTrue(controller.validateStructureNow(),
            "The array must validate as soon as both port types are present");
        helper.assertTrue(fluidInput.getFluidInput().fill(new FluidStack(CrystalnexusModFluids.TEMPORAL_ESSENCE.get(), 1_000),
            IFluidHandler.FluidAction.EXECUTE) == 1_000, "A bound hatch must accept the full fluid transfer");
        controller.serverTick();
        helper.assertTrue(controller.isFormed(),
            "The Structure NBT must accept an Energy Input at any Obsidrax position");
        helper.assertTrue(energyInput.isBoundTo(helper.absolutePos(CONTROLLER)),
            "A validated Energy Input must bind to its active controller");
        helper.assertTrue(fluidInput.isBoundTo(helper.absolutePos(CONTROLLER)),
            "A validated Fluid Input must bind to its active controller");
        helper.assertTrue(controller.getFormationCenter() != null
                && BlockPos.containing(controller.getFormationCenter()).equals(helper.absolutePos(CENTER_BLOCK)),
            "A validated array must expose its chamber center for the client star renderer");
        helper.assertTrue(controller.getTemporalFluidTank().getFluidAmount() == 1_000,
            "A validated Fluid Input must relay Temporal Essence to its controller");
        controller.setItem(0, new ItemStack(CrystalnexusModItems.ENERGY_SINGULARITY.get()));
        controller.setItem(1, new ItemStack(CrystalnexusModItems.COAL_SINGULARITY.get()));
        controller.setItem(2, new ItemStack(CrystalnexusModItems.IRON_SINGULARITY.get()));
        controller.setItem(3, new ItemStack(CrystalnexusModItems.GOLD_SINGULARITY.get()));
        energyInput.getEnergyStorage().receiveEnergy(20_480, false);
        energyInput.getEnergyStorage().receiveEnergy(20_480, false);
        controller.serverTick();
        helper.assertTrue(controller.getProgress() == 0 && energyInput.getEnergyStorage().getEnergyStored() == 0,
            "The controller must import a partial FE installment even when one port cannot fund a full progress tick");
        energyInput.getEnergyStorage().receiveEnergy(20_480, false);
        controller.serverTick();
        helper.assertTrue(controller.getProgress() == 1,
            "Accumulated FE installments must advance crafting once the scheduled cost is met");
        helper.assertTrue(helper.getBlockState(CENTER_BLOCK).isAir(),
            "The exact template center must remain air");
        // Continue to a complete batch using the real port transfer limits and scheduled costs.
        controller.getTemporalFluidTank().fill(new FluidStack(CrystalnexusModFluids.TEMPORAL_ESSENCE.get(), 249_000), IFluidHandler.FluidAction.EXECUTE);
        var recipe = helper.getLevel().getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.parse("crystalnexus:yellow_dwarf_star")).orElseThrow();
        long remaining = ((GravitationalArrayRecipe) recipe.value()).energy() - controller.getConsumedEnergy() - controller.multiblockEnergyInput().getEnergyStored();
        for (int tick = 0; tick < 3000 && controller.getItem(4).isEmpty(); tick++) {
            remaining -= controller.multiblockEnergyInput().receiveEnergy((int) Math.min(Integer.MAX_VALUE, remaining), false);
            controller.serverTick();
        }
        helper.assertTrue(remaining == 0 && controller.multiblockEnergyInput().getEnergyStored() == 0
            && controller.getTemporalFluidTank().isEmpty() && controller.getItem(4).is(CrystalnexusModItems.YELLOW_DWARF_STAR.get()),
            "Stellar forging must commit exactly the declared FE and Temporal Essence through its real ports");
        helper.succeed();
    }

    private static BlockPos findObsidrax(GameTestHelper helper) {
        for (int y = 1; y <= 11; y++) for (int x = 0; x < 11; x++) for (int z = 0; z < 11; z++) {
            BlockPos pos = new BlockPos(x, y, z);
            if (!pos.equals(OBSIDRAX) && helper.getBlockState(pos).is(CrystalnexusModBlocks.TUNGSTEN_BLOCK.get())) return pos;
        }
        throw new IllegalStateException("Structure template has no second Obsidrax position");
    }
}
