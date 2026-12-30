package net.crystalnexus.gametest;

import net.crystalnexus.block.entity.FluidChemicalReactionChamberBlockEntity;
import net.crystalnexus.block.entity.ReactorComputerBlockEntity;
import net.crystalnexus.block.entity.ReactorControlRodBlockEntity;
import net.crystalnexus.block.entity.ReactorCoreBlockEntity;
import net.crystalnexus.block.entity.ShieldedWasteDrumBlockEntity;
import net.crystalnexus.block.entity.ReactorSafetyControllerBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModDataComponents;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.procedures.FluidChemicalReactionChamberOnTickUpdateProcedure;
import net.crystalnexus.radiation.RadiationScan;
import net.crystalnexus.reactor.ReactorBalance;
import net.crystalnexus.reactor.ReactorPlanner;
import net.crystalnexus.reactor.ReactorSimulation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;

@GameTestHolder("crystalnexus_nuclear")
@PrefixGameTestTemplate(false)
public final class NuclearLifecycleGameTests {
    private static final BlockPos CONTROLLER = new BlockPos(2, 2, 1);
    private static final BlockPos COOLANT_PORT = new BlockPos(5, 2, 3);
    private static final BlockPos FLUX_PORT = new BlockPos(2, 5, 2);

    @GameTest(template = "zero_point", timeoutTicks = 100)
    public static void independentSafetyControllerTripsAndFeedsActualCoolantHatch(GameTestHelper helper) {
        ReactorComputerBlockEntity computer = reactor(helper, false);
        var layout = computer.getCachedLayout();
        BlockPos port = layout.fluidInputs().getFirst();
        BlockPos outside = null;
        for (Direction direction : Direction.values()) {
            BlockPos candidate = port.relative(direction);
            if (candidate.getX() < layout.minBounds().getX() || candidate.getX() > layout.maxBounds().getX()
                || candidate.getY() < layout.minBounds().getY() || candidate.getY() > layout.maxBounds().getY()
                || candidate.getZ() < layout.minBounds().getZ() || candidate.getZ() > layout.maxBounds().getZ()) {
                outside = candidate;
                break;
            }
        }
        helper.assertTrue(outside != null, "The test reactor must expose a physical coolant input");
        helper.getLevel().setBlockAndUpdate(outside, CrystalnexusModBlocks.REACTOR_SAFETY_CONTROLLER.get().defaultBlockState());
        ReactorSafetyControllerBlockEntity safety = (ReactorSafetyControllerBlockEntity) helper.getLevel().getBlockEntity(outside);
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var destination = new net.crystalnexus.item.LinkCardData.Destination(computer.getBlockPos(),
            helper.getLevel().dimension().location().toString(), Direction.UP, "crystalnexus:reactor_computer");
        helper.assertTrue(safety.link(player, destination, false).startsWith("Safety controller linked"),
            "The safety controller must link to the formed reactor");
        safety.fluid().fill(new FluidStack(Fluids.WATER, 8000), EXECUTE);
        computer.getFluidTank().setFluid(FluidStack.EMPTY);
        computer.getPersistentData().putDouble("heat", 1000);
        safety.serverTick();
        helper.assertTrue(safety.tripped() && safety.alarm() && computer.isScrammed()
            && computer.getFluidTank().getFluidAmount() == 1000 && safety.fluid().getFluidInTank(0).getAmount() == 7000,
            "Independent overtemperature protection must latch SCRAM and inject exactly one real coolant transfer");
        safety.serverTick();
        helper.assertTrue(computer.getFluidTank().getFluidAmount() == 1000, "Repeated calls in a game tick must share the reserve rate");
        helper.assertTrue(safety.adjustOrReset().contains("requires"), "A hot reactor must reject safety reset");
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(safety.deliveredTestVolume() == ReactorSafetyControllerBlockEntity.TEST_VOLUME
                && computer.isScrammed(), "Emergency coolant must continue through the bound hatch during shutdown");
            var registry = helper.getLevel().registryAccess();
            safety.loadWithComponents(safety.saveWithFullMetadata(registry), registry);
            helper.assertTrue(safety.tripped() && safety.deliveredTestVolume() == ReactorSafetyControllerBlockEntity.TEST_VOLUME,
                "The safety trip and evidence must survive unloading and saving");
            computer.getPersistentData().putDouble("heat", ReactorBalance.RESET_TEMPERATURE - 10);
            helper.assertTrue(safety.claimSafetyReport() && !safety.claimSafetyReport(), "A cold demonstrated shutdown allows one safety report");
            helper.assertTrue(safety.adjustOrReset().contains("remains in SCRAM") && computer.isScrammed(),
                "Resetting the protection device must never restart the reactor");
            helper.succeed();
        });
    }

    @GameTest(template = "zero_point")
    public static void pendingWastePreservesBackpressureAndAdvancedShielding(GameTestHelper helper) {
        ReactorComputerBlockEntity computer = reactor(helper, false);
        var data = computer.getPersistentData();
        computer.setItem(2, new ItemStack(CrystalnexusModItems.BLUTONIUM_WASTE.get(), 63));
        data.putInt("pendingWaste", 5);
        tick(helper, computer);
        helper.assertTrue(computer.getItem(2).getCount() == 64 && data.getInt("pendingWaste") == 4
            && data.getDouble("lastFEt") == 0, "A full waste output must stall production and preserve the entire excess batch");
        var registry = helper.getLevel().registryAccess();
        var layout = computer.getCachedLayout();
        computer.loadWithComponents(computer.saveWithFullMetadata(registry), registry);
        helper.assertTrue(computer.getPersistentData().getInt("pendingWaste") == 4, "Pending radioactive waste must persist across reload");
        computer.updateLayoutCache(layout);
        computer.setItem(2, ItemStack.EMPTY);
        tick(helper, computer);
        helper.assertTrue(computer.getItem(2).getCount() == 4 && computer.getPersistentData().getInt("pendingWaste") == 0,
            "The entire queued waste batch must be recovered when the output clears");
        BlockPos source = helper.absolutePos(new BlockPos(1, 8, 1));
        BlockPos target = source.east(2);
        helper.getLevel().setBlockAndUpdate(source.east(), CrystalnexusModBlocks.NEUTRON_SHIELD.get().defaultBlockState());
        helper.assertTrue(Math.abs(RadiationScan.shielding(helper.getLevel(), source, target) - .02) < .0001,
            "Tested neutron shielding must attenuate radiation to two percent through one block");
        computer.getPersistentData().putInt("pendingWaste", 5);
        BlockPos controllerPos = computer.getBlockPos();
        helper.getLevel().removeBlock(controllerPos, false);
        int droppedWaste = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(controllerPos).inflate(1)).stream()
            .filter(entity -> entity.getItem().is(CrystalnexusModItems.BLUTONIUM_WASTE.get()))
            .mapToInt(entity -> entity.getItem().getCount()).sum();
        helper.assertTrue(droppedWaste == 9, "Dismantling must release both stored and pending radioactive waste");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void scramPersistsAndResidualHeatRequiresSafeReset(GameTestHelper helper) {
        ReactorComputerBlockEntity computer = reactor(helper, false);
        var data = computer.getPersistentData();
        data.putDouble("heat", 700);
        computer.getFluidTank().fill(new FluidStack(Fluids.WATER, 16000), EXECUTE);
        tick(helper, computer);
        helper.assertTrue(data.getDouble("lastFEt") > 0 && data.getDouble("decayHeat") > 0, "Running fuel must create power and residual heat");
        computer.scram();
        tick(helper, computer);
        helper.assertTrue(computer.isScrammed() && data.getDouble("lastFEt") == 0 && data.getDouble("heatGenerated") > 0,
            "Manual SCRAM must stop fission and retain residual heat");
        helper.assertTrue(!computer.resetScram(), "Hot reactor must reject reset");
        var saved = computer.saveWithFullMetadata(helper.getLevel().registryAccess());
        var loaded = new ReactorComputerBlockEntity(computer.getBlockPos(), computer.getBlockState());
        loaded.loadAdditional(saved, helper.getLevel().registryAccess());
        helper.assertTrue(loaded.isScrammed() && loaded.getPersistentData().getDouble("decayHeat") > 0,
            "Shutdown and decay heat must survive a save roundtrip");
        var rod = computer.getCachedLayout().fuelRods().getFirst();
        var control = (ReactorControlRodBlockEntity) helper.getLevel().getBlockEntity(rod.controlRodPos());
        control.setInsertion(0);
        data.putDouble("heat", ReactorBalance.RESET_TEMPERATURE - 10);
        tick(helper, computer);
        helper.assertTrue(data.getDouble("lastFEt") == 0 && !computer.resetScram(), "Withdrawing one rod cannot bypass the latch");
        computer.scram();
        helper.assertTrue(computer.resetScram(), "Cold reactor with all rods inserted can reset");
        tick(helper, computer);
        helper.assertTrue(data.getDouble("lastFEt") == 0, "Reset alone must leave rods inserted");
        computer.setAllControlRodInsertion(0);
        tick(helper, computer);
        helper.assertTrue(data.getDouble("lastFEt") > 0, "Explicit rod withdrawal can restart after reset");
        data.putDouble("heat", ReactorBalance.SCRAM_TEMPERATURE);
        tick(helper, computer);
        helper.assertTrue(computer.isScrammed() && data.getDouble("maxFEt") == 0, "Automatic overtemperature trip must latch");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void sustainedOverheatDamagesCoreOnlyWhenEnabled(GameTestHelper helper) {
        ReactorComputerBlockEntity computer = reactor(helper, false);
        var data = computer.getPersistentData();
        BlockPos core = computer.getCachedLayout().fuelRods().getFirst().pos();
        var level = helper.getLevel();
        var rule = level.getGameRules().getRule(net.crystalnexus.init.CrystalnexusModGameRules.DISABLE_MELTDOWNS);
        boolean original = rule.get();
        try {
            rule.set(true, level.getServer());
            data.putDouble("heat", 1400);
            data.putDouble("decayHeat", 10);
            for (int i = 0; i < 101; i++) tick(helper, computer);
            helper.assertTrue(level.getBlockState(core).is(CrystalnexusModBlocks.REACTOR_CORE.get()) && computer.isScrammed(),
                "Meltdown gamerule must protect the core while still forcing shutdown");
            rule.set(false, level.getServer());
            tick(helper, computer);
            helper.assertTrue(level.getBlockState(core).is(CrystalnexusModBlocks.RAD_PLACEHOLDER.get())
                    && !computer.getCachedLayout().valid && data.getDouble("maxFEt") == 0,
                "Sustained overheating damages a core, leaves contamination and invalidates the structure");
        } finally {
            rule.set(original, level.getServer());
        }
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void reactorExportsOptionalHotCoolantAndFlux(GameTestHelper helper) {
        ReactorComputerBlockEntity computer = reactor(helper, true);
        IFluidHandler hot = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(COOLANT_PORT), Direction.EAST);
        IFluidHandler flux = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(FLUX_PORT), Direction.UP);
        helper.assertTrue(hot != null && flux != null && hot.getTanks() == 1 && flux.getTanks() == 1, "Optional reactor ports must bind to correct tank");
        computer.getPersistentData().putDouble("heat", 850);
        computer.getFluidTank().fill(new FluidStack(Fluids.WATER, 16000), EXECUTE);
        int before = computer.getFluidTank().getFluidAmount();
        tick(helper, computer);
        int used = before - computer.getFluidTank().getFluidAmount();
        helper.assertTrue(used > 0 && hot.drain(64000, SIMULATE).getAmount() == used
                && hot.getFluidInTank(0).is(CrystalnexusModFluids.HOT_COOLANT.get()), "Recovered heat must conserve water volume");
        helper.assertTrue(flux.getFluidInTank(0).is(CrystalnexusModFluids.NEUTRON_FLUX.get())
            && computer.getPersistentData().getDouble("lastIrradiationFE") == flux.getFluidInTank(0).getAmount() * ReactorBalance.IRRADIATION_FE_PER_MB,
            "Irradiation must consume part of the generated FE");
        helper.assertTrue(flux.fill(new FluidStack(Fluids.WATER, 250), SIMULATE) == 0, "Hatch cannot accept fluids");
        var output = computer.multiblockFluidOutput(helper.absolutePos(COOLANT_PORT));
        output.fill(new FluidStack(CrystalnexusModFluids.HOT_COOLANT.get(), 64000), EXECUTE);
        before = computer.getFluidTank().getFluidAmount();
        tick(helper, computer);
        helper.assertTrue(computer.getFluidTank().getFluidAmount() == before, "Backed-up coolant must prevent further water consumption");
        helper.assertTrue(hot.drain(1000, EXECUTE).getAmount() == 1000, "Hot coolant can be drained from the real output port");
        tick(helper, computer);
        helper.assertTrue(computer.getFluidTank().getFluidAmount() < before, "Free output capacity restores cooling");
        computer.scram();
        int storedFlux = flux.getFluidInTank(0).getAmount();
        tick(helper, computer);
        helper.assertTrue(flux.getFluidInTank(0).getAmount() == storedFlux, "A stopped reactor cannot create more neutron flux");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void coolingAndReprocessingPreserveOriginAndProduceWaste(GameTestHelper helper) {
        BlockPos corePos = new BlockPos(1, 1, 1);
        helper.setBlock(corePos, CrystalnexusModBlocks.REACTOR_CORE.get());
        ReactorCoreBlockEntity core = helper.getBlockEntity(corePos);
        ItemStack fuel = new ItemStack(CrystalnexusModItems.AZURINE_FUEL_CELL.get());
        core.setItem(0, fuel);
        core.addWear(0, fuel.getMaxDamage());
        ItemStack spent = core.getItem(0).copy();
        ResourceLocation origin = ResourceLocation.parse("crystalnexus:azurine_fuel_cell");
        helper.assertTrue(spent.is(CrystalnexusModItems.SPENT_REACTOR_CELL.get())
                && origin.equals(spent.get(CrystalnexusModDataComponents.SPENT_FUEL_ORIGIN.get())), "Spent cells record original fuel");
        BlockPos pos = new BlockPos(3, 1, 1);
        helper.setBlock(pos, CrystalnexusModBlocks.FLUID_CHEMICAL_REACTION_CHAMBER.get());
        FluidChemicalReactionChamberBlockEntity chamber = helper.getBlockEntity(pos);
        chamber.setItem(0, spent);
        chamber.getTank(0).fill(new FluidStack(Fluids.WATER, 250), EXECUTE);
        process(helper, chamber);
        ItemStack cooled = chamber.getItem(2).copy();
        helper.assertTrue(cooled.is(CrystalnexusModItems.COOLED_REACTOR_CELL.get())
                && origin.equals(cooled.get(CrystalnexusModDataComponents.SPENT_FUEL_ORIGIN.get()))
                && chamber.getTank(2).getFluid().is(CrystalnexusModFluids.HOT_COOLANT.get()), "Cooling preserves fuel provenance and exports hot coolant");
        chamber.setItem(2, ItemStack.EMPTY);
        chamber.getTank(2).drain(1000, EXECUTE);
        chamber.setItem(0, cooled.copyWithCount(3));
        chamber.getTank(0).fill(new FluidStack(CrystalnexusModFluids.SULFURIC_ACID.get(), 750), EXECUTE);
        process(helper, chamber);
        helper.assertTrue(chamber.getItem(2).is(CrystalnexusModItems.FISSILE_AZURINE_INGOT.get())
                && chamber.getItem(0).isEmpty() && chamber.getTank(2).getFluidAmount() == 750
                && chamber.getTank(2).getFluid().is(CrystalnexusModFluids.RADIOACTIVE_SLURRY.get()), "Three spent azurine cells must yield one recovered ingot and slurry");
        chamber.purge(2);
        helper.assertTrue(chamber.getTank(2).getFluidAmount() == 750, "Radioactive slurry must be treated or extracted instead of purged");
        BlockPos refineryPos = new BlockPos(5, 1, 1);
        helper.setBlock(refineryPos, CrystalnexusModBlocks.REFINERY.get());
        net.crystalnexus.block.entity.RefineryBlockEntity refinery = helper.getBlockEntity(refineryPos);
        refinery.getTank(0).fill(new FluidStack(CrystalnexusModFluids.RADIOACTIVE_SLURRY.get(), 250), EXECUTE);
        refinery.purge(0);
        helper.assertTrue(refinery.getTank(0).getFluidAmount() == 250
                && RadiationScan.containerStrength(helper.getLevel(), refinery) > 0,
            "Transferring waste to a refinery cannot bypass disposal or radiation");
        FluidStack slurry = chamber.getTank(2).drain(250, EXECUTE);
        chamber.getTank(0).fill(slurry, EXECUTE);
        chamber.getTank(2).drain(1000, EXECUTE);
        chamber.setItem(2, ItemStack.EMPTY);
        chamber.setItem(0, new ItemStack(Items.GLASS));
        process(helper, chamber);
        helper.assertTrue(chamber.getItem(2).is(CrystalnexusModItems.VITRIFIED_NUCLEAR_WASTE.get()),
            "Glass immobilizes radioactive slurry into solid waste");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void allFuelVariantsHaveTypedRecyclingRecipes(GameTestHelper helper) {
        var registry = helper.getLevel().getRecipeManager();
        for (String kind : new String[] {"blutonium", "pure_blutonium", "overtonium", "azurine", "chlorophyte", "dark_matter", "neutronic_redstone"}) {
            var cool = (net.crystalnexus.jei_recipes.FluidChemicalReactionRecipe) registry
                .byKey(ResourceLocation.parse("crystalnexus:fluid_chemical_reaction_cool_" + kind + "_fuel")).orElseThrow().value();
            var reprocess = (net.crystalnexus.jei_recipes.FluidChemicalReactionRecipe) registry
                .byKey(ResourceLocation.parse("crystalnexus:fluid_chemical_reaction_reprocess_" + kind + "_fuel")).orElseThrow().value();
            var spent = new ItemStack(CrystalnexusModItems.SPENT_REACTOR_CELL.get());
            var origin = ResourceLocation.parse("crystalnexus:" + kind + "_fuel_cell");
            spent.set(CrystalnexusModDataComponents.SPENT_FUEL_ORIGIN.get(), origin);
            var cooled = cool.itemOutput().orElseThrow();
            helper.assertTrue(cool.itemInput(0).orElseThrow().test(spent)
                    && origin.equals(cooled.get(CrystalnexusModDataComponents.SPENT_FUEL_ORIGIN.get()))
                    && reprocess.itemInput(0).orElseThrow().test(cooled)
                    && reprocess.itemInputCount(0) == ("dark_matter".equals(kind) ? 12 : 3)
                    && reprocess.fluidOutput().orElseThrow().fluid().equals(ResourceLocation.parse("crystalnexus:radioactive_slurry")),
                "Every fuel must have a typed cooling and waste-producing recovery path: " + kind);
        }
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void legacySpentCellStillCools(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, CrystalnexusModBlocks.FLUID_CHEMICAL_REACTION_CHAMBER.get());
        FluidChemicalReactionChamberBlockEntity chamber = helper.getBlockEntity(pos);
        chamber.setItem(0, new ItemStack(CrystalnexusModItems.SPENT_REACTOR_CELL.get()));
        chamber.getTank(0).fill(new FluidStack(Fluids.WATER, 250), EXECUTE);
        process(helper, chamber);
        helper.assertTrue(chamber.getItem(2).is(CrystalnexusModItems.COOLED_REACTOR_CELL.get())
                && ResourceLocation.parse("crystalnexus:blutonium_fuel_cell").equals(chamber.getItem(2).get(CrystalnexusModDataComponents.SPENT_FUEL_ORIGIN.get())),
            "Existing component-less spent cells must retain a recycling route");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void concreteAndDrumAttenuateRadiation(GameTestHelper helper) {
        BlockPos source = new BlockPos(2, 2, 2), wall = source.east(), target = source.east(3);
        helper.setBlock(source, Blocks.BARREL);
        helper.setBlock(wall, Blocks.AIR);
        helper.setBlock(source.east(2), Blocks.AIR);
        var barrel = (net.minecraft.world.Container) helper.getBlockEntity(source);
        barrel.setItem(0, new ItemStack(CrystalnexusModItems.SPENT_REACTOR_CELL.get(), 16));
        var level = helper.getLevel();
        var exposed = RadiationScan.sample(level, helper.absolutePos(target));
        helper.assertTrue(exposed.total() > 10 && helper.absolutePos(source).equals(exposed.strongestPos()), "Hot inventory must register as a radiation source");
        helper.setBlock(wall, CrystalnexusModBlocks.REINFORCED_CONCRETE.get());
        var shielded = RadiationScan.sample(level, helper.absolutePos(target));
        helper.assertTrue(shielded.total() < exposed.total() * .2, "Concrete attenuates the actual field");
        barrel.clearContent();
        helper.setBlock(source, CrystalnexusModBlocks.SHIELDED_WASTE_DRUM.get());
        helper.setBlock(wall, Blocks.AIR);
        ShieldedWasteDrumBlockEntity drum = helper.getBlockEntity(source);
        var handler = level.getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(source), Direction.UP);
        helper.assertTrue(handler.insertItem(0, new ItemStack(CrystalnexusModItems.SPENT_REACTOR_CELL.get(), 16), false).isEmpty(),
            "Waste drum supports automated insertion");
        var saved = drum.saveWithFullMetadata(level.registryAccess());
        var restored = new ShieldedWasteDrumBlockEntity(drum.getBlockPos(), drum.getBlockState());
        restored.loadAdditional(saved, level.registryAccess());
        helper.assertTrue(restored.getItem(0).getCount() == 16, "Waste storage contents must persist");
        helper.assertTrue(RadiationScan.sample(level, helper.absolutePos(target)).total() < exposed.total() * .01,
            "Waste drum suppresses stored radioactive emissions");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void radiationDoseRecoversGraduallyAndAccumulatesWhileExposed(GameTestHelper helper) {
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.tickCount = 20;
        var data = player.getPersistentData();
        data.putDouble(net.crystalnexus.radiation.RadiationLogic.DOSE_TAG, 1500);
        data.putLong(net.crystalnexus.radiation.RadiationLogic.LAST_EXPOSURE_TICK_TAG, helper.getLevel().getGameTime() - 100);
        net.crystalnexus.procedures.TimeSickDegradeProcedure.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
        helper.assertTrue(data.getDouble(net.crystalnexus.radiation.RadiationLogic.DOSE_TAG) == 1490,
            "The legacy player tick must use gradual recovery even without a sickness effect");
        data.putDouble(net.crystalnexus.radiation.RadiationLogic.DOSE_TAG, 100);
        net.crystalnexus.radiation.RadiationLogic.expose(player, 20);
        net.crystalnexus.procedures.TimeSickDegradeProcedure.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
        helper.assertTrue(data.getDouble(net.crystalnexus.radiation.RadiationLogic.DOSE_TAG) == 100,
            "Active radiation exposure must prevent passive recovery");
        net.crystalnexus.procedures.RadiationSicknessOnEffectActiveTickProcedure.execute(helper.getLevel(), player);
        helper.assertTrue(data.getDouble(net.crystalnexus.radiation.RadiationLogic.DOSE_TAG) == 102,
            "Ongoing radiation sickness must accumulate the sampled exposure dose");
        helper.succeed();
    }

    private static ReactorComputerBlockEntity reactor(GameTestHelper helper, boolean outputs) {
        byte[] columns = new byte[9];
        java.util.Arrays.fill(columns, (byte) 4);
        columns[4] = 0;
        var build = ReactorPlanner.fromColumns(5, columns);
        for (var entry : build.blocks().entrySet()) helper.setBlock(entry.getKey().offset(1, 1, 1), entry.getValue());
        if (outputs) {
            helper.setBlock(COOLANT_PORT, CrystalnexusModBlocks.MULTIBLOCK_FLUID_OUTPUT.get());
            helper.setBlock(FLUX_PORT, CrystalnexusModBlocks.MULTIBLOCK_FLUID_OUTPUT.get());
        }
        ReactorComputerBlockEntity computer = helper.getBlockEntity(CONTROLLER);
        ReactorComputerBlockEntity.tick(helper.getLevel(), computer.getBlockPos(), computer.getBlockState(), computer);
        helper.assertTrue(computer.getCachedLayout().valid, "Reactor must form with optional ports");
        for (var rod : computer.getCachedLayout().fuelRods()) {
            ReactorCoreBlockEntity core = (ReactorCoreBlockEntity) helper.getLevel().getBlockEntity(rod.pos());
            for (int slot = 0; slot < 3; slot++) core.setItem(slot, new ItemStack(CrystalnexusModItems.BLUTONIUM_FUEL_CELL.get()));
        }
        return computer;
    }

    private static void tick(GameTestHelper helper, ReactorComputerBlockEntity computer) {
        ReactorSimulation.tick(helper.getLevel(), computer.getBlockPos(), computer);
    }

    private static void process(GameTestHelper helper, FluidChemicalReactionChamberBlockEntity chamber) {
        for (int i = 0; i < 4; i++) chamber.getEnergyStorage().receiveEnergy(4096, false);
        for (int i = 0; i < 100; i++)
            FluidChemicalReactionChamberOnTickUpdateProcedure.execute(helper.getLevel(), chamber.getBlockPos());
    }
}
