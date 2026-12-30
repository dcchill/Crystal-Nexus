package net.crystalnexus.gametest;

import net.crystalnexus.block.IndustrialTransformerBlock;
import net.crystalnexus.block.entity.*;
import net.crystalnexus.drone.DroneNode;
import net.crystalnexus.drone.DroneNodeSettings;
import net.crystalnexus.energy.PowerPortTier;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModDataComponents;
import net.crystalnexus.init.CrystalnexusModEntities;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.procedures.ReactionBlocksCheckerProcedure;
import net.crystalnexus.util.IndustrialHardwareState;
import net.crystalnexus.util.MachineMaintenance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

@GameTestHolder("crystalnexus_factory")
@PrefixGameTestTemplate(false)
public final class FactoryInfrastructureGameTests {
    @GameTest(template = "zero_point")
    public static void factoryHardwareRecipesLoadAndMaintenanceKitUsesPetroleum(GameTestHelper helper) {
        for (String id : List.of("crystal_transformer_recipe", "ferrosteel_transformer_recipe", "obsidrax_transformer_recipe",
                "ferrosteel_power_port_upgrade_recipe", "obsidrax_power_port_upgrade_recipe", "fluid_chemical_reaction_maintenance_kit")) {
            helper.assertTrue(helper.getLevel().getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("crystalnexus", id)).isPresent(),
                "Missing factory infrastructure recipe: " + id);
        }
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, CrystalnexusModBlocks.FLUID_CHEMICAL_REACTION_CHAMBER.get());
        FluidChemicalReactionChamberBlockEntity chamber = helper.getBlockEntity(pos);
        chamber.getTank(0).fill(new FluidStack(CrystalnexusModFluids.HEAVY_OIL.get(), 250), EXECUTE);
        chamber.setItem(0, new ItemStack(CrystalnexusModItems.TITANIUM_BEARING.get()));
        chamber.setItem(1, new ItemStack(CrystalnexusModItems.SYNTHETIC_RUBBER.get()));
        chamber.getEnergyStorage().receiveEnergy(4096, false);
        for (int i = 0; i < 101; i++) net.crystalnexus.procedures.FluidChemicalReactionChamberOnTickUpdateProcedure.execute(helper.getLevel(), chamber.getBlockPos());
        helper.assertTrue(chamber.getItem(2).is(CrystalnexusModItems.MAINTENANCE_KIT.get()) && chamber.getItem(2).getCount() == 4
            && chamber.getTank(0).isEmpty() && chamber.getItem(0).isEmpty() && chamber.getItem(1).isEmpty(),
            "Petroleum lubricant, a bearing and a rubber seal must yield four actual maintenance kits");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void transformerIsolatesNetworksAndSharesItsDirectionalBudget(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 2, 4);
        helper.setBlock(pos, CrystalnexusModBlocks.CRYSTAL_TRANSFORMER.get().defaultBlockState().setValue(IndustrialTransformerBlock.FACING, Direction.EAST));
        IndustrialTransformerBlockEntity transformer = helper.getBlockEntity(pos);
        var input = energy(helper, pos, Direction.WEST);
        var output = energy(helper, pos, Direction.EAST);
        var wrong = energy(helper, pos, Direction.NORTH);
        helper.assertTrue(input.receiveEnergy(200_000, true) == 131_072 && transformer.storedEnergy() == 0,
            "Simulated charging must report rating without moving FE");
        helper.assertTrue(input.receiveEnergy(131_072, false) == 131_072 && input.receiveEnergy(1, false) == 0,
            "Input shares one rating across repeated transfers");
        helper.assertTrue(wrong.receiveEnergy(1000, false) == 0 && wrong.extractEnergy(1000, false) == 0
            && output.receiveEnergy(1000, false) == 0 && input.extractEnergy(1000, false) == 0,
            "Both ports must reject the opposite transfer direction and lateral access");
        helper.assertTrue(output.extractEnergy(2048, true) == 2048 && output.extractEnergy(2048, false) == 2048
            && output.extractEnergy(1, false) == 0, "Step-down output must share its own 2,048 FE rate");
        transformer.toggleMode();
        helper.assertTrue(input.receiveEnergy(1, false) == 0 && output.extractEnergy(131_072, true) == 129_024,
            "Changing the ratio must preserve used allowance and energy");
        helper.setBlock(pos.west(), CrystalnexusModBlocks.BASIC_ENERGY_CABLE.get());
        helper.setBlock(pos.west(2), CrystalnexusModBlocks.BATTERY.get());
        helper.setBlock(pos.east(), CrystalnexusModBlocks.ENERGY_CABLE_MK_2.get());
        helper.setBlock(pos.east(2), CrystalnexusModBlocks.BATTERY.get());
        helper.setBlock(pos.north(), CrystalnexusModBlocks.ENERGY_CABLE_MK_2.get());
        helper.setBlock(pos.north(2), CrystalnexusModBlocks.BATTERY.get());
        var sink = energy(helper, pos.east(2), Direction.WEST);
        var wrongSink = energy(helper, pos.north(2), Direction.SOUTH);
        transformer.serverTick();
        helper.assertTrue(sink.getEnergyStored() == 129_024 && transformer.storedEnergy() == 0 && wrongSink.getEnergyStored() == 0,
            "Separate grids must retain their ratings and cannot extract from a non-output transformer face");
        var source = energy(helper, pos.west(2), Direction.EAST);
        source.receiveEnergy(4096, false);
        helper.runAfterDelay(1, () -> {
            EnergyCableNetworkManager.tick(helper.getLevel());
            transformer.serverTick();
            helper.assertTrue(source.getEnergyStored() == 2048 && sink.getEnergyStored() + transformer.storedEnergy() == 131_072
                && wrongSink.getEnergyStored() == 0, "A new game tick must allow exactly the low-side transfer with no loss or phantom FE");
            helper.succeed();
        });
    }

    @GameTest(template = "zero_point")
    public static void inputPortRatingsAreAggregateAndPortable(GameTestHelper helper) {
        for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 3, 3, 3)) helper.setBlock(p, CrystalnexusModBlocks.REACTION_CHAMBER_BLOCK.get());
        helper.setBlock(new BlockPos(2, 2, 2), CrystalnexusModBlocks.REACTION_CHAMBER_CORE.get());
        BlockPos controllerPos = new BlockPos(2, 2, 1), portPos = new BlockPos(2, 2, 3);
        helper.setBlock(controllerPos, CrystalnexusModBlocks.REACTION_CHAMBER_COMPUTER.get());
        helper.setBlock(portPos, CrystalnexusModBlocks.MACHINE_ENERGY_INPUT.get());
        ReactionChamberComputerBlockEntity chamber = helper.getBlockEntity(controllerPos);
        MachineEnergyInputBlockEntity port = helper.getBlockEntity(portPos);
        ReactionBlocksCheckerProcedure.executeFromController(helper.getLevel(), chamber.getBlockPos());
        var north = energy(helper, portPos, Direction.NORTH);
        var south = energy(helper, portPos, Direction.SOUTH);
        helper.assertTrue(north.receiveEnergy(300_000, true) == 131_072 && chamber.getEnergyStorage().getEnergyStored() == 0, "Standard hatch must simulate the base rating");
        helper.assertTrue(north.receiveEnergy(65_536, false) == 65_536 && south.receiveEnergy(100_000, false) == 65_536
            && north.receiveEnergy(1, false) == 0, "Two faces must share one hatch budget");
        helper.assertTrue(!port.upgradePowerTier(PowerPortTier.OBSIDRAX) && port.upgradePowerTier(PowerPortTier.FERROSTEEL)
            && south.receiveEnergy(2_000_000, false) == 1_048_576 - 131_072, "Upgrade order and earlier same-tick transfers must be respected");
        helper.assertTrue(chamber.getEnergyStorage().getEnergyStored() == 1_048_576, "Rated transfer must deliver all accepted FE to the actual controller");
        ItemStack packed = new ItemStack(CrystalnexusModBlocks.MACHINE_ENERGY_INPUT.get());
        IndustrialHardwareState.preserve(port, packed);
        BlockPos spare = new BlockPos(5, 2, 2);
        helper.setBlock(spare, CrystalnexusModBlocks.MACHINE_ENERGY_INPUT.get());
        BlockItem.updateCustomBlockEntityTag(helper.getLevel(), null, helper.absolutePos(spare), packed);
        MachineEnergyInputBlockEntity restored = helper.getBlockEntity(spare);
        helper.assertTrue(restored.powerTier() == PowerPortTier.FERROSTEEL && restored.controllerPos() == null,
            "Packed rated hatches retain their tier without retaining a stale controller link");
        helper.runAfterDelay(1, () -> {
            helper.assertTrue(north.receiveEnergy(2_000_000, false) == 1_048_576, "A new tick restores one upgraded hatch allowance");
            helper.succeed();
        });
    }

    @GameTest(template = "plasma_gen")
    public static void outputPortRatingsLimitActualControllerExtraction(GameTestHelper helper) {
        BlockPos controllerPos = find(helper, CrystalnexusModBlocks.PLASMA_GENERATOR_CONTROLLER.get()).getFirst();
        List<BlockPos> casing = find(helper, CrystalnexusModBlocks.TITANIUM_CARBIDE_BLOCK.get());
        helper.setBlock(casing.get(0), CrystalnexusModBlocks.MACHINE_FLUID_INPUT.get());
        helper.setBlock(casing.get(1), CrystalnexusModBlocks.MACHINE_ENERGY_OUTPUT.get());
        PlasmaGeneratorControllerBlockEntity controller = helper.getBlockEntity(controllerPos);
        helper.assertTrue(controller.validateStructureNow(), "Plasma structure must form");
        var saved = controller.saveWithFullMetadata(helper.getLevel().registryAccess());
        saved.putInt("energy", 10_000_000);
        controller.loadWithComponents(saved, helper.getLevel().registryAccess());
        MachineEnergyOutputBlockEntity port = helper.getBlockEntity(casing.get(1));
        var north = energy(helper, casing.get(1), Direction.NORTH);
        var south = energy(helper, casing.get(1), Direction.SOUTH);
        helper.assertTrue(north.extractEnergy(2_000_000, true) == 131_072 && controller.multiblockEnergyOutput().getEnergyStored() == 10_000_000,
            "Output simulation must not remove stored FE");
        helper.assertTrue(north.extractEnergy(65_536, false) == 65_536 && south.extractEnergy(100_000, false) == 65_536
            && south.extractEnergy(1, false) == 0, "One output hatch cannot be multiplied by adding faces");
        helper.assertTrue(port.upgradePowerTier(PowerPortTier.FERROSTEEL) && port.upgradePowerTier(PowerPortTier.OBSIDRAX)
            && north.extractEnergy(Integer.MAX_VALUE, false) == 8_388_608 - 131_072,
            "Obsidrax upgrade must expand the actual output transfer budget");
        helper.assertTrue(controller.multiblockEnergyOutput().getEnergyStored() == 10_000_000 - 8_388_608,
            "All exported FE must be removed from the controller's buffer exactly once");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void servicingTracksWorkAndSurvivesDismantleAndDroneRepair(GameTestHelper helper) {
        BlockPos pos = new BlockPos(3, 2, 3);
        helper.setBlock(pos, CrystalnexusModBlocks.INDUSTRIAL_CENTRIFUGE.get());
        IndustrialPlantBlockEntity machine = helper.getBlockEntity(pos);
        FluidStack feed = new FluidStack(CrystalnexusModFluids.ORE_TAILINGS.get(), 1000);
        feed.set(CrystalnexusModDataComponents.MATERIAL.get(), ResourceLocation.parse("c:iron"));
        machine.inputTank(0).fill(feed.copy(), EXECUTE);
        machine.processEnergy().receiveEnergy(8192, false);
        MachineMaintenance.recordWork(machine, MachineMaintenance.SERVICE_LIMIT - 1);
        for (int i = 0; i < 80; i++) machine.serverTick();
        helper.assertTrue(MachineMaintenance.due(machine) && machine.products().getStackInSlot(0).is(CrystalnexusModItems.IRON_DUST.get()),
            "The paid batch may finish before the next operation requires servicing");
        machine.inputTank(0).fill(feed.copy(), EXECUTE);
        machine.processEnergy().receiveEnergy(8192, false);
        for (int i = 0; i < 100; i++) machine.serverTick();
        helper.assertTrue(machine.status().equals("Maintenance required") && machine.processEnergy().getEnergyStored() == 8192
            && machine.inputTank(0).getFluidAmount() == 1000, "Worn machinery must stop before spending FE or material");
        ItemStack packed = new ItemStack(CrystalnexusModBlocks.INDUSTRIAL_CENTRIFUGE.get());
        IndustrialHardwareState.preserve(machine, packed);
        BlockPos spare = pos.east(2);
        helper.setBlock(spare, CrystalnexusModBlocks.INDUSTRIAL_CENTRIFUGE.get());
        BlockItem.updateCustomBlockEntityTag(helper.getLevel(), null, helper.absolutePos(spare), packed);
        IndustrialPlantBlockEntity restored = helper.getBlockEntity(spare);
        helper.assertTrue(MachineMaintenance.due(restored) && restored.inputTank(0).isEmpty(), "Dismantling must preserve wear without copying the processing inventory");
        var drone = CrystalnexusModEntities.UNIVERSAL_DRONE.get().create(helper.getLevel());
        drone.owner = UUID.randomUUID();
        drone.setPos(Vec3.atCenterOf(machine.getBlockPos().above()));
        drone.inventory.setStackInSlot(0, new ItemStack(CrystalnexusModItems.MAINTENANCE_KIT.get(), 2));
        var inspect = DroneNode.MACHINE_NEEDS_SERVICE.create(1, 0, 0);
        var service = DroneNode.SERVICE_MACHINE.create(2, 0, 0);
        BlockPos p = machine.getBlockPos();
        for (var node : List.of(inspect, service)) node.parameters.putIntArray("pos", new int[]{p.getX(), p.getY(), p.getZ()});
        helper.assertTrue(DroneNodeSettings.fields(DroneNode.SERVICE_MACHINE).contains("destinationSlot")
            && drone.runtime.actions.step(DroneNode.MACHINE_NEEDS_SERVICE, inspect) == 0, "LUNA must detect service due on a selected machine");
        int before = drone.battery.getEnergyStored();
        helper.assertTrue(drone.runtime.actions.step(DroneNode.SERVICE_MACHINE, service) == 0 && MachineMaintenance.work(machine) == 0
            && drone.inventory.getStackInSlot(0).getCount() == 1 && drone.battery.getEnergyStored() == before - 256,
            "LUNA must use one kit and exactly 256 FE to restore machine condition");
        helper.assertTrue(drone.runtime.actions.step(DroneNode.SERVICE_MACHINE, service) == 1 && drone.inventory.getStackInSlot(0).getCount() == 1,
            "A healthy machine must not consume another kit");
        for (int i = 0; i < 80; i++) machine.serverTick();
        helper.assertTrue(machine.inputTank(0).isEmpty() && machine.products().getStackInSlot(0).getCount() == 2,
            "Servicing must resume the original batch without losing or duplicating inputs");
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(CrystalnexusModItems.MAINTENANCE_KIT.get()));
        CrystalnexusModItems.MAINTENANCE_KIT.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
            new BlockHitResult(Vec3.atCenterOf(restored.getBlockPos()), Direction.UP, restored.getBlockPos(), false)));
        helper.assertTrue(MachineMaintenance.work(restored) == 0 && player.getMainHandItem().isEmpty(), "Manual servicing must also consume a single kit");
        helper.succeed();
    }

    private static IEnergyStorage energy(GameTestHelper helper, BlockPos pos, Direction side) {
        var storage = helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, helper.absolutePos(pos), side);
        helper.assertTrue(storage != null, "Expected rated energy capability at " + pos);
        return storage;
    }
    private static List<BlockPos> find(GameTestHelper helper, Block block) {
        List<BlockPos> found = new ArrayList<>();
        helper.forEveryBlockInStructure(pos -> { if (helper.getBlockState(pos).is(block)) found.add(pos.immutable()); });
        return found;
    }
}
