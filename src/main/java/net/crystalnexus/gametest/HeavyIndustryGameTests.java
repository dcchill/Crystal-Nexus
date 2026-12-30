package net.crystalnexus.gametest;

import net.crystalnexus.assembly.AssemblyGraph;
import net.crystalnexus.assembly.AssemblyGraphRuntime;
import net.crystalnexus.automation.DepotStockController;
import net.crystalnexus.block.entity.AssemblyLineControllerBlockEntity;
import net.crystalnexus.block.entity.DepotCliBlockEntity;
import net.crystalnexus.block.entity.DepotControllerBlockEntity;
import net.crystalnexus.block.entity.IndustrialPlantBlockEntity;
import net.crystalnexus.block.entity.MultiblockItemOutputBlockEntity;
import net.crystalnexus.cli.DepotCliCommandContext;
import net.crystalnexus.cli.DepotCliCommandRegistry;
import net.crystalnexus.data.DepotSavedData;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModDataComponents;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.processing.IndustrialPlantKind;
import net.crystalnexus.radiation.RadiationScan;
import net.crystalnexus.recipe.IndustrialProcessRecipe;
import net.crystalnexus.world.inventory.DepotCliMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import com.mojang.authlib.GameProfile;

import java.util.UUID;

import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;

@GameTestHolder("crystalnexus_heavy")
@PrefixGameTestTemplate(false)
public final class HeavyIndustryGameTests {
    @GameTest(template = "zero_point")
    public static void centrifugePreservesMaterialComponentsAndCommitsAllOutputs(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, CrystalnexusModBlocks.INDUSTRIAL_CENTRIFUGE.get());
        IndustrialPlantBlockEntity plant = helper.getBlockEntity(pos);
        helper.assertTrue(plant.kind() == IndustrialPlantKind.CENTRIFUGE && plant.validateStructureNow(), "Centrifuge must be ready");
        var recipes = helper.getLevel().getRecipeManager();
        var separationIds = recipes.getAllRecipesFor(IndustrialProcessRecipe.Type.INSTANCE).stream()
            .filter(holder -> holder.value().plant() == IndustrialPlantKind.CENTRIFUGE)
            .map(holder -> holder.id().getPath()).collect(java.util.stream.Collectors.toSet());
        helper.assertTrue(separationIds.containsAll(java.util.List.of("centrifuge_iron_tailings", "centrifuge_copper_tailings",
            "centrifuge_gold_tailings", "centrifuge_acid_residue", "centrifuge_radioactive_slurry", "centrifuge_spent_drilling_mud")),
            "All existing and drilling-fluid separation recipes must load");
        var level = helper.getLevel();
        var input = level.getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(pos), Direction.UP);
        var output = level.getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(pos), plant.facing().getCounterClockWise());
        var solids = level.getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(pos), Direction.DOWN);
        var power = level.getCapability(Capabilities.EnergyStorage.BLOCK, helper.absolutePos(pos), Direction.WEST);
        helper.assertTrue(input != null && output != null && solids != null && power != null,
            "Industrial capabilities must be attached to real machine faces");
        helper.assertTrue(input.fill(new FluidStack(CrystalnexusModFluids.ORE_TAILINGS.get(), 1000), SIMULATE) == 0,
            "Unidentified tailings cannot be substituted for typed feed");
        helper.assertTrue(input.fill(tailings("iron", 1000), EXECUTE) == 1000
            && input.fill(tailings("gold", 1000), SIMULATE) == 0,
            "Separate tailings materials cannot mix");
        helper.assertTrue(solids.insertItem(0, new ItemStack(Items.DIRT), true).getCount() == 1
            && output.fill(new FluidStack(Fluids.WATER, 100), SIMULATE) == 0, "Product ports must reject insertion");
        power.receiveEnergy(8192, false);
        plant.products().setStackInSlot(1, new ItemStack(CrystalnexusModItems.COPPER_NUGGET.get(), 64));
        tick(plant, 100);
        helper.assertTrue(plant.status().equals("Item output full") && plant.inputTank(0).getFluidAmount() == 1000
            && plant.processEnergy().getEnergyStored() == 8192, "A blocked byproduct must stall the whole feed");
        plant.products().setStackInSlot(1, ItemStack.EMPTY);
        plant.outputTank(0).fill(new FluidStack(Fluids.WATER, IndustrialPlantBlockEntity.TANK_CAPACITY), EXECUTE);
        tick(plant, 100);
        helper.assertTrue(plant.status().equals("Fluid output full") && plant.inputTank(0).getFluidAmount() == 1000,
            "Recovered water backpressure must stall the centrifuge");
        output.drain(16000, EXECUTE);
        tick(plant, 40);
        var saved = plant.saveWithFullMetadata(level.registryAccess());
        plant.loadWithComponents(saved, level.registryAccess());
        helper.assertTrue(plant.progress() == 40 && plant.inputTank(0).getFluidAmount() == 1000
            && ResourceLocation.parse("c:iron").equals(plant.inputTank(0).getFluid().get(CrystalnexusModDataComponents.MATERIAL.get())),
            "Mid-batch reload must retain the typed feed and progress");
        tick(plant, 40);
        helper.assertTrue(solids.getStackInSlot(0).is(CrystalnexusModItems.IRON_DUST.get())
            && solids.getStackInSlot(1).is(CrystalnexusModItems.COPPER_NUGGET.get())
            && solids.getStackInSlot(1).getCount() == 2 && output.drain(1000, SIMULATE).getAmount() == 900
            && plant.processEnergy().getEnergyStored() == 0 && plant.inputTank(0).isEmpty(),
            "Every output and exact FE debit must commit together");
        var loaded = new IndustrialPlantBlockEntity(plant.getBlockPos(), plant.getBlockState());
        loaded.loadWithComponents(plant.saveWithFullMetadata(level.registryAccess()), level.registryAccess());
        helper.assertTrue(loaded.products().getStackInSlot(1).getCount() == 2 && loaded.outputTank(0).getFluidAmount() == 900,
            "Both product types must persist");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void residueSeparationRecoversAcidAndRetainsRadioactiveWaste(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, CrystalnexusModBlocks.INDUSTRIAL_CENTRIFUGE.get());
        IndustrialPlantBlockEntity plant = helper.getBlockEntity(pos);
        plant.inputTank(0).fill(new FluidStack(CrystalnexusModFluids.RADIOACTIVE_SLURRY.get(), 1000), EXECUTE);
        helper.assertTrue(RadiationScan.containerStrength(helper.getLevel(), plant) > 0, "Radioactive industrial feedstock must emit radiation");
        plant.processEnergy().receiveEnergy(32768, false);
        tick(plant, 120);
        helper.assertTrue(plant.products().getStackInSlot(0).is(CrystalnexusModItems.BLUTONIUM_WASTE.get())
            && plant.products().getStackInSlot(0).getCount() == 2
            && plant.products().getStackInSlot(1).is(CrystalnexusModItems.SULFUR_DUST.get())
            && plant.outputTank(0).getFluid().is(CrystalnexusModFluids.SULFURIC_ACID.get())
            && plant.outputTank(0).getFluidAmount() == 250 && plant.inputTank(0).isEmpty(),
            "Radioactive slurry must produce managed solid waste and recovered reagent");
        helper.assertTrue(RadiationScan.containerStrength(helper.getLevel(), plant) > 0, "Recovered solid waste remains radioactive");
        plant.products().setStackInSlot(0, ItemStack.EMPTY);
        plant.products().setStackInSlot(1, ItemStack.EMPTY);
        plant.outputTank(0).drain(16000, EXECUTE);
        plant.inputTank(0).fill(new FluidStack(CrystalnexusModFluids.ACIDIC_SLURRY.get(), 1000), EXECUTE);
        plant.processEnergy().receiveEnergy(16384, false);
        tick(plant, 100);
        helper.assertTrue(plant.outputTank(0).getFluidAmount() == 500 && plant.products().getStackInSlot(0).is(CrystalnexusModItems.SULFUR_DUST.get())
            && plant.products().getStackInSlot(1).is(Items.CLAY_BALL), "Acid residue must yield useful separate products");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void stockTargetsRefillToUpperLevelWithoutDuplicateJobs(GameTestHelper helper) {
        var player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(),
            new GameProfile(UUID.randomUUID(), "stock-target-test"), ClientInformation.createDefault());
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
        BlockPos absoluteCli = helper.absolutePos(cliPos);
        player.setPos(absoluteCli.getX() + .5, absoluteCli.getY(), absoluteCli.getZ() + .5);
        var context = new DepotCliCommandContext(player, new DepotCliMenu(1, player.getInventory(), absoluteCli), depot);
        ResourceLocation logs = ResourceLocation.parse("minecraft:oak_log"), planks = ResourceLocation.parse("minecraft:oak_planks");
        depot.add(logs, 16);
        var commands = DepotCliCommandRegistry.INSTANCE;
        var result = commands.execute(context, "stock set minecraft:oak_planks 4 16");
        helper.assertTrue(depot.getStockTarget(planks) != null, "The owner's CLI must save a stock target: " + result.lines());
        DepotStockController.evaluate(player, depot);
        helper.assertTrue(depot.getCraftingJobs().size() == 1 && depot.getStockTarget(planks).refilling(),
            "A low stock level must enqueue the refill using the existing planner: " + depot.getStockTarget(planks).status());
        int jobId = depot.getCraftingJob().id();
        DepotStockController.evaluate(player, depot);
        helper.assertTrue(depot.getCraftingJobs().size() == 1 && depot.getCraftingJob().id() == jobId,
            "Repeated scans must not duplicate active refill jobs");
        int guard = 2000;
        while (depot.getCraftingJob() != null && guard-- > 0) depot.advanceCraftingJob(64);
        helper.assertTrue(depot.getCount(planks) >= 16 && depot.getCraftingJobs().isEmpty(), "Refill must run to its upper target");
        DepotStockController.evaluate(player, depot);
        helper.assertTrue(!depot.getStockTarget(planks).refilling(), "The upper target must release the refill latch");
        depot.remove(planks, depot.getCount(planks) - 6);
        DepotStockController.evaluate(player, depot);
        helper.assertTrue(depot.getCraftingJobs().isEmpty(), "Stock within the hysteresis band must not start a job");
        depot.remove(planks, 2);
        DepotStockController.evaluate(player, depot);
        helper.assertTrue(depot.getCraftingJobs().size() == 1 && depot.getStockTarget(planks).refilling(),
            "Touching the lower threshold must restart replenishment");
        var restored = DepotSavedData.load(depot.save(new CompoundTag(), helper.getLevel().registryAccess()), helper.getLevel().registryAccess());
        helper.assertTrue(restored.getStockTarget(planks).equals(depot.getStockTarget(planks))
            && restored.getCraftingJobs().size() == 1, "Stock rules, latch and active job must persist");
        commands.execute(context, "stock off minecraft:oak_planks");
        helper.assertTrue(!depot.getStockTarget(planks).enabled() && commands.execute(context, "stock").lines().stream().anyMatch(line -> line.contains("Disabled")),
            "CLI can pause and inspect a target");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void graphRoutesCentrifugeProductsWithoutLossAndReportsBackpressure(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(1, 1, 1, 5, 5, 5)) {
            boolean shell = pos.getX() == 1 || pos.getX() == 5 || pos.getY() == 1 || pos.getY() == 5 || pos.getZ() == 1 || pos.getZ() == 5;
            helper.setBlock(pos, shell ? CrystalnexusModBlocks.ASSEMBLY_LINE_CASING.get() : Blocks.AIR);
        }
        BlockPos controllerPos = new BlockPos(2, 2, 1), feedPos = new BlockPos(3, 2, 1);
        BlockPos plantPos = new BlockPos(3, 2, 3), itemPos = new BlockPos(2, 2, 5), fluidPos = new BlockPos(3, 2, 5);
        helper.setBlock(controllerPos, CrystalnexusModBlocks.ASSEMBLY_LINE_CONTROLLER.get());
        helper.setBlock(feedPos, CrystalnexusModBlocks.MACHINE_FLUID_INPUT.get());
        helper.setBlock(plantPos, CrystalnexusModBlocks.INDUSTRIAL_CENTRIFUGE.get());
        helper.setBlock(itemPos, CrystalnexusModBlocks.MULTIBLOCK_ITEM_OUTPUT.get());
        helper.setBlock(fluidPos, CrystalnexusModBlocks.MULTIBLOCK_FLUID_OUTPUT.get());
        AssemblyLineControllerBlockEntity controller = helper.getBlockEntity(controllerPos);
        IndustrialPlantBlockEntity plant = helper.getBlockEntity(plantPos);
        MultiblockItemOutputBlockEntity itemPort = helper.getBlockEntity(itemPos);
        controller.rescan();
        helper.assertTrue(controller.formed(), "Industrial centrifuge must be discovered in an assembly line");
        var graph = controller.graph();
        AssemblyGraph.Node feed = node(helper, graph, feedPos), separator = node(helper, graph, plantPos);
        AssemblyGraph.Node item = node(helper, graph, itemPos), fluid = node(helper, graph, fluidPos);
        controller.selectGraphRecipe(separator.id, ResourceLocation.parse("crystalnexus:centrifuge_iron_tailings"));
        helper.assertTrue(separator.inputSockets == 1 && separator.outputSockets == 3
            && separator.outputFluids[2].equals("minecraft:water"), "Multi-product industrial recipes must configure distinct graph sockets");
        graph.edges.add(new AssemblyGraph.Edge(feed.id, 0, separator.id, 0));
        graph.edges.add(new AssemblyGraph.Edge(separator.id, 0, item.id, 0));
        graph.edges.add(new AssemblyGraph.Edge(separator.id, 1, item.id, 1));
        graph.edges.add(new AssemblyGraph.Edge(separator.id, 2, fluid.id, 0));
        controller.setGraphEnabled(true);
        var level = helper.getLevel();
        var feedHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(feedPos), Direction.NORTH);
        var drainHandler = level.getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(fluidPos), Direction.SOUTH);
        helper.assertTrue(feedHandler.fill(tailings("gold", 1000), EXECUTE) == 1000, "The hatch must retain the material component");
        AssemblyGraphRuntime.tick(controller);
        helper.assertTrue(plant.inputTank(0).isEmpty() && feedHandler.getFluidInTank(0).getAmount() == 1000,
            "An iron separation graph must leave gold tailings in the feed buffer");
        controller.multiblockFluidInput().drain(1000, EXECUTE);
        helper.assertTrue(feedHandler.fill(tailings("iron", 1000), EXECUTE) == 1000, "Inputs must route through the real fluid hatch");
        helper.assertTrue(controller.exportGraphFluid(new FluidStack(Fluids.WATER, 16000)), "Independent fluid output buffer can hold a full return stream");
        for (int i = 0; i < itemPort.getContainerSize(); i++) itemPort.setItem(i, new ItemStack(Items.STONE, 64));
        AssemblyGraphRuntime.tick(controller);
        helper.assertTrue(plant.inputTank(0).getFluidAmount() == 1000 && feedHandler.getFluidInTank(0).isEmpty(),
            "Typed feed must transfer from the input hatch even while the output buffer is full");
        tick(plant, 1);
        AssemblyGraphRuntime.tick(controller);
        helper.assertTrue(separator.status.equals("Insufficient FE"), "Graph must report the centrifuge's power bottleneck");
        plant.processEnergy().receiveEnergy(8192, false);
        tick(plant, 80);
        AssemblyGraphRuntime.tick(controller);
        helper.assertTrue(plant.products().getStackInSlot(0).getCount() == 1 && plant.products().getStackInSlot(1).getCount() == 2
            && plant.outputTank(0).getFluidAmount() == 900 && item.status.equals("Item output full") && fluid.status.equals("Fluid output full"),
            "Blocked graph outputs must leave every product at its source and report both bottlenecks");
        itemPort.clearContent();
        drainHandler.drain(16000, EXECUTE);
        AssemblyGraphRuntime.tick(controller);
        int iron = 0, copper = 0;
        for (int i = 0; i < itemPort.getContainerSize(); i++) {
            ItemStack stack = itemPort.getItem(i);
            if (stack.is(CrystalnexusModItems.IRON_DUST.get())) iron += stack.getCount();
            if (stack.is(CrystalnexusModItems.COPPER_NUGGET.get())) copper += stack.getCount();
        }
        helper.assertTrue(iron == 1 && copper == 2 && plant.products().getStackInSlot(0).isEmpty()
            && plant.products().getStackInSlot(1).isEmpty() && plant.outputTank(0).isEmpty()
            && drainHandler.drain(1000, SIMULATE).getAmount() == 900, "Unblocking the graph must export each output exactly once");
        helper.succeed();
    }

    private static AssemblyGraph.Node node(GameTestHelper helper, AssemblyGraph graph, BlockPos pos) {
        return graph.nodes.stream().filter(node -> node.machine == helper.absolutePos(pos).asLong()).findFirst().orElseThrow();
    }

    private static FluidStack tailings(String material, int amount) {
        FluidStack stack = new FluidStack(CrystalnexusModFluids.ORE_TAILINGS.get(), amount);
        stack.set(CrystalnexusModDataComponents.MATERIAL.get(), ResourceLocation.parse("c:" + material));
        return stack;
    }

    private static void tick(IndustrialPlantBlockEntity plant, int ticks) {
        for (int i = 0; i < ticks; i++) plant.serverTick();
    }
}
