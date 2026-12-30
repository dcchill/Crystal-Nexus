package net.crystalnexus.procedures;

import net.crystalnexus.block.entity.MatterTransmutationTableBlockEntity;
import net.crystalnexus.jei_recipes.MatterTransmutationRecipe;
import net.crystalnexus.recipe.GravitationalArrayCostSchedule;
import net.crystalnexus.util.MachineUpgradeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.neoforge.capabilities.Capabilities;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class MatterTransmutationTableOnTickUpdateProcedure {
    private static final int INPUTS = MatterTransmutationRecipe.SLOTS;
    private static final int OUTPUT = INPUTS;

    public static String execute(LevelAccessor world, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!(world instanceof ServerLevel level) || !(level.getBlockEntity(pos) instanceof MatterTransmutationTableBlockEntity machine)) return "";
        var upgrades = MachineUpgradeHelper.upgrades(machine, 9, 10);
        CompoundTag data = machine.getPersistentData();
        CompoundTag previous = data.copy();
        for (int step = 0; step < MachineUpgradeHelper.parallelCraftCount(upgrades); step++) process(level, machine, upgrades, data);
        if (!previous.equals(data)) machine.machineSync.dataChanged();
        return "FE: " + machine.getEnergyStorage().getEnergyStored();
    }

    private static void process(ServerLevel level, MatterTransmutationTableBlockEntity machine, List<ItemStack> upgrades, CompoundTag data) {
        if (net.crystalnexus.util.MachineMaintenance.due(machine)) { status(data, "Maintenance required"); return; }
        var selected = findRecipe(level, machine, data.getString("transmuteRecipe"));
        if (selected == null) {
            reset(data);
            status(data, "Waiting for ring ingredients");
            return;
        }
        MatterTransmutationRecipe recipe = selected.value();
        int base = recipe.duration();
        int duration = (int) Math.ceil(MachineUpgradeHelper.cookTime(upgrades,
            MachineUpgradeHelper.processingTime(upgrades, base, base * .75, base * .5)));
        int cost = MachineUpgradeHelper.energyCost(upgrades, recipe.energyCost());
        String recipeId = selected.id().toString();
        if (!recipeId.equals(data.getString("transmuteRecipe")) || data.getInt("transmuteCost") != cost
                || data.getDouble("maxProgress") != duration) {
            reset(data);
            data.putString("transmuteRecipe", recipeId);
            data.putInt("transmuteCost", cost);
            data.putDouble("maxProgress", duration);
        }
        ItemStack result = recipe.getResultItem(level.registryAccess());
        ItemStack output = machine.getItem(OUTPUT);
        if (!output.isEmpty() && !ItemStack.isSameItemSameComponents(output, result)
                || output.getCount() + result.getCount() > result.getMaxStackSize()) {
            status(data, "Output full");
            return;
        }
        int progress = Math.clamp((int) data.getDouble("progress"), 0, duration - 1);
        int paid = Math.clamp(data.getInt("transmutePaid"), 0, cost);
        int next = (int) GravitationalArrayCostSchedule.cumulative(cost, progress + 1, duration);
        int payment = Math.min(Math.max(0, next - paid), machine.getEnergyStorage().getEnergyStored());
        if (machine.getEnergyStorage().consume(payment)) paid += payment;
        data.putInt("transmutePaid", paid);
        if (paid < next) {
            status(data, "Waiting for FE");
            return;
        }
        progress++;
        if (progress >= duration) {
            for (int slot = 0; slot < INPUTS; slot++) {
                int count = recipe.getInputCount(slot);
                if (count > 0) machine.removeItem(slot, count);
            }
            machine.setItem(OUTPUT, result.copyWithCount(output.getCount() + result.getCount()));
            data.putDouble("progress", 0);
            data.putInt("transmutePaid", 0);
            status(data, "Batch complete");
        } else {
            data.putDouble("progress", progress);
            status(data, "Transmuting");
        }
    }

    private static RecipeHolder<MatterTransmutationRecipe> findRecipe(ServerLevel level, MatterTransmutationTableBlockEntity machine, String active) {
        var recipes = level.getRecipeManager().getAllRecipesFor(MatterTransmutationRecipe.Type.INSTANCE).stream()
            .filter(holder -> holder.value().isEnabledByConfig())
            .sorted(Comparator.<RecipeHolder<MatterTransmutationRecipe>, Boolean>comparing(holder -> !holder.id().toString().equals(active))
                .thenComparing(holder -> holder.id().toString())).toList();
        for (var holder : recipes) if (matches(machine, holder.value())) return holder;
        for (var holder : recipes) if (arrangePooledInputs(machine, holder.value())) return holder;
        return null;
    }

    private static boolean matches(MatterTransmutationTableBlockEntity machine, MatterTransmutationRecipe recipe) {
        if (recipe.getIngredients().size() != INPUTS || java.util.stream.IntStream.range(0, INPUTS).noneMatch(slot -> recipe.getInputCount(slot) > 0)) return false;
        for (int slot = 0; slot < INPUTS; slot++) {
            ItemStack stack = machine.getItem(slot);
            if (recipe.emptySlot(slot)) {
                if (!stack.isEmpty()) return false;
            } else if (!recipe.getIngredients().get(slot).test(stack) || stack.getCount() < recipe.getInputCount(slot)) return false;
        }
        return true;
    }

    /** AE2 and other processing patterns may pool identical items. Only commit complete batches. */
    private static boolean arrangePooledInputs(MatterTransmutationTableBlockEntity machine, MatterTransmutationRecipe recipe) {
        if (recipe.getIngredients().size() != INPUTS) return false;
        List<ItemStack> remaining = new ArrayList<>(INPUTS);
        for (int slot = 0; slot < INPUTS; slot++) remaining.add(machine.getItem(slot).copy());
        int total = remaining.stream().mapToInt(ItemStack::getCount).sum();
        int batchSize = java.util.stream.IntStream.range(0, INPUTS).map(recipe::getInputCount).sum();
        if (batchSize <= 0 || total == 0 || total % batchSize != 0) return false;
        List<ItemStack> arranged = arrange(recipe, remaining, new ArrayList<>(INPUTS), 0, total / batchSize);
        if (arranged == null) return false;
        for (int slot = 0; slot < INPUTS; slot++) machine.setItem(slot, arranged.get(slot));
        return true;
    }

    private static List<ItemStack> arrange(MatterTransmutationRecipe recipe, List<ItemStack> remaining,
                                           List<ItemStack> arranged, int target, int batches) {
        if (target == INPUTS) return remaining.stream().allMatch(ItemStack::isEmpty) ? List.copyOf(arranged) : null;
        if (recipe.emptySlot(target)) {
            arranged.add(ItemStack.EMPTY);
            List<ItemStack> result = arrange(recipe, remaining, arranged, target + 1, batches);
            arranged.removeLast();
            return result;
        }
        int required = recipe.getInputCount(target) * batches;
        List<ItemStack> tried = new ArrayList<>();
        for (ItemStack choice : remaining) {
            if (choice.isEmpty() || !recipe.getIngredients().get(target).test(choice) || required > choice.getMaxStackSize()
                    || tried.stream().anyMatch(other -> ItemStack.isSameItemSameComponents(other, choice))) continue;
            tried.add(choice);
            List<ItemStack> next = remaining.stream().map(ItemStack::copy).toList();
            int needed = required;
            for (ItemStack stack : next) {
                if (!ItemStack.isSameItemSameComponents(choice, stack)) continue;
                int taken = Math.min(needed, stack.getCount());
                stack.shrink(taken);
                needed -= taken;
            }
            if (needed != 0) continue;
            arranged.add(choice.copyWithCount(required));
            List<ItemStack> result = arrange(recipe, next, arranged, target + 1, batches);
            arranged.removeLast();
            if (result != null) return result;
        }
        return null;
    }

    private static void reset(CompoundTag data) {
        data.remove("transmuteRecipe");
        data.putInt("transmuteCost", 0);
        data.putInt("transmutePaid", 0);
        data.putDouble("progress", 0);
        data.putDouble("maxProgress", 1);
    }
    private static void status(CompoundTag data, String text) { data.putString("transmuteStatus", text); }

    public static int getEnergyStored(LevelAccessor level, BlockPos pos, Direction direction) {
        if (!(level instanceof net.neoforged.neoforge.common.extensions.ILevelExtension extension)) return 0;
        var storage = extension.getCapability(Capabilities.EnergyStorage.BLOCK, pos, direction);
        return storage == null ? 0 : storage.getEnergyStored();
    }
}
