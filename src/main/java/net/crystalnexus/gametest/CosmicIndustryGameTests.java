package net.crystalnexus.gametest;

import net.crystalnexus.block.entity.ElectromagnetBlockEntity;
import net.crystalnexus.block.entity.ParticleAcceleratorControllerBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.jei_recipes.AcceleratorJeiRecipe;
import net.crystalnexus.procedures.ParticleAcceleratorControllerOnTickUpdateProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;

@GameTestHolder("crystalnexus_cosmic")
@PrefixGameTestTemplate(false)
public final class CosmicIndustryGameTests {
    @GameTest(template = "zero_point")
    public static void acceleratorBasicRecipeCannotCarryProgressToDifferentTarget(GameTestHelper helper) {
        var machine = accelerator(helper, new BlockPos(1, 1, 1));
        var magnets = linear(helper, new BlockPos(1, 1, 1), 1);
        var storage = magnets.getFirst().getEnergyStorage();
        machine.setItem(0, new ItemStack(CrystalnexusModItems.AMETHYST_DUST.get()));
        storage.receiveEnergy(10_240, false);
        tick(machine);
        helper.assertTrue(progress(machine) == 1 && storage.getEnergyStored() == 5120,
            "Basic separation must run with its legacy FE budget and no coolant");
        machine.setItem(0, new ItemStack(CrystalnexusModItems.LAPIS_DUST.get()));
        tick(machine);
        helper.assertTrue(progress(machine) == 1 && storage.getEnergyStored() == 0,
            "Changing to a different recipe must start a new beam cycle");
        tick(machine);
        helper.assertTrue(progress(machine) == 1, "An unpowered magnet must not advance progress");
        var saved = machine.saveWithFullMetadata(helper.getLevel().registryAccess());
        machine.loadWithComponents(saved, helper.getLevel().registryAccess());
        storage.receiveEnergy(5120, false);
        tick(machine);
        helper.assertTrue(progress(machine) == 2, "A saved powered batch must resume with the same recipe and geometry");
        var inv = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, machine.getBlockPos(), null);
        helper.assertTrue(inv.extractItem(0, 1, true).isEmpty(), "Unsided automation must not extract target items");
        machine.setItem(1, new ItemStack(Items.QUARTZ, 4));
        helper.assertTrue(inv.extractItem(1, 2, true).getCount() == 2 && machine.getItem(1).getCount() == 4
            && inv.extractItem(1, 2, false).getCount() == 2 && machine.getItem(1).getCount() == 2,
            "Product extraction must simulate and commit without modifying the offered stack");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void cooledObsidraxBeamBackpressureAndExactPower(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        var machine = accelerator(helper, pos);
        var magnets = linear(helper, pos, 2);
        machine.setItem(0, new ItemStack(CrystalnexusModItems.OBSIDIAN_DUST.get()));
        var input = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, machine.getBlockPos(), Direction.UP);
        var output = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, machine.getBlockPos(), Direction.NORTH);
        helper.assertTrue(input != null && output != null && input.drain(100, SIMULATE).isEmpty(), "Beam fluids must have sided capabilities");
        magnets.getFirst().getEnergyStorage().receiveEnergy(4096, false);
        tick(machine);
        helper.assertTrue(status(machine).equals("Waiting for cooling water") && magnets.getFirst().getEnergyStorage().getEnergyStored() == 4096,
            "Water shortage must stall before spending magnet energy");
        input.fill(new FluidStack(Fluids.WATER, 250), EXECUTE);
        machine.hotCoolant().fill(new FluidStack(CrystalnexusModFluids.HOT_COOLANT.get(), 16_000), EXECUTE);
        tick(machine);
        helper.assertTrue(status(machine).equals("Hot coolant output full") && progress(machine) == 0, "Blocked thermal recovery must stall");
        helper.assertTrue(output.fill(new FluidStack(Fluids.WATER, 200), SIMULATE) == 0 && output.drain(16_000, EXECUTE).getAmount() == 16_000,
            "Hot coolant return port must only extract its dedicated product");
        tick(machine);
        helper.assertTrue(status(machine).equals("Insufficient magnet power") && magnets.getFirst().getEnergyStorage().getEnergyStored() == 4096,
            "One unpowered magnet must never drain another magnet");
        for (int slot : new int[]{1, 5, 6, 7}) machine.setItem(slot, new ItemStack(Items.STONE, 64));
        magnets.getLast().getEnergyStorage().receiveEnergy(4096, false);
        tick(machine);
        helper.assertTrue(status(machine).equals("Item output full") && magnets.getLast().getEnergyStorage().getEnergyStored() == 4096,
            "Every solid product must fit before paying for work");
        for (int slot : new int[]{1, 5, 6, 7}) machine.setItem(slot, ItemStack.EMPTY);
        int duration = recipe(helper, "accelerator_obsidrax_dust").beam().duration(2);
        for (int i = 0; i < duration; i++) {
            for (var magnet : magnets) if (magnet.getEnergyStorage().getEnergyStored() == 0) magnet.getEnergyStorage().receiveEnergy(4096, false);
            tick(machine);
            helper.assertTrue(magnets.stream().allMatch(magnet -> magnet.getEnergyStorage().getEnergyStored() == 0), "Each completed tick must debit 8,192 FE exactly");
        }
        helper.assertTrue(machine.getItem(0).isEmpty() && machine.getItem(1).is(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("crystalnexus:obsidrax_dust")))
            && machine.getItem(5).getCount() == 2 && machine.coolant().isEmpty() && output.drain(250, SIMULATE).getAmount() == 250,
            "Beam synthesis must produce each solid and coolant output exactly once");
        helper.succeed();
    }

    @GameTest(template = "zero_point")
    public static void irradiationNeedsActualRingAndReactorFlux(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        var machine = accelerator(helper, pos);
        var magnets = linear(helper, pos, 3);
        machine.setItem(0, new ItemStack(Items.REDSTONE));
        machine.setItem(2, new ItemStack(Items.REDSTONE));
        tick(machine);
        helper.assertTrue(status(machine).equals("Closed ring required"), "An open linac must reject an irradiation beam");
        // Complete a 6 x 3 ring whose front straight segment is itself long enough to be a linac.
        for (int x = 1; x <= 6; x++) helper.setBlock(new BlockPos(x, 1, 3), CrystalnexusModBlocks.PARTICLE_ACCELERATOR_TUBE.get());
        helper.setBlock(new BlockPos(1, 1, 2), CrystalnexusModBlocks.PARTICLE_ACCELERATOR_TUBE.get());
        helper.setBlock(new BlockPos(6, 1, 2), CrystalnexusModBlocks.PARTICLE_ACCELERATOR_TUBE.get());
        tick(machine);
        helper.assertTrue(machine.getPersistentData().getDouble("ringMode") == 1 && status(machine).equals("Waiting for cooling water"),
            "A closed horizontal ring must be recognized before the straight segment");
        machine.coolant().fill(new FluidStack(Fluids.WATER, 500), EXECUTE);
        machine.reagent().fill(new FluidStack(CrystalnexusModFluids.ARGON.get(), 350), EXECUTE);
        tick(machine);
        helper.assertTrue(status(machine).equals("Waiting for beam reagent"), "Argon must not substitute for reactor neutron flux");
        var purge = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, machine.getBlockPos(), Direction.SOUTH);
        helper.assertTrue(purge.drain(350, EXECUTE).getAmount() == 350 && machine.reagent().isEmpty(),
            "The reagent return port must let players recover an incompatible feed without breaking the controller");
        machine.reagent().fill(new FluidStack(CrystalnexusModFluids.NEUTRON_FLUX.get(), 350), EXECUTE);
        var saved = machine.saveWithFullMetadata(helper.getLevel().registryAccess());
        machine.loadWithComponents(saved, helper.getLevel().registryAccess());
        helper.assertTrue(machine.reagent().getFluid().is(CrystalnexusModFluids.NEUTRON_FLUX.get()) && machine.coolant().getFluidAmount() == 500,
            "Coolant and irradiation reagent must survive world reload");
        var original = recipe(helper, "accelerator_neutronic_redstone");
        var buffer = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), helper.getLevel().registryAccess());
        try {
            AcceleratorJeiRecipe.Serializer.STREAM_CODEC.encode(buffer, original);
            var decoded = AcceleratorJeiRecipe.Serializer.STREAM_CODEC.decode(buffer);
            helper.assertTrue(decoded.beam().ringRequired() && decoded.beam().minMagnets() == 3
                && decoded.beam().coolant() == 500 && decoded.beam().energyPerTick() == 8192
                && decoded.beam().reagent().orElseThrow().is(CrystalnexusModFluids.NEUTRON_FLUX.get())
                && decoded.beam().reagent().orElseThrow().getAmount() == 350 && decoded.getOutputs().getFirst().getCount() == 2,
                "The recipe network round trip must retain all beam conditions and output counts");
        } finally { buffer.release(); }
        int duration = original.beam().duration(3);
        for (int i = 0; i < duration; i++) {
            for (var magnet : magnets) magnet.getEnergyStorage().receiveEnergy(2731, false);
            int before = magnets.stream().mapToInt(magnet -> magnet.getEnergyStorage().getEnergyStored()).sum();
            tick(machine);
            int after = magnets.stream().mapToInt(magnet -> magnet.getEnergyStorage().getEnergyStored()).sum();
            helper.assertTrue(before - after == 8192, "Magnet remainder must preserve total FE cost");
        }
        helper.assertTrue(machine.getItem(0).isEmpty() && machine.getItem(2).isEmpty()
            && machine.getItem(1).is(CrystalnexusModItems.NEUTRONIC_REDSTONE.get()) && machine.getItem(1).getCount() == 2
            && machine.reagent().isEmpty() && machine.coolant().isEmpty() && machine.hotCoolant().getFluidAmount() == 500,
            "Irradiation must consume reactor flux and return its full thermal byproduct");
        helper.succeed();
    }

    private static ParticleAcceleratorControllerBlockEntity accelerator(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos, CrystalnexusModBlocks.PARTICLE_ACCELERATOR_CONTROLLER.get().defaultBlockState()
            .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        return helper.getBlockEntity(pos);
    }

    private static List<ElectromagnetBlockEntity> linear(GameTestHelper helper, BlockPos origin, int count) {
        List<ElectromagnetBlockEntity> result = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            BlockPos pos = origin.east(i);
            helper.setBlock(pos, i <= count ? CrystalnexusModBlocks.ELECTROMAGNET.get() : CrystalnexusModBlocks.PARTICLE_ACCELERATOR_TUBE.get());
            if (i <= count) result.add(helper.getBlockEntity(pos));
        }
        return result;
    }

    private static AcceleratorJeiRecipe recipe(GameTestHelper helper, String path) {
        return (AcceleratorJeiRecipe) helper.getLevel().getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("crystalnexus", path)).orElseThrow().value();
    }
    private static double progress(ParticleAcceleratorControllerBlockEntity machine) { return machine.getPersistentData().getDouble("progress"); }
    private static String status(ParticleAcceleratorControllerBlockEntity machine) { return machine.getPersistentData().getString("beamStatus"); }
    private static void tick(ParticleAcceleratorControllerBlockEntity machine) {
        BlockPos pos = machine.getBlockPos();
        ParticleAcceleratorControllerOnTickUpdateProcedure.execute(machine.getLevel(), pos.getX(), pos.getY(), pos.getZ());
    }
}
