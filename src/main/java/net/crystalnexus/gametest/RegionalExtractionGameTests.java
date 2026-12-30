package net.crystalnexus.gametest;

import net.crystalnexus.block.entity.FluidChemicalReactionChamberBlockEntity;
import net.crystalnexus.block.entity.NodeExtractorBlockEntity;
import net.crystalnexus.block.entity.NodeMinerBlockEntity;
import net.crystalnexus.block.entity.PipeJunctionBlockEntity;
import net.crystalnexus.block.entity.PipeStraightBlockEntity;
import net.crystalnexus.block.entity.RadiationMonitorBlockEntity;
import net.crystalnexus.block.entity.RegionalDepositBlockEntity;
import net.crystalnexus.block.entity.ShieldedFluidCaskBlockEntity;
import net.crystalnexus.extraction.DepositKind;
import net.crystalnexus.extraction.NodeExtractionProcess;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.item.CrystalWrenchItem;
import net.crystalnexus.radiation.RadiationScan;
import net.crystalnexus.util.IndustrialHardwareState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("crystalnexus_extraction")
@PrefixGameTestTemplate(false)
public final class RegionalExtractionGameTests {
    private static final IFluidHandler.FluidAction EXECUTE = IFluidHandler.FluidAction.EXECUTE;
    private RegionalExtractionGameTests() {}

