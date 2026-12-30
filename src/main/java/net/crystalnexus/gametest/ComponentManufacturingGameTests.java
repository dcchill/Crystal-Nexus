package net.crystalnexus.gametest;

import net.crystalnexus.block.entity.CircuitPressBlockEntity;
import net.crystalnexus.block.entity.FluidChemicalReactionChamberBlockEntity;
import net.crystalnexus.energy.ProcessEnergyStorage;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.jei_recipes.PartsAssemblingRecipe;
import net.crystalnexus.processing.MachineTier;
import net.crystalnexus.procedures.CircuitPressOnTickUpdateProcedure;
import net.crystalnexus.procedures.FluidChemicalReactionChamberOnTickUpdateProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

@GameTestHolder("crystalnexus_components")
@PrefixGameTestTemplate(false)
public final class ComponentManufacturingGameTests {
    @GameTest(template = "zero_point")
    public static void circuitProgressionConsumesEachRequiredSubstrate(GameTestHelper helper) {
        BlockPos chemicalPos = new BlockPos(1, 1, 1), pressPos = chemicalPos.east(2);
        helper.setBlock(chemicalPos, CrystalnexusModBlocks.FLUID_CHEMICAL_REACTION_CHAMBER.get());
        helper.setBlock(pressPos, CrystalnexusModBlocks.CIRCUIT_PRESS.get());
        FluidChemicalReactionChamberBlockEntity chemical = helper.getBlockEntity(chemicalPos);
        CircuitPressBlockEntity press = helper.getBlockEntity(pressPos);

        chemical.setItem(0, new ItemStack(CrystalnexusModItems.COPPER_SHEET.get()));
        chemical.setItem(1, new ItemStack(Items.REDSTONE));
        chemical.getTank(0).fill(new FluidStack(CrystalnexusModFluids.RESIN.get(), 100), EXECUTE);
        charge(chemical.getEnergyStorage(), 4096);
        for (int i = 0; i < 100; i++)
            FluidChemicalReactionChamberOnTickUpdateProcedure.execute(helper.getLevel(), chemical.getBlockPos());
        helper.assertTrue(chemical.getItem(2).is(CrystalnexusModItems.PRINTED_CIRCUIT_BOARD.get())
            && chemical.getItem(2).getCount() == 2 && chemical.getTank(0).isEmpty()
            && chemical.getItem(0).isEmpty() && chemical.getItem(1).isEmpty(), "Copper, redstone and resin should manufacture two boards");

        int cost = MachineTier.from(press.getBlockState()).energyCost(CircuitPressOnTickUpdateProcedure.BASE_ENERGY);
        press.setItem(0, new ItemStack(CrystalnexusModItems.SILICON.get()));
        press.setItem(2, chemical.removeItem(2, 1));
        charge(press.getEnergyStorage(), cost * 2);
        tick(helper, press, 75);
        helper.assertTrue(press.getItem(1).is(CrystalnexusModItems.BLANK_CHIP.get())
            && press.getItem(1).getCount() == 2 && press.getItem(0).isEmpty() && press.getItem(2).isEmpty(),
            "Printed boards must double the blank chip yield");

        ItemStack blank = press.removeItem(1, 1);
        press.setItem(1, ItemStack.EMPTY);
        press.setItem(0, blank);
        press.setItem(2, new ItemStack(CrystalnexusModItems.CARBON_COMPOSITE.get()));
        tick(helper, press, 75);
        helper.assertTrue(press.getItem(1).is(CrystalnexusModItems.CARBON_CIRCUIT_BOARD.get()),
            "A carbon circuit substrate must consume a blank chip");
        ItemStack carbonBoard = press.removeItem(1, 1);
        charge(press.getEnergyStorage(), cost);

        press.setItem(0, new ItemStack(CrystalnexusModItems.ENERGIZED_SILICON.get()));
        press.setItem(2, new ItemStack(CrystalnexusModItems.CARBON_COMPOSITE.get()));
        tick(helper, press, 75);
        helper.assertTrue(press.getItem(1).isEmpty() && press.getEnergyStorage().getEnergyStored() == cost,
            "Energized silicon and bare carbon cannot skip the earlier printed circuit stage");
        press.setItem(2, carbonBoard);
        tick(helper, press, 75);
        helper.assertTrue(press.getItem(1).is(CrystalnexusModItems.CARBON_CHIP.get())
            && press.getEnergyStorage().getEnergyStored() == 0 && press.getItem(0).isEmpty() && press.getItem(2).isEmpty(),
            "Carbon packaging must consume both inputs and the full process energy");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void precisionCircuitsAndZeroChipRequireCorrectFluidAndInputs(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, CrystalnexusModBlocks.TITANIUM_CARBIDE_CIRCUIT_PRESS.get());
        CircuitPressBlockEntity press = helper.getBlockEntity(pos);
        int cost = MachineTier.from(press.getBlockState()).energyCost(CircuitPressOnTickUpdateProcedure.BASE_ENERGY);
        charge(press.getEnergyStorage(), cost * 3);
        press.setItem(0, new ItemStack(CrystalnexusModItems.CONDUCTIVE_ALLOY.get(), 8));
        press.setItem(2, new ItemStack(CrystalnexusModItems.GOLD_SHEET.get(), 4));
        tick(helper, press, 30);
        helper.assertTrue(press.getItem(1).isEmpty() && press.getEnergyStorage().getEnergyStored() == cost * 3,
            "Precision manufacture must wait for nitrogen");
        press.getAutomationFluidHandler().fill(new FluidStack(CrystalnexusModFluids.NITROGEN.get(), 500), EXECUTE);
        tick(helper, press, 30);
        helper.assertTrue(press.getItem(1).is(CrystalnexusModItems.PRECISION_CIRCUIT_BOARD.get())
            && press.getItem(1).getCount() == 4 && press.getNitrogenTank().getFluidAmount() == 250,
            "Gold and conductive alloy must make a precision board: item=" + press.getItem(1) + ", fluid=" + press.getNitrogenTank().getFluidAmount() + ", data=" + press.getPersistentData());
        press.setItem(2, press.removeItem(1, 4));
        press.setItem(0, new ItemStack(CrystalnexusModItems.CARBON_CHIP.get(), 4));
        tick(helper, press, 30);
        helper.assertTrue(press.getItem(1).is(CrystalnexusModItems.OMEGA_CHIP.get())
            && press.getItem(1).getCount() == 4 && press.getNitrogenTank().isEmpty()
            && press.getEnergyStorage().getEnergyStored() == cost,
            "Omega packaging must pay for carbon controls, precision boards, nitrogen and FE");

        press.setItem(1, ItemStack.EMPTY);
        press.setItem(0, new ItemStack(CrystalnexusModItems.PARALLELIZATION_CHIP.get()));
        press.setItem(2, new ItemStack(CrystalnexusModItems.ZERO_POINT_CORE.get()));
        helper.assertTrue(press.getAutomationFluidHandler().fill(new FluidStack(CrystalnexusModFluids.TEMPORAL_ESSENCE.get(), 500), EXECUTE) == 500,
            "The Ferrosteel press must accept the Zero Chip recipe's temporal essence");
        tick(helper, press, 30);
        helper.assertTrue(press.getItem(1).is(CrystalnexusModItems.ZERO_CHIP.get())
            && press.getNitrogenTank().isEmpty() && press.getEnergyStorage().getEnergyStored() == 0,
            "The Zero Chip recipe must execute through its real fluid capability");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void recipeChangesCannotReuseProgressAndNitrogenDoesNotHijackBasicCrafts(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, CrystalnexusModBlocks.TITANIUM_CARBIDE_CIRCUIT_PRESS.get());
        CircuitPressBlockEntity press = helper.getBlockEntity(pos);
        int cost = MachineTier.from(press.getBlockState()).energyCost(CircuitPressOnTickUpdateProcedure.BASE_ENERGY);
        charge(press.getEnergyStorage(), cost * 2);
        press.getNitrogenTank().fill(new FluidStack(CrystalnexusModFluids.NITROGEN.get(), 1000), EXECUTE);
        press.setItem(0, new ItemStack(CrystalnexusModItems.SILICON.get(), 2));
        press.setItem(2, new ItemStack(Items.REDSTONE));
        tick(helper, press, 29);
        helper.assertTrue(press.getItem(1).isEmpty() && press.getPersistentData().getDouble("progress") == 29,
            "The basic recipe must start even with nitrogen in the machine: " + press.getPersistentData());
        press.setItem(2, new ItemStack(CrystalnexusModItems.PRINTED_CIRCUIT_BOARD.get(), 2));
        tick(helper, press, 1);
        helper.assertTrue(press.getItem(1).isEmpty() && press.getPersistentData().getDouble("progress") == 1
            && press.getEnergyStorage().getEnergyStored() == cost * 2, "Switching circuit recipes must reset the timed operation");
        tick(helper, press, 29);
        helper.assertTrue(press.getItem(1).is(CrystalnexusModItems.BLANK_CHIP.get())
            && press.getItem(1).getCount() == 4 && press.getItem(0).isEmpty()
            && press.getItem(2).isEmpty() && press.getEnergyStorage().getEnergyStored() == 0
            && press.getNitrogenTank().getFluidAmount() == 1000,
            "The basic two-craft batch must account for four outputs without consuming the unrelated gas");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void bulkPlatesConserveMetalAndPrecisionPartsRequireLines(GameTestHelper helper) {
        net.crystalnexus.processing.PartsAssemblingDefaults.sync(new net.neoforged.neoforge.event.OnDatapackSyncEvent(helper.getLevel().getServer().getPlayerList(), null));
        var manager = helper.getLevel().getRecipeManager();
        var generated = manager.byKey(ResourceLocation.parse("crystalnexus:generated_pressing/iron")).orElseThrow();
        helper.assertTrue(generated.value() instanceof PartsAssemblingRecipe recipe
            && recipe.getResultItem(helper.getLevel().registryAccess()).getCount() == 9,
            "Bulk pressing must conserve the block's nine ingots");
        for (String id : new String[] {"ferrosteel_bearing_recipe", "ferrosteel_impeller_recipe",
            "ferrosteel_electric_motor_recipe", "carbon_impeller_pump_recipe"}) {
            helper.assertTrue(manager.byKey(ResourceLocation.parse("crystalnexus:" + id)).isEmpty(),
                "Precision component must not bypass the powered line: " + id);
        }
        for (String id : new String[] {"processing_bearing_ferrosteel", "processing_ferrosteel_impeller",
            "processing_assembled_ferrosteel_electric_motor", "processing_assembled_carbon_impeller_pump",
            "electric_motor_recipe", "impeller_pump_recipe", "azurine_electric_motor_recipe", "azurine_impeller_pump_recipe"}) {
            helper.assertTrue(manager.byKey(ResourceLocation.parse("crystalnexus:" + id)).isPresent(),
                "Bootstrap and precision manufacturing routes must remain reachable: " + id);
        }
        helper.succeed();
    }

    private static void charge(ProcessEnergyStorage storage, int amount) {
        int remaining = amount;
        while (remaining > 0) {
            int accepted = storage.receiveEnergy(remaining, false);
            if (accepted == 0) throw new IllegalStateException("Unable to charge test machine");
            remaining -= accepted;
        }
    }

    private static void tick(GameTestHelper helper, CircuitPressBlockEntity press, int count) {
        BlockPos pos = press.getBlockPos();
        for (int i = 0; i < count; i++)
            CircuitPressOnTickUpdateProcedure.execute(helper.getLevel(), pos.getX(), pos.getY(), pos.getZ());
    }
}
