package net.crystalnexus.gametest;

import java.util.List;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.crystalnexus.block.entity.*;
import net.crystalnexus.cli.DepotCliCommandContext;
import net.crystalnexus.cli.DepotCliCommandRegistry;
import net.crystalnexus.data.DepotSavedData;
import net.crystalnexus.extraction.NodeExtractionProcess;
import net.crystalnexus.factory.FactoryTelemetry;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.item.LinkCardData;
import net.crystalnexus.jei_recipes.ArcFurnaceRecipe;
import net.crystalnexus.radiation.RadiationScan;
import net.crystalnexus.world.inventory.DepotCliMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

@GameTestHolder("crystalnexus_completion")
@PrefixGameTestTemplate(false)
public final class FinalIndustryGameTests {
    private static final IFluidHandler.FluidAction EXECUTE = IFluidHandler.FluidAction.EXECUTE;
    private FinalIndustryGameTests() {}

    @GameTest(template = "zero_point")
    public static void wetExtractionPaysForMeasuredResearchAndConservesMud(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 3, 4);
        helper.setBlock(pos.below(), CrystalnexusModBlocks.IRON_NODE.get());
        helper.setBlock(pos, CrystalnexusModBlocks.NODE_MINER.get());
        NodeMinerBlockEntity miner = helper.getBlockEntity(pos);
        miner.setItem(3, new ItemStack(CrystalnexusModItems.AZURINE_EXTRACTION_HEAD.get()));
        var input = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, miner.getBlockPos(), Direction.WEST);
        helper.assertTrue(input.fill(new FluidStack(CrystalnexusModFluids.DRILLING_MUD.get(), 1600), EXECUTE) == 1600,
            "The miner must accept drilling mud through its actual fluid capability");
        charge(miner.getEnergyStorage(), 1_639);
        for (int i = 0; i < 3; i++) miner.setItem(i, new ItemStack(Items.STONE, 64));
        miner.getPersistentData().putDouble("progress", 1000);
        NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
        helper.assertTrue(miner.drilling().fresh().getFluidAmount() == 1600 && miner.drilling().spent().isEmpty()
            && miner.drilling().wetSamples() == 0 && miner.getEnergyStorage().getEnergyStored() == 1639,
            "Output backpressure must not spend fluid, power or research samples");
        for (int i = 0; i < 3; i++) miner.setItem(i, ItemStack.EMPTY);
        for (int i = 0; i < 16; i++) {
            charge(miner.getEnergyStorage(), 1_639);
            miner.getPersistentData().putDouble("progress", 1000);
            NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
            helper.assertTrue(miner.getEnergyStorage().getEnergyStored() == 0,
                "Wet extraction must pay the rounded 20-percent-discounted batch cost");
            if (i == 7) {
                var registry = helper.getLevel().registryAccess();
                miner.loadWithComponents(miner.saveWithFullMetadata(registry), registry);
            }
        }
        helper.assertTrue(miner.getItem(0).getCount() == 32 && miner.getItem(3).getDamageValue() == 16
            && miner.drilling().wetSamples() == 16 && miner.drilling().fresh().isEmpty()
            && miner.drilling().spent().getFluidAmount() == 1600, "Sixteen wet cycles must conserve the entire mud volume across reload");
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var paper = new ItemStack(Items.PAPER, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, paper);
        BlockPos absolute = miner.getBlockPos();
        helper.getBlockState(pos).useItemOn(paper, helper.getLevel(), player, InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false));
        helper.assertTrue(paper.getCount() == 1 && miner.drilling().wetSamples() == 0
            && player.getInventory().contains(new ItemStack(CrystalnexusModItems.GEOTECHNICAL_RESEARCH_REPORT.get()))
            && !miner.drilling().claim(), "A completed drilling survey must generate exactly one report");
        var returnOutlet = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, absolute, Direction.UP);
        helper.assertTrue(returnOutlet.drain(1600, EXECUTE).is(CrystalnexusModFluids.SPENT_DRILLING_MUD.get()),
            "The return port must export spent drilling fluid");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void wetRadioactiveExtractionCreatesContainedHazard(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 3, 4);
        helper.setBlock(pos.below(), CrystalnexusModBlocks.BLUTONIUM_DEPOSIT.get());
        helper.setBlock(pos, CrystalnexusModBlocks.NODE_MINER.get());
        NodeMinerBlockEntity miner = helper.getBlockEntity(pos);
        miner.setItem(3, new ItemStack(CrystalnexusModItems.FERROSTEEL_EXTRACTION_HEAD.get()));
        miner.drilling().fresh().fill(new FluidStack(CrystalnexusModFluids.DRILLING_MUD.get(), 150), EXECUTE);
        charge(miner.getEnergyStorage(), 12_000);
        miner.getPersistentData().putDouble("progress", 1000);
        NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
        helper.assertTrue(miner.drilling().spent().getFluid().is(CrystalnexusModFluids.RADIOACTIVE_SLURRY.get())
            && miner.drilling().spent().getFluidAmount() == 150 && RadiationScan.containerStrength(helper.getLevel(), miner) >= 6,
            "Blutonium drilling must turn its real mud consumption into radioactive slurry");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void chemicalResearchAndCircularReagentsWorkInActualMachines(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 3, 4);
        helper.setBlock(pos, CrystalnexusModBlocks.FLUID_CHEMICAL_REACTION_CHAMBER.get());
        FluidChemicalReactionChamberBlockEntity chamber = helper.getBlockEntity(pos);
        react(helper, chamber, new FluidStack(Fluids.WATER, 750), new FluidStack(CrystalnexusModFluids.HEAVY_OIL.get(), 250),
            new ItemStack(Items.CLAY_BALL), ItemStack.EMPTY);
        helper.assertTrue(chamber.getTank(2).getFluid().is(CrystalnexusModFluids.DRILLING_MUD.get())
            && chamber.getTank(2).getFluidAmount() == 1000, "The petroleum mud recipe must make the exact fluid charge");
        chamber.getTank(2).drain(1000, EXECUTE);
        react(helper, chamber, new FluidStack(CrystalnexusModFluids.OXYGEN.get(), 250), FluidStack.EMPTY,
            new ItemStack(CrystalnexusModItems.SULFUR_DUST.get(), 2), ItemStack.EMPTY);
        var gas = chamber.getTank(2).drain(250, EXECUTE);
        helper.assertTrue(gas.is(CrystalnexusModFluids.SULFUR_DIOXIDE.get()) && gas.getAmount() == 250,
            "Sulfur oxidation must use oxygen and create a measured gas intermediate");
        react(helper, chamber, gas, new FluidStack(Fluids.WATER, 250), ItemStack.EMPTY, ItemStack.EMPTY);
        helper.assertTrue(chamber.getTank(2).getFluid().is(CrystalnexusModFluids.SULFURIC_ACID.get())
            && chamber.getTank(2).getFluidAmount() == 250, "Contact synthesis must close the acid production chain");
        var acid = chamber.getTank(2).drain(250, EXECUTE);
        react(helper, chamber, acid, FluidStack.EMPTY, new ItemStack(CrystalnexusModItems.GEOTECHNICAL_RESEARCH_REPORT.get()),
            new ItemStack(CrystalnexusModItems.TITANIUM_CARBIDE_SHEET.get()));
        helper.assertTrue(chamber.getItem(2).is(CrystalnexusModItems.METALLURGICAL_RESEARCH_REPORT.get())
            && chamber.getTank(2).getFluid().is(CrystalnexusModFluids.ACIDIC_SLURRY.get()),
            "The research route must consume the geological report and test coupon while producing recoverable residue");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void mudRecoveryAndBulkMetallurgyHaveExplicitMaterialBalances(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 3, 4);
        helper.setBlock(pos, CrystalnexusModBlocks.INDUSTRIAL_CENTRIFUGE.get());
        IndustrialPlantBlockEntity centrifuge = helper.getBlockEntity(pos);
        centrifuge.inputTank(0).fill(new FluidStack(CrystalnexusModFluids.SPENT_DRILLING_MUD.get(), 1000), EXECUTE);
        charge(centrifuge.processEnergy(), 8192);
        for (int i = 0; i < 102; i++) centrifuge.serverTick();
        helper.assertTrue(centrifuge.inputTank(0).isEmpty() && centrifuge.outputTank(0).getFluidAmount() == 750
            && centrifuge.outputTank(0).getFluid().is(CrystalnexusModFluids.DRILLING_MUD.get())
            && centrifuge.products().getStackInSlot(0).is(CrystalnexusModItems.DRILL_CUTTINGS.get())
            && centrifuge.processEnergy().getEnergyStored() == 0, "Mud recovery must reclaim 75% and charge its full process cost");
        var arc = (ArcFurnaceRecipe) helper.getLevel().getRecipeManager().byKey(ResourceLocation.parse("crystalnexus:arc_bulk_ferrosteel"))
            .orElseThrow().value();
        helper.assertTrue(arc.minimumArcFurnaceTier() == 2 && arc.ingredientCount(0) == 4 && arc.ingredientCount(1) == 1
            && arc.getResultItem(helper.getLevel().registryAccess()).getCount() == 4,
            "The bulk alloy route must require every metal unit and its precision carbon charge");
        var netherite = (ArcFurnaceRecipe) helper.getLevel().getRecipeManager().byKey(ResourceLocation.parse("crystalnexus:arc_netherite_alloying"))
            .orElseThrow().value();
        helper.assertTrue(netherite.ingredientCount(0) == 2 && netherite.ingredientCount(1) == 2
            && netherite.getResultItem(helper.getLevel().registryAccess()).getCount() == 1,
            "The advanced netherite route must preserve a meaningful material cost while rewarding the arc furnace");
        BlockPos chamberPos = pos.east(2);
        helper.setBlock(chamberPos, CrystalnexusModBlocks.FLUID_CHEMICAL_REACTION_CHAMBER.get());
        FluidChemicalReactionChamberBlockEntity chamber = helper.getBlockEntity(chamberPos);
        react(helper, chamber, new FluidStack(CrystalnexusModFluids.SULFUR_DIOXIDE.get(), 100), new FluidStack(Fluids.WATER, 200),
            new ItemStack(CrystalnexusModItems.AZURINE_DUST.get(), 4), ItemStack.EMPTY);
        ItemStack concentrate = chamber.removeItem(2, 1);
        helper.assertTrue(concentrate.is(CrystalnexusModItems.AZURINE_CONCENTRATE.get()), "Four dusts must form one concentrated feed");
        react(helper, chamber, new FluidStack(CrystalnexusModFluids.SULFURIC_ACID.get(), 100), FluidStack.EMPTY,
            concentrate, new ItemStack(Items.IRON_INGOT, 4));
        helper.assertTrue(chamber.getItem(2).is(CrystalnexusModItems.TITANIUM_INGOT.get()) && chamber.getItem(2).getCount() == 4
            && chamber.getTank(2).getFluidAmount() == 400, "Bulk leaching must preserve four primary metal units and generate the oxygen byproduct");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void factoryMonitorLinksReportAndLatchRealMachineFaults(GameTestHelper helper) {
        BlockPos monitorPos = new BlockPos(4, 3, 4), minerPos = monitorPos.east(2);
        helper.setBlock(monitorPos, CrystalnexusModBlocks.FACTORY_MONITOR.get());
        helper.setBlock(minerPos, CrystalnexusModBlocks.NODE_MINER.get());
        FactoryMonitorBlockEntity monitor = helper.getBlockEntity(monitorPos);
        NodeMinerBlockEntity miner = helper.getBlockEntity(minerPos);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var destination = new LinkCardData.Destination(miner.getBlockPos(), helper.getLevel().dimension().location().toString(),
            Direction.UP, "crystalnexus:node_miner");
        NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
        helper.assertTrue(monitor.link(player, destination, false).startsWith("Linked") && monitor.alarm()
            && monitor.faultSignal() == 1 && monitor.readings().getFirst().severity() == FactoryTelemetry.Severity.BLOCKED,
            "A linked machine with no deposit must activate the factory alarm");
        helper.setBlock(minerPos.below(), CrystalnexusModBlocks.IRON_NODE.get());
        charge(miner.getEnergyStorage(), 4096);
        NodeExtractionProcess.tickMiner(helper.getLevel(), miner);
        monitor.refresh();
        helper.assertTrue(!monitor.alarm() && monitor.readings().getFirst().detail().contains("Extracting"),
            "The same monitor must clear when the machine resumes actual processing");
        var registry = helper.getLevel().registryAccess();
        monitor.loadWithComponents(monitor.saveWithFullMetadata(registry), registry);
        helper.setBlock(minerPos, Blocks.AIR);
        monitor.refresh();
        helper.assertTrue(monitor.alarm() && monitor.readings().getFirst().severity() == FactoryTelemetry.Severity.UNAVAILABLE,
            "Links must survive saving and identify a removed machine");
        helper.assertTrue(monitor.link(player, destination, true).startsWith("Removed") && !monitor.alarm(),
            "Removing the link must clear the alarm");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void depotPlanningReportsWithoutQueuingOrReservingStock(GameTestHelper helper) {
        var player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(),
            new GameProfile(UUID.randomUUID(), "factory-plan-test"), ClientInformation.createDefault());
        BlockPos controllerPos = new BlockPos(2, 2, 2), cliPos = controllerPos.east(2);
        helper.setBlock(controllerPos, CrystalnexusModBlocks.DEPOT_CONTROLLER.get());
        helper.setBlock(controllerPos.east().north(), CrystalnexusModBlocks.CRAFTING_UPGRADE.get());
        helper.setBlock(controllerPos.east(), CrystalnexusModBlocks.DEPOT_CABLE.get());
        helper.setBlock(cliPos, CrystalnexusModBlocks.DEPOT_CLI.get());
        DepotControllerBlockEntity controller = helper.getBlockEntity(controllerPos);
        DepotCliBlockEntity cli = helper.getBlockEntity(cliPos);
        controller.setOwner(player.getUUID());
        cli.setOwner(player.getUUID());
        controller.getEnergyStorage().receiveEnergy(1000, false);
        var depot = DepotSavedData.get(helper.getLevel(), player.getUUID());
        depot.setController(helper.getLevel(), helper.absolutePos(controllerPos));
        BlockPos absolute = helper.absolutePos(cliPos);
        player.setPos(absolute.getX() + .5, absolute.getY(), absolute.getZ() + .5);
        var context = new DepotCliCommandContext(player, new DepotCliMenu(1, player.getInventory(), absolute), depot);
        var logs = ResourceLocation.parse("minecraft:oak_log");
        depot.add(logs, 16);
        var result = DepotCliCommandRegistry.INSTANCE.execute(context, "plan minecraft:oak_planks 16");
        helper.assertTrue(result.lines().stream().anyMatch(line -> line.contains("Scheduled work"))
            && depot.getCount(logs) == 16 && depot.getCraftingJobs().isEmpty(), "A production preview must report actual planned work without mutating inventory or jobs: " + result.lines());
        var factory = DepotCliCommandRegistry.INSTANCE.execute(context, "factory");
        helper.assertTrue(factory.lines().stream().anyMatch(line -> line.startsWith("Factory:")),
            "The existing permission-checked Depot terminal must expose connected machine telemetry");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void industrialResearchRecipesAndProgressionGatesLoad(GameTestHelper helper) {
        for (String path : List.of("fluid_chemical_reaction_drilling_mud","centrifuge_spent_drilling_mud",
            "fluid_chemical_reaction_sulfur_dioxide","fluid_chemical_reaction_contact_acid","fluid_chemical_reaction_metallurgical_analysis",
            "factory_monitor_recipe","reactor_safety_controller_recipe","neutron_shield_recipe","arc_bulk_ferrosteel",
            "fluid_chemical_reaction_precision_carbon_charge","fluid_chemical_reaction_azurine_bulk_leach")) {
            helper.assertTrue(helper.getLevel().getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("crystalnexus", path)).isPresent(),
                "Missing industrial progression recipe: " + path);
        }
        var safety = helper.getLevel().getRecipeManager().byKey(ResourceLocation.parse("crystalnexus:reactor_safety_controller_recipe")).orElseThrow().value();
        helper.assertTrue(safety.getIngredients().stream().anyMatch(i -> i.test(new ItemStack(CrystalnexusModItems.METALLURGICAL_RESEARCH_REPORT.get()))),
            "Reactor protection must depend on the metallurgy research chain");
        var shield = helper.getLevel().getRecipeManager().byKey(ResourceLocation.parse("crystalnexus:neutron_shield_recipe")).orElseThrow().value();
        helper.assertTrue(shield.getIngredients().stream().anyMatch(i -> i.test(new ItemStack(CrystalnexusModItems.NUCLEAR_SAFETY_REPORT.get()))),
            "Advanced shielding must require measured nuclear safety research");
        helper.succeed();
    }

    private static void react(GameTestHelper helper, FluidChemicalReactionChamberBlockEntity chamber,
            FluidStack first, FluidStack second, ItemStack item1, ItemStack item2) {
        chamber.setItem(0, item1);
        chamber.setItem(1, item2);
        chamber.setItem(2, ItemStack.EMPTY);
        chamber.getTank(0).setFluid(first);
        chamber.getTank(1).setFluid(second);
        chamber.getTank(2).setFluid(FluidStack.EMPTY);
        charge(chamber.getEnergyStorage(), 4096);
        for (int i = 0; i < 101; i++)
            net.crystalnexus.procedures.FluidChemicalReactionChamberOnTickUpdateProcedure.execute(helper.getLevel(), chamber.getBlockPos());
        helper.assertTrue(chamber.getEnergyStorage().getEnergyStored() == 0, "Chemical cycle must debit its complete FE cost");
    }

    private static void charge(IEnergyStorage energy, int wanted) {
        while (energy.getEnergyStored() < wanted) {
            if (energy.receiveEnergy(wanted - energy.getEnergyStored(), false) <= 0)
                throw new IllegalStateException("Test charge exceeds storage");
        }
    }
}