    @GameTest(template = "zero_point")
    public static void regionalSurveyIsStableAndWorldgenIsRegistered(GameTestHelper helper) {
        var grade = RegionalDepositBlockEntity.regionalGrade(12345, 7, new BlockPos(-127, -32, 1), DepositKind.COPPER);
        helper.assertTrue(grade == RegionalDepositBlockEntity.regionalGrade(12345, 7, new BlockPos(-1, 40, 127), DepositKind.COPPER),
            "The same region must share its grade regardless of depth or exact coordinates");
        var grades = java.util.EnumSet.noneOf(RegionalDepositBlockEntity.Grade.class);
        for (int i = 0; i < 64; i++)
            grades.add(RegionalDepositBlockEntity.regionalGrade(12345, 7, new BlockPos(i * 128, 0, 0), DepositKind.COPPER));
        helper.assertTrue(grades.size() == 3, "Different regions should expose all three reserve grades");
        for (String name : java.util.List.of("iron_deposit", "copper_deposit", "azurine_deposit", "blutonium_deposit", "oil_reservoir")) {
            var key = ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath("crystalnexus", name + "_gen"));
            helper.assertTrue(helper.getLevel().registryAccess().lookupOrThrow(Registries.PLACED_FEATURE).get(key).isPresent(),
                "Missing geological placement " + name);
        }
        BlockPos pos = new BlockPos(4, 2, 4);
        helper.setBlock(pos, CrystalnexusModBlocks.COPPER_DEPOSIT.get());
        RegionalDepositBlockEntity deposit = helper.getBlockEntity(pos);
        deposit.initialize();
        int reserve = deposit.initialReserve();
        helper.assertTrue(reserve == deposit.remaining() && reserve >= 256 && !CrystalWrenchItem.canPickup(helper.getLevel(), deposit.getBlockPos()),
            "A natural reserve must initialize once and remain anchored to the geology");
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack scanner = new ItemStack(CrystalnexusModItems.ORE_SCANNER.get());
        var scannerPower = scanner.getCapability(Capabilities.EnergyStorage.ITEM);
        scannerPower.receiveEnergy(512, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, scanner);
        BlockPos absolute = helper.absolutePos(pos);
        var hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false);
        helper.assertTrue(scanner.getItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit)).consumesAction()
            && scannerPower.getEnergyStored() == 256 && deposit.survey().contains("Copper / gold"),
            "An actual scanner survey must identify the deposit and debit 256 FE");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void associatedOreAndFiniteReservesCommitTogether(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 3, 4);
        helper.setBlock(pos.below(), CrystalnexusModBlocks.COPPER_DEPOSIT.get());
        helper.setBlock(pos, CrystalnexusModBlocks.NODE_MINER.get());
        RegionalDepositBlockEntity deposit = helper.getBlockEntity(pos.below());
        setReserve(helper, deposit, 2, 768);
        deposit.withdraw(7);
        NodeMinerBlockEntity miner = helper.getBlockEntity(pos);
        miner.setItem(3, new ItemStack(CrystalnexusModItems.AZURINE_EXTRACTION_HEAD.get()));
        miner.setItem(0, new ItemStack(Items.RAW_COPPER, 60));
        miner.setItem(1, new ItemStack(Items.RAW_COPPER, 62));
        miner.setItem(2, new ItemStack(Items.STONE, 64));
        charge(miner.getEnergyStorage(), 10_000);
        miner.getPersistentData().putDouble("progress", 1000);
        NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
        helper.assertTrue(deposit.remaining() == 761 && miner.getEnergyStorage().getEnergyStored() == 10_000
            && miner.getItem(0).getCount() == 60 && miner.getItem(1).getCount() == 62
            && miner.getItem(3).getDamageValue() == 0,
            "A blocked associated ore slot must stall the complete batch without charging, consuming reserve or wearing the head");
        miner.setItem(2, ItemStack.EMPTY);
        NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
        helper.assertTrue(miner.getItem(0).getCount() == 64 && miner.getItem(1).getCount() == 64
            && miner.getItem(2).is(Items.RAW_GOLD) && miner.getItem(2).getCount() == 1
            && deposit.remaining() == 755 && miner.getEnergyStorage().getEnergyStored() == 7_952
            && miner.getItem(3).getDamageValue() == 1, "Rich ore and its deterministic secondary product must commit together");
        var saved = deposit.saveWithFullMetadata(helper.getLevel().registryAccess());
        deposit.loadWithComponents(saved, helper.getLevel().registryAccess());
        helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(pos, CrystalnexusModBlocks.NODE_MINER.get());
        helper.assertTrue(deposit.remaining() == 755 && deposit.grade() == RegionalDepositBlockEntity.Grade.RICH,
            "Save-reload and machine replacement must preserve the finite geological reserve");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void blutoniumRequiresPrecisionHeadAndExhaustsPermanently(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 3, 4);
        helper.setBlock(pos.below(), CrystalnexusModBlocks.BLUTONIUM_DEPOSIT.get());
        helper.setBlock(pos, CrystalnexusModBlocks.NODE_MINER.get());
        RegionalDepositBlockEntity deposit = helper.getBlockEntity(pos.below());
        setReserve(helper, deposit, 0, 1);
        NodeMinerBlockEntity miner = helper.getBlockEntity(pos);
        charge(miner.getEnergyStorage(), 12_000);
        miner.setItem(3, new ItemStack(CrystalnexusModItems.AZURINE_EXTRACTION_HEAD.get()));
        miner.getPersistentData().putDouble("progress", 1000);
        NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
        helper.assertTrue(deposit.remaining() == 1 && miner.getEnergyStorage().getEnergyStored() == 12_000
            && NodeExtractionProcess.status(miner).contains("Ferrosteel"), "Blutonium must reject the inadequate drill head");
        ItemStack head = new ItemStack(CrystalnexusModItems.FERROSTEEL_EXTRACTION_HEAD.get());
        head.setDamageValue(head.getMaxDamage() - 1);
        miner.setItem(3, head);
        NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
        miner.getPersistentData().putDouble("progress", 1000);
        NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
        helper.assertTrue(miner.getItem(0).is(CrystalnexusModItems.RAW_BLUTONIUM.get())
            && miner.getItem(0).getCount() == 1 && miner.getItem(1).is(CrystalnexusModItems.RADIOACTIVE_GANGUE.get())
            && miner.getItem(3).isEmpty() && deposit.remaining() == 0 && deposit.radiationStrength() == 0
            && miner.getEnergyStorage().getEnergyStored() == 7_904, "The final partial batch must debit only its resources, consume the worn head and exhaust the reserve");
        NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
        helper.assertTrue(deposit.remaining() == 0 && miner.getEnergyStorage().getEnergyStored() == 7_904,
            "An exhausted deposit cannot regenerate by changing extraction heads");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void regulatedOilExtractionConservesFluidAndPower(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 3, 4);
        helper.setBlock(pos.below(), CrystalnexusModBlocks.OIL_RESERVOIR.get());
        helper.setBlock(pos, CrystalnexusModBlocks.NODE_EXTRACTOR.get());
        RegionalDepositBlockEntity deposit = helper.getBlockEntity(pos.below());
        setReserve(helper, deposit, 2, 288_000);
        NodeExtractorBlockEntity machine = helper.getBlockEntity(pos);
        machine.setItem(0, new ItemStack(CrystalnexusModItems.FERROSTEEL_EXTRACTION_HEAD.get()));
        machine.getFluidTank().setFluid(new FluidStack(Fluids.LAVA, 100));
        charge(machine.getEnergyStorage(), 12_000);
        machine.getPersistentData().putDouble("progress", 1000);
        NodeExtractionProcess.tickExtractor(helper.getLevel(), machine);
        helper.assertTrue(deposit.remaining() == 288_000 && machine.getEnergyStorage().getEnergyStored() == 12_000
            && machine.getItem(0).getDamageValue() == 0, "Incompatible tank contents must stall well extraction without loss");
        machine.getFluidTank().drain(100, EXECUTE);
        NodeExtractionProcess.tickExtractor(helper.getLevel(), machine);
        helper.assertTrue(machine.getFluidTank().getFluid().is(CrystalnexusModFluids.CRUDE_OIL.get())
            && machine.getFluidTank().getFluidAmount() == 900 && deposit.remaining() == 287_100
            && machine.getEnergyStorage().getEnergyStored() == 5_856 && machine.getItem(0).getDamageValue() == 1,
            "A Rich well and precision extraction head must generate exactly 900 mB at the paid extraction cost");
        var output = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, machine.getBlockPos(), Direction.EAST);
        helper.assertTrue(output.fill(new FluidStack(CrystalnexusModFluids.CRUDE_OIL.get(), 100), EXECUTE) == 0
            && output.drain(900, EXECUTE).getAmount() == 900, "The existing output tank must remain extract-only for fluid logistics");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void renewableNodesKeepTheirOriginalParallelCycle(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 3, 4);
        helper.setBlock(pos.below(), CrystalnexusModBlocks.IRON_NODE.get());
        helper.setBlock(pos, CrystalnexusModBlocks.NODE_MINER.get());
        NodeMinerBlockEntity miner = helper.getBlockEntity(pos);
        miner.setItem(3, new ItemStack(CrystalnexusModItems.PARALLELIZATION_CHIP.get()));
        charge(miner.getEnergyStorage(), 4_096);
        miner.getPersistentData().putDouble("progress", 248);
        NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
        helper.assertTrue(miner.getItem(0).is(Items.RAW_IRON) && miner.getItem(0).getCount() == 1
            && miner.getEnergyStorage().getEnergyStored() == 3_072, "Legacy nodes must retain their original cycle and FE cost under parallel work");
        for (int i = 0; i < 125; i++) NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
        helper.assertTrue(miner.getItem(0).getCount() == 2 && miner.getEnergyStorage().getEnergyStored() == 2_048,
            "Renewable nodes must remain sustainable after multiple paid cycles");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void gangueTreatmentAndShieldedTransferPreserveHazards(GameTestHelper helper) {
        BlockPos chemicalPos = new BlockPos(2, 3, 2);
        helper.setBlock(chemicalPos, CrystalnexusModBlocks.FLUID_CHEMICAL_REACTION_CHAMBER.get());
        FluidChemicalReactionChamberBlockEntity chemical = helper.getBlockEntity(chemicalPos);
        chemical.setItem(0, new ItemStack(CrystalnexusModItems.RADIOACTIVE_GANGUE.get(), 4));
        chemical.getTank(0).fill(new FluidStack(CrystalnexusModFluids.SULFURIC_ACID.get(), 250), EXECUTE);
        charge(chemical.getEnergyStorage(), 4096);
        for (int i = 0; i < 101; i++) net.crystalnexus.procedures.FluidChemicalReactionChamberOnTickUpdateProcedure.execute(helper.getLevel(), chemical.getBlockPos());
        helper.assertTrue(chemical.getItem(0).isEmpty() && chemical.getTank(0).isEmpty()
            && chemical.getTank(2).getFluid().is(CrystalnexusModFluids.RADIOACTIVE_SLURRY.get())
            && chemical.getTank(2).getFluidAmount() == 250, "Gangue must enter the existing radioactive slurry recovery loop");

        BlockPos pipePos = new BlockPos(4, 3, 4);
        BlockPos caskPos = pipePos.east();
        helper.setBlock(pipePos, CrystalnexusModBlocks.PIPE_STRAIGHT.get());
        helper.setBlock(caskPos, CrystalnexusModBlocks.SHIELDED_FLUID_CASK.get());
        PipeStraightBlockEntity pipe = helper.getBlockEntity(pipePos);
        ShieldedFluidCaskBlockEntity cask = helper.getBlockEntity(caskPos);
        var handler = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, pipe.getBlockPos(), Direction.WEST);
        helper.assertTrue(handler.fill(new FluidStack(CrystalnexusModFluids.RADIOACTIVE_SLURRY.get(), 1_000), EXECUTE) == 1_000,
            "A sealed pipe must accept the radioactive fluid");
        helper.assertTrue(RadiationScan.containerStrength(helper.getLevel(), pipe) >= 40,
            "Actual pending radioactive fluid in unshielded pipes must radiate");
        var registry = helper.getLevel().registryAccess();
        ItemStack packedPipe = new ItemStack(CrystalnexusModBlocks.PIPE_STRAIGHT.get());
        IndustrialHardwareState.preserve(pipe, packedPipe);
        helper.assertTrue(RadiationScan.itemStrength(packedPipe, registry) >= 40,
            "Dismantled unshielded pipes must retain their radioactive hazard");
        pipe.serverTick();
        helper.assertTrue(cask.tank().getFluidAmount() == 1_000 && RadiationScan.containerStrength(helper.getLevel(), pipe) == 0
            && RadiationScan.containerStrength(helper.getLevel(), cask) < .01,
            "Radiation must track actual fluid movement into the shielded cask");
        ItemStack packedCask = new ItemStack(CrystalnexusModBlocks.SHIELDED_FLUID_CASK.get());
        IndustrialHardwareState.preserve(cask, packedCask);
        helper.assertTrue(RadiationScan.itemStrength(packedCask, registry) < .01, "The packed cask must preserve shielding");
        helper.setBlock(caskPos, Blocks.AIR);
        helper.setBlock(caskPos, CrystalnexusModBlocks.SHIELDED_FLUID_CASK.get());
        BlockItem.updateCustomBlockEntityTag(helper.getLevel(), null, helper.absolutePos(caskPos), packedCask);
        ShieldedFluidCaskBlockEntity restored = helper.getBlockEntity(caskPos);
        helper.assertTrue(restored.tank().getFluidAmount() == 1_000 && restored.tank().getFluid().is(CrystalnexusModFluids.RADIOACTIVE_SLURRY.get()),
            "Portable containment must retain the exact radioactive liquid");
        helper.succeed();
    }

    @GameTest(template = "zero_point", timeoutTicks = 80)
    public static void monitorUsesLiveRadiationAndConfigurableAlarm(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 3, 4);
        helper.setBlock(pos, CrystalnexusModBlocks.RADIATION_MONITOR.get());
        helper.setBlock(pos.east(), CrystalnexusModBlocks.PIPE_JUNCTION.get());
        RadiationMonitorBlockEntity monitor = helper.getBlockEntity(pos);
        PipeJunctionBlockEntity junction = helper.getBlockEntity(pos.east());
        junction.getFluidTank().fill(new FluidStack(CrystalnexusModFluids.RADIOACTIVE_SLURRY.get(), 1_000), EXECUTE);
        monitor.serverTick();
        helper.assertTrue(monitor.reading() >= 30 && monitor.alarm() && monitor.analogSignal() >= 6
            && helper.getBlockState(pos).getSignal(helper.getLevel(), helper.absolutePos(pos), Direction.WEST) == 15,
            "The monitor must detect unshielded radioactive fluid and emit its alarm signal");
        monitor.cycleThreshold();
        monitor.cycleThreshold();
        helper.assertTrue(monitor.threshold() == 50, "The monitor must offer an adjustable alarm threshold");
        var registry = helper.getLevel().registryAccess();
        monitor.loadWithComponents(monitor.saveWithFullMetadata(registry), registry);
        helper.assertTrue(monitor.threshold() == 50, "The selected alarm threshold must survive reload");
        junction.getFluidTank().drain(1_000, EXECUTE);
        monitor.serverTick();
        helper.assertTrue(!monitor.alarm() && helper.getBlockState(pos).getSignal(helper.getLevel(), helper.absolutePos(pos), Direction.WEST) == 0,
            "Removing the radioactive inventory must release the alarm on resampling");
        helper.succeed();
    }

    private static void setReserve(GameTestHelper helper, RegionalDepositBlockEntity deposit, int grade, int amount) {
        var registry = helper.getLevel().registryAccess();
        var tag = deposit.saveWithFullMetadata(registry);
        tag.putInt("depositGrade", grade);
        tag.putInt("depositRemaining", amount);
        deposit.loadWithComponents(tag, registry);
    }

    private static void charge(IEnergyStorage energy, int wanted) {
        while (energy.getEnergyStored() < wanted) {
            if (energy.receiveEnergy(wanted - energy.getEnergyStored(), false) <= 0)
                throw new IllegalStateException("Test charge exceeds storage");
        }
    }
}
