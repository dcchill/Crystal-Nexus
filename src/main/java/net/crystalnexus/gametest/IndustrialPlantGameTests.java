package net.crystalnexus.gametest;

import net.crystalnexus.block.entity.FluidChemicalReactionChamberBlockEntity;
import net.crystalnexus.block.entity.IndustrialPlantBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.procedures.FluidChemicalReactionChamberOnTickUpdateProcedure;
import net.crystalnexus.recipe.IndustrialProcessRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;

@GameTestHolder("crystalnexus_plants")
@PrefixGameTestTemplate(false)
public final class IndustrialPlantGameTests {
    @GameTest(template = "zero_point")
    public static void petroleumAndThermalRecipesLoad(GameTestHelper helper) {
        var manager = helper.getLevel().getRecipeManager();
        helper.assertTrue(manager.getAllRecipesFor(IndustrialProcessRecipe.Type.INSTANCE).stream().filter(holder -> holder.value().plant() != net.crystalnexus.processing.IndustrialPlantKind.CENTRIFUGE).count() == 8,
            "All eight industrial process recipes must load");
        for (String recipe : new String[] {"distillation_tower_recipe", "distillation_tray_recipe",
            "industrial_boiler_recipe", "heat_exchanger_recipe", "industrial_turbine_recipe",
            "industrial_turbine_rotor_recipe", "fluid_chemical_reaction_heavy_oil_cracking",
            "fluid_chemical_reaction_petroleum_resin", "fluid_chemical_reaction_petroleum_rubber"}) {
            helper.assertTrue(manager.byKey(ResourceLocation.fromNamespaceAndPath("crystalnexus", recipe)).isPresent(),
                "Recipe must load: " + recipe);
        }
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void multiblockPlansBuildBothPlantsAtDifferentOrientations(GameTestHelper helper) {
        BlockPos[] controllers = {new BlockPos(4, 2, 4), new BlockPos(12, 2, 4)};
        Block[] blocks = {CrystalnexusModBlocks.DISTILLATION_TOWER.get(), CrystalnexusModBlocks.INDUSTRIAL_TURBINE.get()};
        Direction[] facings = {Direction.EAST, Direction.WEST};
        for (int i = 0; i < controllers.length; i++) {
            helper.setBlock(controllers[i], blocks[i].defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facings[i]));
            var template = net.crystalnexus.multiblock.MultiblockPlanTemplates.templateFor(blocks[i]);
            var plan = net.crystalnexus.multiblock.MultiblockPlanTemplates.read(helper.getLevel(), helper.absolutePos(controllers[i]), template);
            helper.assertTrue(plan.size() == 45, "Each plan must specify 45 casing, port, module and controller blocks");
            for (var entry : plan) helper.getLevel().setBlock(entry.pos(), entry.state(), 3);
            IndustrialPlantBlockEntity plant = helper.getBlockEntity(controllers[i]);
            helper.assertTrue(plant.validateStructureNow() && plant.sections() == 3,
                "Rotated plans must construct a functioning industrial machine");
        }
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void towerSeparatesFractionsAndRespectsEveryOutput(GameTestHelper helper) {
        BlockPos controller = new BlockPos(4, 1, 2);
        BlockPos center = controller.south();
        buildTower(helper, controller);
        IndustrialPlantBlockEntity plant = helper.getBlockEntity(controller);
        helper.assertTrue(plant.validateStructureNow() && plant.sections() == 3, "Complete three-tray tower must form");
        IFluidHandler input = fluid(helper, center.west(), Direction.WEST);
        IEnergyStorage power = energy(helper, center.east(), Direction.EAST);
        IFluidHandler heavy = fluid(helper, center.east().above(), Direction.EAST);
        IFluidHandler light = fluid(helper, center.east().above(2), Direction.EAST);
        IFluidHandler gas = fluid(helper, center.east().above(3), Direction.EAST);
        helper.assertTrue(input.fill(new FluidStack(Fluids.WATER, 1000), SIMULATE) == 0, "Tower must reject water");
        helper.assertTrue(input.fill(new FluidStack(CrystalnexusModFluids.CRUDE_OIL.get(), 1000), EXECUTE) == 1000,
            "Bottom fluid hatch must accept crude oil");
        charge(power, 8192);
        plant.outputTank(2).fill(new FluidStack(CrystalnexusModFluids.PETROLEUM_GAS.get(), IndustrialPlantBlockEntity.TANK_CAPACITY), EXECUTE);
        tick(plant, 105);
        helper.assertTrue(plant.inputTank(0).getFluidAmount() == 1000 && plant.processEnergy().getEnergyStored() == 8192
            && heavy.drain(1000, SIMULATE).isEmpty(), "One blocked fraction must stall the whole batch");
        gas.drain(Integer.MAX_VALUE, EXECUTE);
        tick(plant, 100);
        helper.assertTrue(plant.inputTank(0).isEmpty() && plant.processEnergy().getEnergyStored() == 0,
            "One batch must consume exactly its crude and FE");
        FluidStack heavyOil = heavy.drain(1000, EXECUTE);
        FluidStack gasoline = light.drain(1000, EXECUTE);
        FluidStack petroleumGas = gas.drain(1000, EXECUTE);
        helper.assertTrue(heavyOil.is(CrystalnexusModFluids.HEAVY_OIL.get()) && heavyOil.getAmount() == 350
            && gasoline.is(CrystalnexusModFluids.GASOLINE.get()) && gasoline.getAmount() == 450
            && petroleumGas.is(CrystalnexusModFluids.PETROLEUM_GAS.get()) && petroleumGas.getAmount() == 200,
            "Each tray must expose its own fraction, totaling the original 1000 mB");
        input.fill(new FluidStack(CrystalnexusModFluids.CRUDE_OIL.get(), 1000), EXECUTE);
        charge(power, 8192);
        tick(plant, 99);
        helper.setBlock(center.above(4), Blocks.AIR);
        tick(plant, 1);
        helper.assertTrue(!plant.isFormed() && plant.inputTank(0).getFluidAmount() == 1000,
            "A missing cap must prevent the distillation commit and unbind ports");
        helper.assertTrue(input.fill(new FluidStack(CrystalnexusModFluids.CRUDE_OIL.get(), 1), SIMULATE) == 0,
            "Unformed tower hatches must refuse new input");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void closedThermalCycleReturnsWaterAndHeat(GameTestHelper helper) {
        BlockPos boilerPos = new BlockPos(1, 1, 1);
        BlockPos exchangerPos = new BlockPos(4, 1, 1);
        BlockPos turbinePos = new BlockPos(8, 2, 2);
        helper.setBlock(boilerPos, CrystalnexusModBlocks.INDUSTRIAL_BOILER.get());
        helper.setBlock(exchangerPos, CrystalnexusModBlocks.HEAT_EXCHANGER.get());
        buildTurbine(helper, turbinePos, 2);
        IndustrialPlantBlockEntity boiler = helper.getBlockEntity(boilerPos);
        IndustrialPlantBlockEntity exchanger = helper.getBlockEntity(exchangerPos);
        IndustrialPlantBlockEntity turbine = helper.getBlockEntity(turbinePos);
        helper.assertTrue(turbine.validateStructureNow() && turbine.sections() == 2, "Two-rotor turbine must form");

        IFluidHandler boilerInput = fluid(helper, boilerPos, Direction.SOUTH);
        IFluidHandler boilerSteam = fluid(helper, boilerPos, Direction.WEST);
        IFluidHandler boilerCoolant = fluid(helper, boilerPos, Direction.EAST);
        IFluidHandler exchangerInput = fluid(helper, exchangerPos, Direction.SOUTH);
        IFluidHandler exchangerSteam = fluid(helper, exchangerPos, Direction.WEST);
        IFluidHandler exchangerWater = fluid(helper, exchangerPos, Direction.EAST);
        IFluidHandler turbineInput = fluid(helper, turbinePos.west(), Direction.WEST);
        IFluidHandler condensate = fluid(helper, turbinePos.east(), Direction.EAST);
        IEnergyStorage turbinePower = energy(helper, turbinePos.above(), Direction.UP);

        boilerInput.fill(new FluidStack(Fluids.WATER, 1000), EXECUTE);
        boilerInput.fill(new FluidStack(CrystalnexusModFluids.HEAVY_OIL.get(), 50), EXECUTE);
        boiler.outputTank(1).fill(new FluidStack(CrystalnexusModFluids.HOT_COOLANT.get(), IndustrialPlantBlockEntity.TANK_CAPACITY), EXECUTE);
        tick(boiler, 25);
        helper.assertTrue(boiler.inputTank(0).getFluidAmount() == 1000 && boiler.inputTank(1).getFluidAmount() == 50
            && boilerSteam.drain(1000, SIMULATE).isEmpty(), "Blocked hot coolant must preserve fuel and water");
        boilerCoolant.drain(Integer.MAX_VALUE, EXECUTE);
        tick(boiler, 20);
        helper.assertTrue(boiler.inputTank(0).isEmpty() && boiler.inputTank(1).isEmpty(),
            "One boiler cycle consumes 1000 mB water and 50 mB heavy oil");
        helper.assertTrue(move(boilerSteam, turbineInput, 1000) == 800, "Right output is the high-pressure steam");
        helper.assertTrue(move(boilerCoolant, exchangerInput, 1000) == 200, "Left output is the hot coolant");
        exchangerInput.fill(new FluidStack(Fluids.WATER, 200), EXECUTE);
        charge(energy(helper, exchangerPos, Direction.SOUTH), 512);
        tick(exchanger, 20);
        helper.assertTrue(move(exchangerSteam, turbineInput, 1000) == 200
            && exchangerWater.drain(200, SIMULATE).is(Fluids.WATER), "Heat exchanger must recover useful steam and cool its coolant");
        tick(turbine, 1);
        helper.assertTrue(turbine.lastOutput() == 4000 && turbine.inputTank(0).getFluidAmount() == 960,
            "Two rotors must convert 40 mB high-pressure steam into 4000 FE per tick");
        tick(turbine, 24);
        FluidStack returned = condensate.drain(2000, EXECUTE);
        FluidStack returnedCoolant = exchangerWater.drain(1000, EXECUTE);
        helper.assertTrue(returned.is(Fluids.WATER) && returned.getAmount() == 1000
            && returnedCoolant.is(Fluids.WATER) && returnedCoolant.getAmount() == 200,
            "The combined thermal cycle must return all 1200 mB of water");
        helper.assertTrue(turbine.inputTank(0).isEmpty() && turbinePower.getEnergyStored() == 100_000,
            "The 1000 mB steam cycle produces exactly 100,000 FE");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void turbineScalesAndStopsWhenCondensateOrStructureFails(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 2, 2);
        buildTurbine(helper, pos, 3);
        IndustrialPlantBlockEntity turbine = helper.getBlockEntity(pos);
        helper.assertTrue(turbine.validateStructureNow(), "Three-rotor turbine must form");
        IFluidHandler feed = fluid(helper, pos.west(), Direction.WEST);
        IFluidHandler outlet = fluid(helper, pos.east(), Direction.EAST);
        feed.fill(new FluidStack(CrystalnexusModFluids.STEAM.get(), 500), EXECUTE);
        turbine.outputTank(0).fill(new FluidStack(Fluids.WATER, IndustrialPlantBlockEntity.TANK_CAPACITY - 20), EXECUTE);
        turbine.serverTick();
        helper.assertTrue(turbine.lastOutput() == 320 && turbine.inputTank(0).getFluidAmount() == 480,
            "One free condensate batch must limit the normal-steam turbine to one rotor's output");
        turbine.serverTick();
        helper.assertTrue(turbine.lastOutput() == 0 && turbine.inputTank(0).getFluidAmount() == 480,
            "Full condensate storage must halt all generation");
        outlet.drain(Integer.MAX_VALUE, EXECUTE);
        turbine.serverTick();
        helper.assertTrue(turbine.lastOutput() == 960 && turbine.inputTank(0).getFluidAmount() == 420,
            "All three rotors must run when the outlet has room");
        helper.setBlock(pos.south(2), Blocks.AIR);
        turbine.serverTick();
        helper.assertTrue(!turbine.isFormed() && turbine.inputTank(0).getFluidAmount() == 420,
            "Removing a rotor must stop conversion before another tick consumes steam");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void unfinishedBoilerCycleSurvivesSaveAndLoad(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, CrystalnexusModBlocks.INDUSTRIAL_BOILER.get());
        IndustrialPlantBlockEntity boiler = helper.getBlockEntity(pos);
        boiler.inputTank(0).fill(new FluidStack(Fluids.WATER, 1000), EXECUTE);
        boiler.inputTank(1).fill(new FluidStack(CrystalnexusModFluids.HEAVY_OIL.get(), 50), EXECUTE);
        tick(boiler, 10);
        helper.assertTrue(boiler.progress() == 10 && boiler.inputTank(1).getFluidAmount() == 50,
            "A partial process must retain its reserved fuel");
        var registries = helper.getLevel().registryAccess();
        var restored = new IndustrialPlantBlockEntity(boiler.getBlockPos(), boiler.getBlockState());
        restored.loadWithComponents(boiler.saveWithFullMetadata(registries), registries);
        helper.getLevel().setBlockEntity(restored);
        tick(restored, 9);
        helper.assertTrue(restored.progress() == 19 && restored.outputTank(0).isEmpty(),
            "Reload must restore progress without finishing early");
        tick(restored, 1);
        helper.assertTrue(restored.inputTank(1).isEmpty() && restored.outputTank(0).getFluidAmount() == 800
            && restored.outputTank(1).getFluidAmount() == 200, "Reloaded process must consume and produce its batch exactly once");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void petrochemicalFractionsHaveProductiveUses(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, CrystalnexusModBlocks.FLUID_CHEMICAL_REACTION_CHAMBER.get());
        FluidChemicalReactionChamberBlockEntity chamber = helper.getBlockEntity(pos);
        chamber.getTank(0).fill(new FluidStack(CrystalnexusModFluids.HEAVY_OIL.get(), 250), EXECUTE);
        chamber.getTank(1).fill(new FluidStack(CrystalnexusModFluids.OXYGEN.get(), 100), EXECUTE);
        charge(chamber.getEnergyStorage(), 4096);
        for (int i = 0; i < 101; i++) FluidChemicalReactionChamberOnTickUpdateProcedure.execute(helper.getLevel(), chamber.getBlockPos());
        helper.assertTrue(chamber.getTank(2).getFluid().is(CrystalnexusModFluids.GASOLINE.get())
            && chamber.getTank(2).getFluidAmount() == 150 && chamber.getItem(2).is(CrystalnexusModItems.SULFUR_DUST.get()),
            "Heavy-oil cracking must produce gasoline and sulfur");
        chamber.getTank(2).setFluid(FluidStack.EMPTY);
        chamber.setItem(2, ItemStack.EMPTY);
        chamber.getTank(0).fill(new FluidStack(CrystalnexusModFluids.PETROLEUM_GAS.get(), 100), EXECUTE);
        chamber.setItem(0, new ItemStack(CrystalnexusModItems.NITRILE.get()));
        charge(chamber.getEnergyStorage(), 4096);
        for (int i = 0; i < 101; i++) FluidChemicalReactionChamberOnTickUpdateProcedure.execute(helper.getLevel(), chamber.getBlockPos());
        helper.assertTrue(chamber.getItem(2).is(CrystalnexusModItems.SYNTHETIC_RUBBER.get()) && chamber.getItem(2).getCount() == 2,
            "Petroleum gas must provide an alternate rubber supply");
        helper.succeed();
    }

    private static void buildTower(GameTestHelper helper, BlockPos controller) {
        BlockPos center = controller.south();
        Block casing = CrystalnexusModBlocks.INSULATED_TITANIUM_CASING.get();
        for (int y = 0; y <= 4; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++)
            helper.setBlock(center.offset(x, y, z), casing);
        helper.setBlock(controller, CrystalnexusModBlocks.DISTILLATION_TOWER.get().defaultBlockState()
            .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        helper.setBlock(center.west(), CrystalnexusModBlocks.MACHINE_FLUID_INPUT.get());
        helper.setBlock(center.east(), CrystalnexusModBlocks.MACHINE_ENERGY_INPUT.get());
        for (int y = 1; y <= 3; y++) {
            helper.setBlock(center.above(y), CrystalnexusModBlocks.DISTILLATION_TRAY.get());
            helper.setBlock(center.east().above(y), CrystalnexusModBlocks.MULTIBLOCK_FLUID_OUTPUT.get());
        }
    }

    private static void buildTurbine(GameTestHelper helper, BlockPos controller, int rotors) {
        Block casing = CrystalnexusModBlocks.INSULATED_TITANIUM_CASING.get();
        for (int z = 0; z <= rotors + 1; z++) for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++)
            helper.setBlock(controller.offset(x, y, z), casing);
        helper.setBlock(controller, CrystalnexusModBlocks.INDUSTRIAL_TURBINE.get().defaultBlockState()
            .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        for (int z = 1; z <= rotors; z++)
            helper.setBlock(controller.south(z), CrystalnexusModBlocks.INDUSTRIAL_TURBINE_ROTOR.get());
        helper.setBlock(controller.west(), CrystalnexusModBlocks.MACHINE_FLUID_INPUT.get());
        helper.setBlock(controller.east(), CrystalnexusModBlocks.MULTIBLOCK_FLUID_OUTPUT.get());
        helper.setBlock(controller.above(), CrystalnexusModBlocks.MACHINE_ENERGY_OUTPUT.get());
    }

    private static IFluidHandler fluid(GameTestHelper helper, BlockPos pos, Direction side) {
        return java.util.Objects.requireNonNull(helper.getLevel().getCapability(
            Capabilities.FluidHandler.BLOCK, helper.absolutePos(pos), side));
    }

    private static IEnergyStorage energy(GameTestHelper helper, BlockPos pos, Direction side) {
        return java.util.Objects.requireNonNull(helper.getLevel().getCapability(
            Capabilities.EnergyStorage.BLOCK, helper.absolutePos(pos), side));
    }

    private static void charge(IEnergyStorage storage, int amount) {
        while (storage.getEnergyStored() < amount)
            if (storage.receiveEnergy(amount - storage.getEnergyStored(), false) <= 0)
                throw new IllegalStateException("Test energy storage cannot accept FE");
    }

    private static int move(IFluidHandler source, IFluidHandler destination, int amount) {
        FluidStack offer = source.drain(amount, SIMULATE);
        int accepted = destination.fill(offer, SIMULATE);
        if (accepted <= 0) return 0;
        return destination.fill(source.drain(accepted, EXECUTE), EXECUTE);
    }

    private static void tick(IndustrialPlantBlockEntity plant, int ticks) {
        for (int i = 0; i < ticks; i++) plant.serverTick();
    }
}
