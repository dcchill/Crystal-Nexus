package net.crystalnexus.gametest;

import net.crystalnexus.block.IndustrialFluidPumpBlock;
import net.crystalnexus.block.entity.IndustrialFluidPumpBlockEntity;
import net.crystalnexus.block.entity.PipeJunctionBlockEntity;
import net.crystalnexus.block.entity.PipeStraightBlockEntity;
import net.crystalnexus.drone.DroneMode;
import net.crystalnexus.drone.DroneNode;
import net.crystalnexus.drone.DroneNodeSettings;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModEntities;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.util.IndustrialHardwareState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("crystalnexus_fluid")
@PrefixGameTestTemplate(false)
public final class IndustrialFluidLogisticsGameTests {
    private static final IFluidHandler.FluidAction EXECUTE = IFluidHandler.FluidAction.EXECUTE;
    private static final IFluidHandler.FluidAction SIMULATE = IFluidHandler.FluidAction.SIMULATE;

    private IndustrialFluidLogisticsGameTests() {}

    @GameTest(template = "zero_point")
    public static void pressureAndCorrosionRatingsApplyAlongWholeRoute(GameTestHelper helper) {
        BlockPos inlet = new BlockPos(2, 4, 2);
        BlockPos middle = inlet.east();
        BlockPos outlet = middle.east();
        helper.setBlock(inlet, CrystalnexusModBlocks.PIPE_STRAIGHT.get());
        helper.setBlock(middle, CrystalnexusModBlocks.COPPER_FLUID_PIPE.get());
        helper.setBlock(outlet, CrystalnexusModBlocks.PIPE_JUNCTION.get());
        FluidStack pressure = new FluidStack(CrystalnexusModFluids.HIGH_PRESSURE_STEAM.get(), 5_000);
        FluidStack acid = new FluidStack(CrystalnexusModFluids.SULFURIC_ACID.get(), 5_000);
        IFluidHandler input = fluid(helper, inlet, Direction.WEST);
        helper.assertTrue(input.fill(pressure, SIMULATE) == 0 && input.fill(acid, SIMULATE) == 0,
            "A copper bottleneck must reject both pressurized steam and corrosive fluid");
        helper.assertTrue(input.fill(new FluidStack(Fluids.WATER, 5_000), SIMULATE) == 1_250,
            "Copper must still transport permitted fluids at its rated amount");
        helper.setBlock(middle, CrystalnexusModBlocks.FERROSTEEL_FLUID_PIPE.get());
        int steamAccepted = input.fill(pressure, SIMULATE);
        int acidAccepted = input.fill(acid, SIMULATE);
        helper.assertTrue(steamAccepted == 5_000 && acidAccepted == 5_000,
            "A sealed route must accept both fluids at the weakest sealed segment capacity (steam " + steamAccepted
            + ", acid " + acidAccepted + ", " + helper.getBlockState(middle) + ")");
        helper.assertTrue(input.fill(pressure, EXECUTE) == 5_000, "Pressure-rated route must accept real steam");
        PipeStraightBlockEntity pipe = helper.getBlockEntity(inlet);
        pipe.serverTick();
        pipe.serverTick();
        PipeJunctionBlockEntity sink = helper.getBlockEntity(outlet);
        helper.assertTrue(sink.getFluidTank().getFluidAmount() == 5_000 && sink.getFluidTank().getFluid().is(CrystalnexusModFluids.HIGH_PRESSURE_STEAM.get()),
            "A sealed route must deliver the full quantity and exact fluid");
        helper.assertTrue(pipe.flowLastSecond() == 5_000 && ((PipeStraightBlockEntity) helper.getBlockEntity(middle)).flowLastSecond() == 5_000,
            "Flow measurement must count completed movement along each segment");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void sharedSegmentsHaveOneBudgetAcrossSources(GameTestHelper helper) {
        BlockPos trunk = new BlockPos(4, 4, 4);
        BlockPos west = trunk.west();
        BlockPos north = trunk.north();
        BlockPos sinkPos = trunk.east();
        helper.setBlock(west.west(), CrystalnexusModBlocks.PIPE_JUNCTION.get());
        helper.setBlock(north.north(), CrystalnexusModBlocks.PIPE_JUNCTION.get());
        helper.setBlock(west, CrystalnexusModBlocks.PIPE_STRAIGHT.get());
        helper.setBlock(north, CrystalnexusModBlocks.PIPE_STRAIGHT.get());
        helper.setBlock(trunk, CrystalnexusModBlocks.COPPER_FLUID_PIPE.get());
        helper.setBlock(sinkPos, CrystalnexusModBlocks.PIPE_JUNCTION.get());
        PipeStraightBlockEntity first = helper.getBlockEntity(west);
        PipeStraightBlockEntity second = helper.getBlockEntity(north);
        first.cycleSideMode(Direction.WEST);
        second.cycleSideMode(Direction.NORTH);
        PipeJunctionBlockEntity sourceA = helper.getBlockEntity(west.west());
        PipeJunctionBlockEntity sourceB = helper.getBlockEntity(north.north());
        PipeJunctionBlockEntity sink = helper.getBlockEntity(sinkPos);
        sourceA.getFluidTank().fill(new FluidStack(Fluids.WATER, 2_000), EXECUTE);
        sourceB.getFluidTank().fill(new FluidStack(Fluids.WATER, 2_000), EXECUTE);
        for (int i = 0; i < 3; i++) {
            first.serverTick();
            second.serverTick();
        }
        helper.assertTrue(sink.getFluidTank().getFluidAmount() == 1_250,
            "Two source transfers completing in the same tick must share the copper segment limit");
        helper.assertTrue(sourceA.getFluidTank().getFluidAmount() + sourceB.getFluidTank().getFluidAmount() == 2_750,
            "The stalled source must retain the remaining fluid");
        helper.runAfterDelay(1, () -> {
            second.serverTick();
            helper.assertTrue(sink.getFluidTank().getFluidAmount() == 2_500,
                "A new tick must restore the shared segment allowance");
            helper.succeed();
        });
    }

    @GameTest(template = "zero_point")
    public static void acceptedFluidSurvivesReloadBrokenRouteAndDismantling(GameTestHelper helper) {
        BlockPos inlet = new BlockPos(2, 4, 2);
        BlockPos middle = inlet.east();
        BlockPos outlet = middle.east();
        helper.setBlock(inlet, CrystalnexusModBlocks.PIPE_STRAIGHT.get());
        helper.setBlock(middle, CrystalnexusModBlocks.PIPE_STRAIGHT.get());
        helper.setBlock(outlet, CrystalnexusModBlocks.PIPE_JUNCTION.get());
        PipeStraightBlockEntity pipe = helper.getBlockEntity(inlet);
        PipeJunctionBlockEntity sink = helper.getBlockEntity(outlet);
        helper.assertTrue(fluid(helper, inlet, Direction.WEST).fill(new FluidStack(Fluids.WATER, 2_000), EXECUTE) == 2_000,
            "A pushed transfer must be accepted before delivery");
        var registry = helper.getLevel().registryAccess();
        var saved = pipe.saveWithFullMetadata(registry);
        pipe.loadWithComponents(saved, registry);
        pipe.serverTick();
        helper.setBlock(middle, Blocks.AIR);
        pipe.serverTick();
        helper.assertTrue(sink.getFluidTank().isEmpty(), "A broken route must not teleport fluid");
        ItemStack packed = new ItemStack(CrystalnexusModBlocks.PIPE_STRAIGHT.get());
        IndustrialHardwareState.preserve(pipe, packed);
        helper.setBlock(inlet, Blocks.AIR);
        helper.setBlock(inlet, CrystalnexusModBlocks.PIPE_STRAIGHT.get());
        BlockItem.updateCustomBlockEntityTag(helper.getLevel(), null, helper.absolutePos(inlet), packed);
        helper.setBlock(middle, CrystalnexusModBlocks.PIPE_STRAIGHT.get());
        PipeStraightBlockEntity restored = helper.getBlockEntity(inlet);
        for (int i = 0; i < 4; i++) restored.serverTick();
        helper.assertTrue(sink.getFluidTank().getFluidAmount() == 2_000,
            "Queued fluid must survive save-reload, a disconnected route, and portable block recovery without duplication (sink "
            + sink.getFluidTank().getFluidAmount() + ", " + restored.flowStatus() + ")");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void oldCopperPipeCanFlushGrandfatheredChemicalResidue(GameTestHelper helper) {
        BlockPos inlet = new BlockPos(2, 4, 2);
        BlockPos outlet = inlet.east(2);
        helper.setBlock(inlet, CrystalnexusModBlocks.COPPER_FLUID_PIPE.get());
        helper.setBlock(inlet.east(), CrystalnexusModBlocks.PIPE_STRAIGHT.get());
        helper.setBlock(outlet, CrystalnexusModBlocks.PIPE_JUNCTION.get());
        PipeStraightBlockEntity pipe = helper.getBlockEntity(inlet);
        var registry = helper.getLevel().registryAccess();
        var tag = pipe.saveWithFullMetadata(registry);
        FluidStack oldAcid = new FluidStack(CrystalnexusModFluids.SULFURIC_ACID.get(), 1_000);
        tag.put("legacyFluid", oldAcid.save(registry));
        pipe.loadWithComponents(tag, registry);
        for (int i = 0; i < 3; i++) pipe.serverTick();
        PipeJunctionBlockEntity sink = helper.getBlockEntity(outlet);
        helper.assertTrue(sink.getFluidTank().getFluidAmount() == 1_000 && sink.getFluidTank().getFluid().is(CrystalnexusModFluids.SULFURIC_ACID.get()),
            "A pipe must flush incompatible fluid that was already in its old saved tank");
        helper.assertTrue(fluid(helper, inlet, Direction.WEST).fill(oldAcid, SIMULATE) == 0,
            "The migration must not permit additional corrosive fluid to enter copper");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void poweredPumpRegulatesBothCapabilityAndActiveTransfer(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 4, 4);
        helper.setBlock(pos, CrystalnexusModBlocks.AZURINE_FLUID_PUMP.get().defaultBlockState().setValue(IndustrialFluidPumpBlock.FACING, Direction.EAST));
        helper.setBlock(pos.west(), CrystalnexusModBlocks.PIPE_JUNCTION.get());
        helper.setBlock(pos.east(), CrystalnexusModBlocks.PIPE_JUNCTION.get());
        IndustrialFluidPumpBlockEntity pump = helper.getBlockEntity(pos);
        PipeJunctionBlockEntity source = helper.getBlockEntity(pos.west());
        PipeJunctionBlockEntity sink = helper.getBlockEntity(pos.east());
        source.getFluidTank().fill(new FluidStack(Fluids.WATER, 3_500), EXECUTE);
        pump.energy().receiveEnergy(1_000, false);
        helper.assertTrue(fluid(helper, pos, Direction.NORTH).fill(new FluidStack(Fluids.WATER, 100), EXECUTE) == 0
            && fluid(helper, pos, Direction.EAST).fill(new FluidStack(Fluids.WATER, 100), EXECUTE) == 0,
            "Only a rear-facing handler may accept fluid");
        pump.serverTick();
        pump.serverTick();
        helper.assertTrue(sink.getFluidTank().getFluidAmount() == 1_250 && source.getFluidTank().getFluidAmount() == 2_250
            && pump.energy().getEnergyStored() == 875 && fluid(helper, pos, Direction.EAST).drain(100, EXECUTE).isEmpty(),
            "Repeated active and passive calls must share both pump budgets and debit only delivered fluid");
        helper.setBlock(pos.north(), Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(sink.getFluidTank().getFluidAmount() == 1_250 && pump.energy().getEnergyStored() == 875,
                "Redstone must shut off the regulator without spending energy");
            helper.setBlock(pos.north(), Blocks.AIR);
            helper.runAfterDelay(1, () -> {
                pump.serverTick();
                helper.assertTrue(sink.getFluidTank().getFluidAmount() == 2_500 && pump.energy().getEnergyStored() == 750,
                    "Removing redstone must restore flow at the configured rate");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "zero_point", timeoutTicks = 40)
    public static void hydraulicResearchRequiresMeasuredPressureAndCorrosion(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 4, 4);
        helper.setBlock(pos, CrystalnexusModBlocks.AZURINE_FLUID_PUMP.get().defaultBlockState().setValue(IndustrialFluidPumpBlock.FACING, Direction.EAST));
        IndustrialFluidPumpBlockEntity pump = helper.getBlockEntity(pos);
        pump.cycleRate();
        pump.energy().receiveEnergy(4_000, false);
        IFluidHandler input = fluid(helper, pos, Direction.WEST);
        IFluidHandler output = fluid(helper, pos, Direction.EAST);
        helper.assertTrue(pump.rate() == 5_000 && !pump.claimCalibration(), "An unused pump must have no research data");
        for (int i = 0; i < 8; i++) {
            final int sample = i;
            helper.runAtTickTime(i + 2, () -> {
                FluidStack stack = new FluidStack(sample < 4 ? CrystalnexusModFluids.HIGH_PRESSURE_STEAM.get() : CrystalnexusModFluids.SULFURIC_ACID.get(), 4_000);
                helper.assertTrue(input.fill(stack, EXECUTE) == 4_000 && output.drain(stack, SIMULATE).getAmount() == 4_000,
                    "A calibration setup must be able to handle the chosen sample fluid");
                helper.assertTrue(!pump.claimCalibration(), "Filling and simulated transfers must not produce research data");
                helper.assertTrue(output.drain(stack, EXECUTE).getAmount() == 4_000,
                    "A calibration sample must actually leave the pump");
                if (sample == 3) {
                    var registry = helper.getLevel().registryAccess();
                    pump.loadWithComponents(pump.saveWithFullMetadata(registry), registry);
                    helper.assertTrue(!pump.claimCalibration(), "Pressure samples alone must not unlock the report");
                }
                if (sample == 7) {
                    var player = helper.makeMockPlayer(GameType.SURVIVAL);
                    var paper = new ItemStack(Items.PAPER, 2);
                    player.setItemInHand(InteractionHand.MAIN_HAND, paper);
                    BlockPos absolute = helper.absolutePos(pos);
                    BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false);
                    helper.getBlockState(pos).useItemOn(paper, helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
                    helper.assertTrue(pump.energy().getEnergyStored() == 800 && paper.getCount() == 1
                        && player.getInventory().contains(new ItemStack(CrystalnexusModItems.HYDRAULIC_CALIBRATION_REPORT.get()))
                        && !pump.claimCalibration(), "Both measured samples must consume exact FE, survive reload and create a single report");
                    for (String recipe : new String[]{"azurine_fluid_pump_recipe", "ferrosteel_fluid_pump_recipe", "ferrosteel_fluid_pipe_recipe"}) {
                        helper.assertTrue(helper.getLevel().getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("crystalnexus", recipe)).isPresent(),
                            "Missing industrial fluid recipe " + recipe);
                    }
                    helper.assertTrue(!new ItemStack(CrystalnexusModItems.HYDRAULIC_CALIBRATION_REPORT.get()).isEmpty(),
                        "The research report must be a registered manufacturing component");
                    helper.succeed();
                }
            });
        }
    }

    @GameTest(template = "zero_point")
    public static void lunaReadsFlowAndRegulatesRatedPumps(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 4, 4);
        helper.setBlock(pos, CrystalnexusModBlocks.FERROSTEEL_FLUID_PUMP.get().defaultBlockState().setValue(IndustrialFluidPumpBlock.FACING, Direction.EAST));
        IndustrialFluidPumpBlockEntity pump = helper.getBlockEntity(pos);
        pump.energy().receiveEnergy(100, false);
        fluid(helper, pos, Direction.WEST).fill(new FluidStack(Fluids.WATER, 500), EXECUTE);
        fluid(helper, pos, Direction.EAST).drain(500, EXECUTE);
        var drone = CrystalnexusModEntities.UNIVERSAL_DRONE.get().create(helper.getLevel());
        drone.owner = java.util.UUID.randomUUID();
        drone.mode = DroneMode.FLUID_TRANSPORT;
        drone.setPos(Vec3.atCenterOf(pump.getBlockPos().above()));
        var inspection = DroneNode.FLUID_FLOW.create(1, 0, 0);
        var adjustment = DroneNode.SET_PUMP_RATE.create(2, 0, 0);
        BlockPos absolute = pump.getBlockPos();
        for (var node : java.util.List.of(inspection, adjustment))
            node.parameters.putIntArray("pos", new int[]{absolute.getX(), absolute.getY(), absolute.getZ()});
        inspection.parameters.putString("operator", ">=");
        inspection.parameters.putDouble("value", 500);
        adjustment.parameters.putDouble("value", 10_000);
        int charge = drone.battery.getEnergyStored();
        helper.assertTrue(DroneNodeSettings.condition(DroneNode.FLUID_FLOW)
            && drone.runtime.actions.step(DroneNode.FLUID_FLOW, inspection) == 0,
            "LUNA must read a real delivered flow measurement");
        inspection.parameters.putDouble("value", 501);
        helper.assertTrue(drone.runtime.actions.step(DroneNode.FLUID_FLOW, inspection) == 1,
            "LUNA must branch false when the measured flow is below its threshold");
        helper.assertTrue(drone.runtime.actions.step(DroneNode.SET_PUMP_RATE, adjustment) == 0
            && pump.rate() == 10_000 && drone.battery.getEnergyStored() == charge - 20,
            "LUNA must configure the selected pump at its supported rating and pay the action cost");
        adjustment.parameters.putDouble("value", 2_000);
        helper.assertTrue(drone.runtime.actions.step(DroneNode.SET_PUMP_RATE, adjustment) == 2
            && pump.rate() == 10_000 && drone.battery.getEnergyStored() == charge - 20,
            "Invalid rate commands must fail without changing the pump or spending power");
        helper.succeed();
    }

    private static IFluidHandler fluid(GameTestHelper helper, BlockPos pos, Direction face) {
        return helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(pos), face);
    }
}
