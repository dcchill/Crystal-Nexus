package net.crystalnexus.gametest;

import net.crystalnexus.block.entity.EnergyExtractorBlockEntity;
import net.crystalnexus.block.entity.MatterTransmutationTableBlockEntity;
import net.crystalnexus.block.entity.ReactionChamberComputerBlockEntity;
import net.crystalnexus.block.entity.SolarSimulatorControllerBlockEntity;
import net.crystalnexus.block.entity.ZeroPointBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.jei_recipes.MatterTransmutationRecipe;
import net.crystalnexus.procedures.MatterTransmutationTableOnTickUpdateProcedure;
import net.crystalnexus.procedures.ReactionComputerOnTickUpdateProcedure;
import net.crystalnexus.procedures.EnergyExtractorOnTickUpdateProcedure;
import net.crystalnexus.procedures.ZeroPointMultiblockCheckProcedure;
import net.crystalnexus.util.EeMatterEconomy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("crystalnexus_cosmic")
@PrefixGameTestTemplate(false)
public final class StellarIndustryGameTests {
    @GameTest(template = "zero_point")
    public static void matterTransmutationPreservesExactPaidEnergyAndEmptyRingSlots(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, CrystalnexusModBlocks.MATTER_TRANSMUTATION_TABLE.get());
        MatterTransmutationTableBlockEntity table = helper.getBlockEntity(pos);
        var recipe = recipe(helper, "ee_matter_to_copper");
        helper.assertTrue(recipe.getInputCount(0) == 3 && recipe.getInputCount(1) == 0 && recipe.getInputCount(4) == 1,
            "Material transmutation must use counted matter, a seed and real empty positions");
        var buffer = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), helper.getLevel().registryAccess());
        try {
            MatterTransmutationRecipe.Serializer.STREAM_CODEC.encode(buffer, recipe);
            var decoded = MatterTransmutationRecipe.Serializer.STREAM_CODEC.decode(buffer);
            helper.assertTrue(decoded.energyCost() == recipe.energyCost() && decoded.duration() == recipe.duration()
                && decoded.emptySlot(1) && decoded.getInputCount(0) == 3, "The networked recipe must retain the energy budget and empty positions");
        } finally { buffer.release(); }
        table.setItem(0, new ItemStack(CrystalnexusModItems.EE_MATTER.get(), 3));
        table.setItem(1, new ItemStack(Items.RAW_COPPER));
        table.setItem(8, new ItemStack(Items.STONE, 64));
        table.getEnergyStorage().receiveEnergy(1000, false);
        tick(table);
        helper.assertTrue(table.getItem(4).is(Items.RAW_COPPER) && table.getItem(1).isEmpty()
            && table.getEnergyStorage().getEnergyStored() == 1000, "Pooling must arrange the complete ring without spending FE against a blocked output");
        table.setItem(8, ItemStack.EMPTY);
        tick(table);
        helper.assertTrue(table.getPersistentData().getInt("transmutePaid") == 1000 && table.getItem(0).getCount() == 3,
            "Partial payment must persist without premature input consumption");
        var saved = table.saveWithFullMetadata(helper.getLevel().registryAccess());
        table.loadWithComponents(saved, helper.getLevel().registryAccess());
        int remaining = recipe.energyCost() - 1000;
        for (int i = 0; i < 5000 && table.getItem(8).isEmpty(); i++) {
            remaining -= table.getEnergyStorage().receiveEnergy(remaining, false);
            tick(table);
        }
        helper.assertTrue(remaining == 0 && table.getEnergyStorage().getEnergyStored() == 0
            && table.getItem(8).is(Items.COPPER_BLOCK) && table.getItem(8).getCount() == 4
            && table.getItem(0).isEmpty() && table.getItem(4).isEmpty(), "The complete recipe must consume exactly its reserved FE and material seed");
        table.setItem(8, ItemStack.EMPTY);
        table.setItem(0, new ItemStack(CrystalnexusModItems.EE_MATTER.get(), 2));
        table.setItem(4, new ItemStack(Items.GRAVEL));
        int sandCost = recipe(helper, "ee_matter_to_sand").energyCost();
        table.getEnergyStorage().receiveEnergy(100, false);
        tick(table);
        helper.assertTrue(table.getPersistentData().getInt("transmutePaid") == 100, "A new batch must track payment independently");
        table.setItem(4, new ItemStack(Items.CHARCOAL));
        tick(table);
        helper.assertTrue(table.getPersistentData().getInt("transmutePaid") == 0 && table.getPersistentData().getDouble("progress") == 0
            && table.getPersistentData().getInt("transmuteCost") == sandCost, "Changing the material seed must discard progress paid toward another transformation");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void matterCreationAndExtractionHaveAConservedEnergyBudget(GameTestHelper helper) {
        for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 3, 3, 3)) helper.setBlock(p, CrystalnexusModBlocks.REACTION_CHAMBER_BLOCK.get());
        helper.setBlock(new BlockPos(2, 2, 2), CrystalnexusModBlocks.REACTION_CHAMBER_CORE.get());
        BlockPos controllerPos = new BlockPos(2, 2, 1);
        helper.setBlock(controllerPos, CrystalnexusModBlocks.REACTION_CHAMBER_COMPUTER.get());
        ReactionChamberComputerBlockEntity chamber = helper.getBlockEntity(controllerPos);
        charge(chamber.getEnergyStorage(), EeMatterEconomy.CREATION_FE_PER_ITEM - 1);
        for (int i = 0; i < 55; i++) reactionTick(chamber);
        helper.assertTrue(chamber.getItem(0).isEmpty() && chamber.getEnergyStorage().getEnergyStored() == EeMatterEconomy.CREATION_FE_PER_ITEM - 1,
            "A formed chamber cannot create matter with one FE missing");
        chamber.getEnergyStorage().receiveEnergy(1, false);
        for (int i = 0; i < 55; i++) reactionTick(chamber);
        helper.assertTrue(chamber.getItem(0).is(CrystalnexusModItems.EE_MATTER.get()) && chamber.getItem(0).getCount() == 1
            && chamber.getEnergyStorage().getEnergyStored() == 0, "Matter creation must debit all 10,240,000 FE");
        BlockPos extractorPos = new BlockPos(5, 1, 1);
        helper.setBlock(extractorPos, CrystalnexusModBlocks.ENERGY_EXTRACTOR.get());
        EnergyExtractorBlockEntity extractor = helper.getBlockEntity(extractorPos);
        extractor.setItem(0, chamber.removeItem(0, 1));
        BlockPos absolute = extractor.getBlockPos();
        for (int i = 0; i < 201; i++) EnergyExtractorOnTickUpdateProcedure.execute(helper.getLevel(), absolute.getX(), absolute.getY(), absolute.getZ());
        helper.assertTrue(extractor.getItem(0).isEmpty() && extractor.getItem(2).is(CrystalnexusModItems.UNSTABLE_EE_MATTER.get())
            && extractor.getEnergyStorage().getEnergyStored() == EeMatterEconomy.EXTRACTION_FE_PER_ITEM,
            "Extraction must return only 40 percent of the original FE and one spent byproduct");
        var automation = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, absolute, null);
        helper.assertTrue(automation.extractItem(2, 1, true).is(CrystalnexusModItems.UNSTABLE_EE_MATTER.get())
            && automation.extractItem(2, 1, false).is(CrystalnexusModItems.UNSTABLE_EE_MATTER.get()) && extractor.getItem(2).isEmpty(), "Spent matter must be available through automation");
        helper.succeed();
    }

    @GameTest(template = "zero_point_commissioning")
    public static void zeroPointLegacyCommissioningIsPreserved(GameTestHelper helper) {
        var stabilizerRecipe = recipe(helper, "stellar_stabilizer");
        ItemStack freshStar = new ItemStack(CrystalnexusModItems.BLUE_STAR.get());
        ItemStack wornStar = freshStar.copy();
        wornStar.setDamageValue(1);
        helper.assertTrue(stabilizerRecipe.getResultItem(helper.getLevel().registryAccess()).is(CrystalnexusModItems.STELLAR_STABILIZER.get())
            && stabilizerRecipe.energyCost() == 128_000_000 && stabilizerRecipe.getIngredients().getFirst().test(freshStar)
            && !stabilizerRecipe.getIngredients().getFirst().test(wornStar), "Stabilizer requires a fresh Blue Star");
        BlockPos center = new BlockPos(12, 2, 12);
        ZeroPointBlockEntity legacy = helper.getBlockEntity(center);
        helper.assertTrue(legacy.isCommissioned() && legacy.isLegacy(), "Operating legacy Zero Point must retain commissioning");
        BlockPos batteryPos = center.above();
        helper.setBlock(batteryPos, CrystalnexusModBlocks.BATTERY.get());
        var battery = helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, helper.absolutePos(batteryPos), Direction.DOWN);
        zeroTick(legacy);
        helper.assertTrue(battery != null && battery.getEnergyStored() > 0, "Legacy ring still generates power");
        var data = legacy.saveWithFullMetadata(helper.getLevel().registryAccess());
        legacy.loadWithComponents(data, helper.getLevel().registryAccess());
        helper.assertTrue(legacy.isLegacy() && legacy.isCommissioned(), "Legacy layout survives saving");
        helper.setBlock(center, Blocks.AIR);
        helper.setBlock(center, CrystalnexusModBlocks.ZERO_POINT.get());
        ZeroPointBlockEntity machine = helper.getBlockEntity(center);
        int previous = battery.getEnergyStored();
        zeroTick(machine);
        helper.assertTrue(!machine.isLegacy() && !machine.isCommissioned() && battery.getEnergyStored() == previous,
            "Replacing the core requires the upgraded containment facility");
        helper.succeed();
    }

    @GameTest(template = "zero_point_v2", timeoutTicks = 750)
    public static void zeroPointContainmentChargesAndGeneratesThroughRealPorts(GameTestHelper helper) {
        BlockPos center = new BlockPos(24, 25, 24);
        ZeroPointBlockEntity machine = helper.getBlockEntity(center);
        zeroTick(machine);
        helper.assertTrue(machine.isFormed() && machine.matchingBlocks() == 2424 && !machine.isCommissioned(),
            "The actual upgraded 49-block template must form uncommissioned");
        var input = helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK,
            helper.absolutePos(center.above(24)), Direction.UP);
        var output = helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK,
            helper.absolutePos(center.east(24)), Direction.EAST);
        helper.assertTrue(input != null && output != null && input.receiveEnergy(100, false) == 0
            && output.extractEnergy(100, false) == 0, "Ports must wait for the star and commissioning");
        ItemStack worn = new ItemStack(CrystalnexusModItems.ZERO_STAR.get());
        worn.setDamageValue(1);
        helper.assertTrue(!machine.offerStar(worn) && worn.getCount() == 1, "A worn star cannot commission the facility");
        ItemStack star = new ItemStack(CrystalnexusModItems.ZERO_STAR.get());
        helper.assertTrue(machine.offerStar(star) && star.isEmpty(), "A fresh star is inserted exactly once");
        helper.assertTrue(input.receiveEnergy(100, true) == 100 && machine.startupEnergy() == 0
            && input.receiveEnergy(100, false) == 100, "Simulation must preserve startup energy and real port input must count");
        var data = machine.saveWithFullMetadata(helper.getLevel().registryAccess());
        machine.loadWithComponents(data, helper.getLevel().registryAccess());
        helper.assertTrue(machine.startupEnergy() == 100 && !machine.getItem(0).isEmpty(), "Partial charge and star persist");
        // Supply the remaining large FE budget in two installments through the controller's port target.
        var charge = machine.multiblockEnergyInput();
        helper.assertTrue(charge.receiveEnergy(Integer.MAX_VALUE, false) == 1_999_999_900
            && charge.receiveEnergy(Integer.MAX_VALUE, false) == 2_000_000_000
            && charge.receiveEnergy(1, false) == 0, "Startup must accept exactly four billion FE");
        helper.assertTrue(!machine.isCommissioned() && output.extractEnergy(100, false) == 0, "Synchronization must finish before generation");
        helper.runAfterDelay(ZeroPointBlockEntity.SYNC_TICKS + 5, () -> {
            helper.assertTrue(machine.isCommissioned() && machine.getItem(0).isEmpty(), "Synchronization consumes the fresh star once");
            int portAmount = output.extractEnergy(Integer.MAX_VALUE, false);
            helper.assertTrue(portAmount == 131_072, "Real output port respects its standard tier");
            int delivered = portAmount;
            for (BlockPos terminal : java.util.List.of(center.west(24), center.north(24), center.south(24))) {
                net.crystalnexus.block.entity.MachineEnergyOutputBlockEntity hatch = helper.getBlockEntity(terminal);
                hatch.upgradePowerTier(net.crystalnexus.energy.PowerPortTier.FERROSTEEL);
                hatch.upgradePowerTier(net.crystalnexus.energy.PowerPortTier.OBSIDRAX);
                var energy = helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, helper.absolutePos(terminal), Direction.UP);
                delivered += energy.extractEnergy(Integer.MAX_VALUE, false);
            }
            helper.assertTrue(delivered == machine.outputLimit() && output.extractEnergy(1, false) == 0,
                "All four real output ports share the configured generation budget");
            BlockPos coil = center.offset(17, 2, 0);
            BlockPos secondCoil = center.offset(17, -2, 0);
            helper.setBlock(coil, Blocks.AIR);
            helper.setBlock(secondCoil, Blocks.AIR);
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(!machine.isFormed() && output.extractEnergy(100, false) == 0, "Broken containment disables generation");
                var player = net.neoforged.neoforge.common.util.FakePlayerFactory.get(helper.getLevel(),
                    new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "zero-plan"));
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(CrystalnexusModItems.MULTIBLOCK_PLANS.get()));
                ItemStack plan = player.getMainHandItem();
                var hit = new net.minecraft.world.phys.BlockHitResult(machine.getBlockPos().getCenter(), Direction.UP, machine.getBlockPos(), false);
                var context = new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
                plan.getItem().useOn(context);
                helper.assertTrue(net.crystalnexus.item.MultiblockPlansItem.readPlan(helper.getLevel(), machine.getBlockPos(), plan).size() == 2424,
                    "Plan uses the same centered structure as validation");
                player.getInventory().setItem(1, new ItemStack(CrystalnexusModItems.ZERO_POINT_FIELD_COIL.get()));
                plan.getItem().useOn(context);
                helper.assertTrue(player.getInventory().getItem(1).isEmpty()
                    && helper.getBlockState(coil).isAir() != helper.getBlockState(secondCoil).isAir(),
                    "One supplied coil repairs exactly one position");
                player.getInventory().setItem(1, new ItemStack(CrystalnexusModItems.ZERO_POINT_FIELD_COIL.get()));
                plan.getItem().useOn(context);
                helper.assertTrue(player.getInventory().getItem(1).isEmpty()
                    && helper.getBlockState(coil).is(CrystalnexusModBlocks.ZERO_POINT_FIELD_COIL.get())
                    && helper.getBlockState(secondCoil).is(CrystalnexusModBlocks.ZERO_POINT_FIELD_COIL.get()), "Repeated use completes the plan from a second supply run");
                helper.runAfterDelay(2, () -> {
                    helper.assertTrue(machine.isFormed() && machine.isCommissioned() && output.extractEnergy(100, false) == 100,
                        "Repaired containment resumes without another star or charge");
                    var saved = machine.saveWithFullMetadata(helper.getLevel().registryAccess());
                    machine.loadWithComponents(saved, helper.getLevel().registryAccess());
                    helper.assertTrue(machine.isCommissioned() && !machine.isLegacy() && machine.startupEnergy() == ZeroPointBlockEntity.STARTUP_COST,
                        "Versioned commissioning and long charge survive a reload");
                    helper.succeed();
                });
            });
        });
    }

    @GameTest(template = "solar_sim")
    public static void solarSimulatorAcceptsPortsInCurrentObsidraxTemplate(GameTestHelper helper) {
        BlockPos controllerPos = null;
        java.util.List<BlockPos> casing = new java.util.ArrayList<>();
        for (BlockPos cursor : BlockPos.betweenClosed(0, 1, 0, 22, 23, 22)) {
            if (helper.getBlockState(cursor).is(CrystalnexusModBlocks.SOLAR_SIMULATOR_CONTROLLER.get())) controllerPos = cursor.immutable();
            if (helper.getBlockState(cursor).is(CrystalnexusModBlocks.TUNGSTEN_BLOCK.get())) casing.add(cursor.immutable());
        }
        helper.assertTrue(controllerPos != null && casing.size() >= 3, "The current simulator template must expose port positions");
        SolarSimulatorControllerBlockEntity controller = helper.getBlockEntity(controllerPos);
        helper.setBlock(casing.get(0), CrystalnexusModBlocks.MACHINE_ENERGY_INPUT.get());
        helper.setBlock(casing.get(1), CrystalnexusModBlocks.MULTIBLOCK_ITEM_OUTPUT.get());
        helper.assertTrue(controller.validateStructureNow(), "Simulator must form from its actual Obsidrax template with input and output hatches");
        helper.succeed();
    }

    private static MatterTransmutationRecipe recipe(GameTestHelper helper, String path) {
        return (MatterTransmutationRecipe) helper.getLevel().getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("crystalnexus", path)).orElseThrow().value();
    }
    private static void charge(IEnergyStorage storage, int amount) {
        while (amount > 0) { int moved = storage.receiveEnergy(amount, false); if (moved == 0) throw new IllegalStateException("Insufficient charge capacity"); amount -= moved; }
    }
    private static void tick(MatterTransmutationTableBlockEntity machine) { BlockPos p = machine.getBlockPos(); MatterTransmutationTableOnTickUpdateProcedure.execute(machine.getLevel(), p.getX(), p.getY(), p.getZ()); }
    private static void reactionTick(ReactionChamberComputerBlockEntity machine) { BlockPos p = machine.getBlockPos(); ReactionComputerOnTickUpdateProcedure.execute(machine.getLevel(), p.getX(), p.getY(), p.getZ()); }
    private static void zeroTick(ZeroPointBlockEntity machine) { BlockPos p = machine.getBlockPos(); ZeroPointMultiblockCheckProcedure.execute(machine.getLevel(), p.getX(), p.getY(), p.getZ()); }
}
