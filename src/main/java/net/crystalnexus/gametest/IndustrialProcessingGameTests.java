package net.crystalnexus.gametest;

import net.crystalnexus.block.entity.*;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.processing.MachineTier;
import net.crystalnexus.processing.MaterialProcessingCatalog;
import net.crystalnexus.procedures.DustSeparatorOnTickUpdateProcedure;
import net.crystalnexus.procedures.FluidChemicalReactionChamberOnTickUpdateProcedure;
import net.crystalnexus.procedures.RefineryOnTickUpdateProcedure;
import net.crystalnexus.util.CrushingRecipeSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("crystalnexus_industry")
@PrefixGameTestTemplate(false)
public final class IndustrialProcessingGameTests {
    @GameTest(template = "zero_point")
    public static void cableBudgetIsSharedByPushPullAndTopologyChanges(GameTestHelper helper) {
        BlockPos cable = new BlockPos(2, 4, 2);
        BlockPos source = cable.west();
        BlockPos sink = cable.east(2);
        helper.setBlock(source, CrystalnexusModBlocks.TESSERACT.get());
        helper.setBlock(cable, CrystalnexusModBlocks.BASIC_ENERGY_CABLE.get());
        helper.setBlock(cable.east(), CrystalnexusModBlocks.BASIC_ENERGY_CABLE.get());
        helper.setBlock(sink, CrystalnexusModBlocks.TESSERACT.get());
        var entry = energy(helper, cable, Direction.WEST);
        var otherEntry = energy(helper, cable.east(), Direction.NORTH);
        var input = energy(helper, source, Direction.EAST);
        var output = energy(helper, sink, Direction.WEST);
        input.receiveEnergy(10_000, false);
        helper.assertTrue(entry.receiveEnergy(1500, true) == 1500 && output.getEnergyStored() == 0,
            "Simulation must preserve the unspent network budget");
        helper.assertTrue(entry.receiveEnergy(1000, false) == 1000, "The first transfer must succeed");
        EnergyCableNetworkManager.tick(helper.getLevel());
        helper.assertTrue(output.getEnergyStored() == 2048 && input.getEnergyStored() == 8952,
            "An automatic pull may only use the 1048 FE remaining after the push");
        helper.assertTrue(otherEntry.receiveEnergy(1, true) == 0 && otherEntry.receiveEnergy(1, false) == 0,
            "Another entry point must share the same exhausted per-tick budget");
        EnergyCableNetworkManager.invalidate(helper.getLevel(), helper.absolutePos(cable));
        helper.assertTrue(entry.receiveEnergy(1, false) == 0, "A topology rebuild must preserve usage this tick");
        helper.runAfterDelay(1, () -> {
            int previouslyStored = output.getEnergyStored();
            int remaining = entry.receiveEnergy(2048, true);
            // The server's own automatic transfer may already have used some or all of the new tick.
            helper.assertTrue(previouslyStored > 2048 || remaining > 0, "A new tick must restore network throughput");
            entry.receiveEnergy(2048, false);
            helper.assertTrue(output.getEnergyStored() <= 4096, "The second tick must also have an aggregate cap");
            helper.succeed();
        });
    }

