package net.crystalnexus.procedures;

import net.crystalnexus.block.entity.ElectromagnetBlockEntity;
import net.crystalnexus.block.entity.ParticleAcceleratorControllerBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.jei_recipes.AcceleratorJeiRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

public final class ParticleAcceleratorControllerOnTickUpdateProcedure {
    private static final int MIN_LEN = 5;
    private static final int MAX_LEN = 256;
    private static final int[] INPUT_SLOTS = {0, 2, 3, 4};
    private static final int[] OUTPUT_SLOTS = {1, 5, 6, 7};

    public static void execute(LevelAccessor world, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!(world instanceof ServerLevel level)
                || !(level.getBlockEntity(pos) instanceof ParticleAcceleratorControllerBlockEntity machine)) return;
        CompoundTag data = machine.getPersistentData();
        CompoundTag previous = data.copy();
        try {
            process(level, machine, data);
        } finally {
            if (!previous.equals(data)) machine.beamChanged();
        }
    }

    private static void process(ServerLevel level, ParticleAcceleratorControllerBlockEntity machine, CompoundTag data) {
        Direction forward = machine.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        PathScanResult scan = scanPath(level, machine.getBlockPos(), forward, MIN_LEN, MAX_LEN);
        int magnets = scan.magnetCount();
        data.putDouble("linacLen", scan.len());
        data.putDouble("magCount", magnets);
        data.putDouble("formed", scan.ok() ? 1 : 0);
        data.putDouble("ringMode", scan.ringMode() ? 1 : 0);
        data.putDouble("reason", 0);
        data.putDouble("stalled", 0);
        data.putDouble("stallNeed", 0);
        data.putDouble("stallStored", 0);
        data.putDouble("minMagReq", 1);
        data.putInt("beamFE", 0);
        if (!scan.ok()) { reset(data, "Structure incomplete"); return; }
        if (magnets == 0) { reset(data, "Not enough electromagnets"); return; }
        if (net.crystalnexus.util.MachineMaintenance.due(machine)) { status(data, "Maintenance required"); return; }

        var selected = selectRecipe(level, machine);
        if (selected == null) { reset(data, "Waiting for targets"); return; }
        AcceleratorJeiRecipe recipe = selected.holder().value();
        var beam = recipe.beam();
        int duration = beam.duration(magnets);
        data.putDouble("maxProgress", duration);
        data.putDouble("minMagReq", beam.minMagnets());
        data.putInt("beamFE", beam.energyPerTick());
        data.putString("beamMode", beam.mode());
        String signature = selected.holder().id() + ":" + scan.ringMode() + ":" + scan.len() + ":" + scan.magnets()
            + ":" + duration + ":" + beam.energyPerTick();
        if (!signature.equals(data.getString("beamRun"))) {
            data.putString("beamRun", signature);
            data.putDouble("progress", 0);
        }
        if (beam.ringRequired() && !scan.ringMode()) { status(data, "Closed ring required"); return; }
        if (magnets < beam.minMagnets()) { status(data, "Requires " + beam.minMagnets() + " electromagnets"); return; }
        if (machine.coolant().getFluidAmount() < beam.coolant()) { status(data, "Waiting for cooling water"); return; }
        if (beam.reagent().isPresent()) {
            FluidStack required = beam.reagent().get();
            if (!FluidStack.isSameFluidSameComponents(required, machine.reagent().getFluid())
                || machine.reagent().getFluidAmount() < required.getAmount()) {
                status(data, "Waiting for beam reagent"); return;
            }
        }
        FluidStack heated = new FluidStack(CrystalnexusModFluids.HOT_COOLANT.get(), beam.coolant());
        if (!heated.isEmpty() && machine.hotCoolant().fill(heated, FluidAction.SIMULATE) != heated.getAmount()) {
            status(data, "Hot coolant output full"); return;
        }
        List<ItemStack> results = recipe.getOutputs();
        int[] outputs = new int[results.size()];
        HashSet<Integer> occupied = new HashSet<>();
        for (int i = 0; i < results.size(); i++) {
            ItemStack result = results.get(i);
            int slot = -1;
            for (int candidate : OUTPUT_SLOTS) {
                ItemStack current = machine.getItem(candidate);
                if (occupied.contains(candidate)) continue;
                if (ItemStack.isSameItemSameComponents(current, result) && current.getCount() + result.getCount() <= result.getMaxStackSize()) {
                    slot = candidate;
                    break;
                }
                if (current.isEmpty() && slot < 0) slot = candidate;
            }
            if (slot < 0) { status(data, "Item output full"); return; }
            occupied.add(slot);
            outputs[i] = slot;
        }

        int share = beam.energyPerTick() / magnets, remainder = beam.energyPerTick() % magnets;
        List<IEnergyStorage> power = new ArrayList<>(magnets);
        for (int i = 0; i < magnets; i++) {
            int cost = share + (i < remainder ? 1 : 0);
            var magnet = level.getBlockEntity(scan.magnets().get(i));
            IEnergyStorage storage = magnet instanceof ElectromagnetBlockEntity coil ? coil.getEnergyStorage() : null;
            if (storage == null || storage.extractEnergy(cost, true) < cost) {
                data.putDouble("stalled", 1);
                data.putDouble("stallNeed", cost);
                data.putDouble("stallStored", storage == null ? 0 : storage.getEnergyStored());
                status(data, "Insufficient magnet power"); return;
            }
            power.add(storage);
        }
        for (int i = 0; i < magnets; i++) power.get(i).extractEnergy(share + (i < remainder ? 1 : 0), false);
        net.crystalnexus.util.MachineMaintenance.recordWork(machine, beam.energyPerTick());
        double progress = data.getDouble("progress") + 1;
        if (progress >= duration) {
            for (int slot : selected.consumedSlots()) machine.removeItem(slot, 1);
            for (int i = 0; i < results.size(); i++) {
                ItemStack result = results.get(i);
                machine.setItem(outputs[i], result.copyWithCount(machine.getItem(outputs[i]).getCount() + result.getCount()));
            }
            machine.coolant().drain(beam.coolant(), FluidAction.EXECUTE);
            beam.reagent().ifPresent(required -> machine.reagent().drain(required.copy(), FluidAction.EXECUTE));
            if (!heated.isEmpty()) machine.hotCoolant().fill(heated, FluidAction.EXECUTE);
            progress = 0;
        }
        data.putDouble("progress", progress);
        status(data, "Processing");
    }

    private record SelectedRecipe(RecipeHolder<AcceleratorJeiRecipe> holder, int[] consumedSlots) {}

    private static SelectedRecipe selectRecipe(ServerLevel level, ParticleAcceleratorControllerBlockEntity machine) {
        var recipes = level.getRecipeManager().getAllRecipesFor(AcceleratorJeiRecipe.Type.INSTANCE).stream()
            .sorted(Comparator.<RecipeHolder<AcceleratorJeiRecipe>>comparingInt(holder -> holder.value().getIngredients().size())
                .reversed().thenComparing(holder -> holder.id().toString())).toList();
        for (var holder : recipes) {
            List<Ingredient> ingredients = holder.value().getIngredients();
            if (ingredients.isEmpty() || ingredients.size() > INPUT_SLOTS.length) continue;
            int[] slots = new int[ingredients.size()];
            if (match(machine, ingredients, slots, 0, 0)) return new SelectedRecipe(holder, slots);
        }
        return null;
    }

    private static boolean match(ParticleAcceleratorControllerBlockEntity machine, List<Ingredient> ingredients, int[] slots, int index, int used) {
        if (index == ingredients.size()) return true;
        for (int i = 0; i < INPUT_SLOTS.length; i++) {
            int bit = 1 << i;
            int slot = INPUT_SLOTS[i];
            if ((used & bit) != 0 || !ingredients.get(index).test(machine.getItem(slot))) continue;
            slots[index] = slot;
            if (match(machine, ingredients, slots, index + 1, used | bit)) return true;
        }
        return false;
    }

    private static void reset(CompoundTag data, String message) {
        data.remove("beamRun");
        data.remove("beamMode");
        data.putDouble("progress", 0);
        data.putDouble("maxProgress", 1);
        status(data, message);
    }
    private static void status(CompoundTag data, String message) { data.putString("beamStatus", message); }

	private record PathScanResult(boolean ok, boolean ringMode, int len, int magnetCount, ArrayList<BlockPos> magnets) {}

	private static boolean isTubeOrMagnet(LevelAccessor world, BlockPos p) {
		if (world instanceof Level level && !level.hasChunkAt(p)) return false;
        BlockState st = world.getBlockState(p);
		return st.getBlock() == CrystalnexusModBlocks.PARTICLE_ACCELERATOR_TUBE.get()
			|| st.getBlock() == CrystalnexusModBlocks.ELECTROMAGNET.get();
	}

	private static boolean isMagnet(LevelAccessor world, BlockPos p) {
		return world.getBlockState(p).getBlock() == CrystalnexusModBlocks.ELECTROMAGNET.get();
	}

    private static PathScanResult scanPath(LevelAccessor world, BlockPos controllerPos, Direction facing, int minLen, int maxLen) {
        List<BlockPos> starts = adjacentSegments(world, controllerPos);
        if (starts.size() == 2) {
            ArrayList<BlockPos> magnets = new ArrayList<>();
            HashSet<BlockPos> visited = new HashSet<>();
            BlockPos previous = controllerPos, current = starts.getFirst();
            while (visited.size() < maxLen && visited.add(current)) {
                if (isMagnet(world, current)) magnets.add(current.immutable());
                List<BlockPos> next = new ArrayList<>(adjacentSegments(world, current));
                if (horizontalNeighbor(current, controllerPos)) next.add(controllerPos);
                if (next.size() != 2 || !next.remove(previous)) break;
                BlockPos following = next.getFirst();
                if (following.equals(controllerPos)) {
                    if (visited.size() >= minLen) return new PathScanResult(true, true, visited.size(), magnets.size(), magnets);
                    break;
                }
                previous = current;
                current = following;
            }
        }

        ArrayList<BlockPos> magnets = new ArrayList<>();
        BlockPos current = controllerPos.relative(facing);
        int length = 0;
        while (length < maxLen && isTubeOrMagnet(world, current)) {
            if (isMagnet(world, current)) magnets.add(current.immutable());
            length++;
            current = current.relative(facing);
        }
        return new PathScanResult(length >= minLen, false, length, magnets.size(), magnets);
    }

    private static boolean horizontalNeighbor(BlockPos a, BlockPos b) {
        return a.getY() == b.getY() && a.distManhattan(b) == 1;
    }

    private static List<BlockPos> adjacentSegments(LevelAccessor world, BlockPos pos) {
        List<BlockPos> neighbors = new ArrayList<>(4);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos next = pos.relative(direction);
            if (isTubeOrMagnet(world, next)) neighbors.add(next);
        }
        return neighbors;
    }
}