    @GameTest(template = "zero_point")
    public static void standaloneMetalsHaveDustsAndSmeltingRecipes(GameTestHelper helper) {
        ItemStack[] inputs = {new ItemStack(Items.RAW_IRON), new ItemStack(Items.RAW_COPPER), new ItemStack(Items.RAW_GOLD)};
        var dusts = new net.minecraft.world.item.Item[]{
            CrystalnexusModItems.IRON_DUST.get(), CrystalnexusModItems.COPPER_DUST.get(), CrystalnexusModItems.GOLD_DUST.get()};
        for (int i = 0; i < inputs.length; i++) {
            ItemStack result = CrushingRecipeSupport.findResult(helper.getLevel(), inputs[i], MachineTier.CRYSTAL);
            helper.assertTrue(result.is(dusts[i]) && result.getCount() == 2, "Standalone crusher must produce two metal dusts: " + inputs[i]);
            var smelting = helper.getLevel().getRecipeManager().getRecipeFor(
                net.minecraft.world.item.crafting.RecipeType.SMELTING,
                new net.minecraft.world.item.crafting.SingleRecipeInput(result), helper.getLevel());
            helper.assertTrue(smelting.isPresent(), "Native dust must have a usable smelting recipe");
        }
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void waterWashingRecoversDustAndRecyclesTailings(GameTestHelper helper) {
        BlockPos washerPos = new BlockPos(1, 1, 1);
        BlockPos pipePos = washerPos.east();
        BlockPos refineryPos = pipePos.east();
        helper.setBlock(washerPos, CrystalnexusModBlocks.ORE_WASHER.get());
        helper.setBlock(pipePos, CrystalnexusModBlocks.COPPER_FLUID_PIPE.get());
        helper.setBlock(refineryPos, CrystalnexusModBlocks.REFINERY.get());
        FluidChemicalReactionChamberBlockEntity washer = helper.getBlockEntity(washerPos);
        PipeStraightBlockEntity pipe = helper.getBlockEntity(pipePos);
        RefineryBlockEntity refinery = helper.getBlockEntity(refineryPos);
        washer.setItem(0, new ItemStack(Items.RAW_IRON, 4));
        washer.getTank(0).fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
        charge(washer.getEnergyStorage(), 4 * 4096);
        for (int tick = 0; tick < 405; tick++) {
            FluidChemicalReactionChamberOnTickUpdateProcedure.execute(helper.getLevel(), washer.getBlockPos());
            pipe.serverTick();
        }
        helper.assertTrue(washer.getItem(0).isEmpty() && washer.getItem(2).is(CrystalnexusModItems.IRON_DUST.get())
            && washer.getItem(2).getCount() == 8 && washer.getEnergyStorage().getEnergyStored() == 0,
            "Four washes must yield eight dusts and spend four complete energy costs");
        FluidStack tailings = refinery.getTank(0).getFluid();
        helper.assertTrue(tailings.getAmount() == 1000
            && MaterialProcessingCatalog.tailingsMaterial(tailings).orElseThrow().equals(ResourceLocation.parse("c:iron")),
            "Transport must preserve the full identified wash residue");
        FluidStack otherTailings = new FluidStack(CrystalnexusModFluids.ORE_TAILINGS.get(), 250);
        otherTailings.set(net.crystalnexus.init.CrystalnexusModDataComponents.MATERIAL.get(), ResourceLocation.parse("c:copper"));
        helper.assertTrue(refinery.getTank(0).fill(otherTailings, IFluidHandler.FluidAction.SIMULATE) == 0,
            "Different material tailings must remain separate");
        charge(refinery.getEnergyStorage(), 4096);
        for (int i = 0; i < 101; i++) RefineryOnTickUpdateProcedure.execute(helper.getLevel(), refinery.getBlockPos());
        helper.assertTrue(refinery.getItem(1).is(CrystalnexusModItems.IRON_DUST.get())
            && refinery.getItem(1).getCount() == 1 && refinery.getTank(0).isEmpty()
            && refinery.getTank(1).getFluid().is(Fluids.WATER) && refinery.getTank(1).getFluidAmount() == 750,
            "Tailings refining must recover the ninth dust and return 750 mB of water");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void acidLeachingProducesByproductsAndRequiresWasteHandling(GameTestHelper helper) {
        BlockPos chamberPos = new BlockPos(1, 1, 1);
        BlockPos refineryPos = chamberPos.east(2);
        helper.setBlock(chamberPos, CrystalnexusModBlocks.FLUID_CHEMICAL_REACTION_CHAMBER.get());
        helper.setBlock(refineryPos, CrystalnexusModBlocks.REFINERY.get());
        FluidChemicalReactionChamberBlockEntity chamber = helper.getBlockEntity(chamberPos);
        RefineryBlockEntity refinery = helper.getBlockEntity(refineryPos);
        chamber.setItem(0, new ItemStack(Items.RAW_IRON));
        chamber.getTank(0).fill(new FluidStack(CrystalnexusModFluids.SULFURIC_ACID.get(), 100), IFluidHandler.FluidAction.EXECUTE);
        chamber.setItem(2, new ItemStack(Items.COBBLESTONE));
        charge(chamber.getEnergyStorage(), 4096);
        for (int i = 0; i < 101; i++) FluidChemicalReactionChamberOnTickUpdateProcedure.execute(helper.getLevel(), chamber.getBlockPos());
        helper.assertTrue(chamber.getItem(0).is(Items.RAW_IRON) && chamber.getTank(0).getFluidAmount() == 100
            && chamber.getEnergyStorage().getEnergyStored() == 4096, "Blocked byproduct output must preserve every input");
        chamber.setItem(2, ItemStack.EMPTY);
        for (int i = 0; i < 101; i++) FluidChemicalReactionChamberOnTickUpdateProcedure.execute(helper.getLevel(), chamber.getBlockPos());
        helper.assertTrue(chamber.getItem(2).is(CrystalnexusModItems.COPPER_NUGGET.get())
            && chamber.getTank(2).getFluidAmount() == 1000 && chamber.getItem(0).isEmpty(),
            "Iron leaching must produce a trace copper nugget and one bucket of mineral slurry");
        refinery.getTank(0).fill(chamber.getTank(2).drain(1000, IFluidHandler.FluidAction.EXECUTE),
            IFluidHandler.FluidAction.EXECUTE);
        refinery.getTank(1).fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
        charge(refinery.getEnergyStorage(), 4096);
        for (int i = 0; i < 101; i++) RefineryOnTickUpdateProcedure.execute(helper.getLevel(), refinery.getBlockPos());
        helper.assertTrue(refinery.getItem(1).isEmpty() && refinery.getTank(0).getFluidAmount() == 1000,
            "Refining must stall until its acidic residue can be stored");
        refinery.getTank(1).setFluid(FluidStack.EMPTY);
        for (int i = 0; i < 101; i++) RefineryOnTickUpdateProcedure.execute(helper.getLevel(), refinery.getBlockPos());
        helper.assertTrue(refinery.getItem(1).is(CrystalnexusModItems.IRON_DUST.get())
            && refinery.getItem(1).getCount() == 3 && refinery.getTank(0).isEmpty()
            && refinery.getTank(1).getFluid().is(CrystalnexusModFluids.ACIDIC_SLURRY.get())
            && refinery.getTank(1).getFluidAmount() == 100,
            "One raw ore must yield exactly three dusts and acid residue");
        chamber.setItem(2, ItemStack.EMPTY);
        chamber.setItem(0, new ItemStack(Items.CALCITE));
        chamber.getTank(0).fill(refinery.getTank(1).drain(100, IFluidHandler.FluidAction.EXECUTE),
            IFluidHandler.FluidAction.EXECUTE);
        charge(chamber.getEnergyStorage(), 4096);
        for (int i = 0; i < 101; i++) FluidChemicalReactionChamberOnTickUpdateProcedure.execute(helper.getLevel(), chamber.getBlockPos());
        helper.assertTrue(chamber.getTank(2).getFluid().is(CrystalnexusModFluids.SULFURIC_ACID.get())
            && chamber.getTank(2).getFluidAmount() == 50 && chamber.getItem(0).isEmpty(),
            "Acid recovery must close half of the reagent loop");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void separationPreservesMaterialValue(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, CrystalnexusModBlocks.DUST_SEPARATOR.get());
        DustSeparatorBlockEntity separator = helper.getBlockEntity(pos);
        separator.setItem(0, new ItemStack(CrystalnexusModItems.COPPER_DUST.get()));
        charge(separator.getEnergyStorage(), 4096);
        BlockPos absolute = separator.getBlockPos();
        for (int i = 0; i < 101; i++)
            DustSeparatorOnTickUpdateProcedure.execute(helper.getLevel(), absolute.getX(), absolute.getY(), absolute.getZ());
        helper.assertTrue(separator.getItem(1).is(CrystalnexusModItems.COPPER_NUGGET.get())
            && separator.getItem(1).getCount() == 9 && separator.getItem(0).isEmpty(),
            "One dust must produce at most one ingot-equivalent of nuggets");
        helper.succeed();
    }

    private static IEnergyStorage energy(GameTestHelper helper, BlockPos pos, Direction side) {
        return java.util.Objects.requireNonNull(helper.getLevel().getCapability(
            Capabilities.EnergyStorage.BLOCK, helper.absolutePos(pos), side));
    }

    private static void charge(IEnergyStorage energy, int target) {
        while (energy.getEnergyStored() < target) {
            if (energy.receiveEnergy(target - energy.getEnergyStored(), false) <= 0)
                throw new IllegalStateException("Test energy budget exceeds storage capacity");
        }
    }
}
