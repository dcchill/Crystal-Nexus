package net.crystalnexus.procedures;

import net.crystalnexus.assembly.AssemblyLineMachine;
import net.crystalnexus.block.CircuitPressBlock;
import net.crystalnexus.block.entity.CircuitPressBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.jei_recipes.CircuitPressingRecipe;
import net.crystalnexus.jei_recipes.FluidChemicalReactionRecipe;
import net.crystalnexus.jei_recipes.TitaniumCarbideCircuitPressRecipe;
import net.crystalnexus.processing.MachineTier;
import net.crystalnexus.util.MachineItemStorage;
import net.crystalnexus.util.MachineSync;
import net.crystalnexus.util.MachineUpgradeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

public final class CircuitPressOnTickUpdateProcedure {
    public static final int BASE_ENERGY = 2048;
    private static final String ACTIVE_RECIPE = "circuitPressRecipe";

    private CircuitPressOnTickUpdateProcedure() {}

    private record Match(ResourceLocation id, ItemStack output, int inputCount, int materialCount,
                         FluidChemicalReactionRecipe.FluidAmount fluid, boolean advanced) {}

    public static void execute(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel level)) return;
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!(level.getBlockEntity(pos) instanceof CircuitPressBlockEntity press)) return;
        var upgrades = MachineUpgradeHelper.upgrades(press, 3, 4);
        MachineUpgradeHelper.processParallel(press, MachineUpgradeHelper.parallelCraftCount(upgrades),
            () -> executeSingle(level, press));
    }

    private static boolean executeSingle(ServerLevel level, CircuitPressBlockEntity press) {
        if (net.crystalnexus.util.MachineMaintenance.due(press)) { setActive(level, press, false); return false; }
        BlockPos pos = press.getBlockPos();
        boolean ferrosteel = press.getBlockState().is(CrystalnexusModBlocks.TITANIUM_CARBIDE_CIRCUIT_PRESS.get());
        var upgrades = MachineUpgradeHelper.upgrades(press, 3, 4);
        double duration = MachineTier.from(press.getBlockState()).processingTime(
            MachineUpgradeHelper.cookTime(upgrades, MachineUpgradeHelper.processingTime(upgrades, 100, 75, 50)));
        int energyCost = MachineUpgradeHelper.energyCost(press.getBlockState(), upgrades, BASE_ENERGY);
        press.machineSync.setDouble("maxProgress", duration);
        var data = press.getPersistentData();
        Match match = findRecipe(level, press, ferrosteel);
        String recipeId = match == null ? "" : match.id().toString();
        if (!recipeId.equals(data.getString(ACTIVE_RECIPE))) {
            data.putString(ACTIVE_RECIPE, recipeId);
            press.machineSync.setDouble("progress", 0);
            press.machineSync.dataChanged();
        }
        if (match == null) {
            setActive(level, press, false);
            return false;
        }

        ItemStack output = press.getItem(1);
        ItemStack result = match.output();
        if (!output.isEmpty() && !ItemStack.isSameItemSameComponents(output, result)) {
            setActive(level, press, false);
            return false;
        }
        int space = MachineItemStorage.slotLimit(press, 1, result) - output.getCount();
        int crafts = ferrosteel && !match.advanced()
            ? CircuitPressBatching.basicBatchSize(press.getItem(0).getCount(), press.getItem(2).getCount(), space, result.getCount())
            : 1;
        crafts = Math.min(crafts, press.getEnergyStorage().getEnergyStored() / energyCost);
        if (crafts <= 0 || space < (long) crafts * result.getCount()
                || press.getItem(0).getCount() < (long) crafts * match.inputCount()
                || press.getItem(2).getCount() < (long) crafts * match.materialCount()
                || (match.fluid() != null && !match.fluid().matches(press.getNitrogenTank().getFluid()))) {
            setActive(level, press, false);
            return false;
        }

        double progress = data.getDouble("progress");
        if (progress < duration) {
            progress++;
            setActive(level, press, true);
            press.machineSync.setDouble("progress", progress);
            if (MachineSync.isUpdateTick(level.getGameTime(), pos))
                level.sendParticles(ParticleTypes.DRAGON_BREATH, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 1, .25, 0, .25, 0);
        }
        if (progress < duration) return false;
        if (!press.getEnergyStorage().consume(energyCost * crafts)) return false;

        press.setItem(0, press.getItem(0).copyWithCount(press.getItem(0).getCount() - crafts * match.inputCount()));
        if (match.materialCount() > 0)
            press.setItem(2, press.getItem(2).copyWithCount(press.getItem(2).getCount() - crafts * match.materialCount()));
        if (match.fluid() != null) press.getNitrogenTank().drain(match.fluid().amount(), FluidAction.EXECUTE);
        press.setItem(1, result.copyWithCount(output.getCount() + crafts * result.getCount()));
        press.machineSync.setDouble("progress", 0);
        setActive(level, press, false);
        return true;
    }

    private static Match findRecipe(ServerLevel level, CircuitPressBlockEntity press, boolean ferrosteel) {
        ItemStack input = press.getItem(0), material = press.getItem(2);
        ResourceLocation assigned = AssemblyLineMachine.assignedRecipe(press);
        if (ferrosteel && assigned == null) {
            Match waiting = null;
            for (var holder : level.getRecipeManager().getAllRecipesFor(TitaniumCarbideCircuitPressRecipe.Type.INSTANCE)) {
                var recipe = holder.value();
                if (recipe.itemInput(0).isEmpty() || !recipe.itemInput(0).get().test(input)
                        || !recipe.itemInput(1).map(ingredient -> ingredient.test(material)).orElse(material.isEmpty())
                        || recipe.fluidInput(0).isEmpty() || recipe.fluidInput(1).isPresent()
                        || recipe.fluidOutput().isPresent() || recipe.itemOutput().isEmpty()) continue;
                var fluid = recipe.fluidInput(0).get();
                var match = new Match(holder.id(), recipe.getResultItem(level.registryAccess()), recipe.itemInputCount(0),
                    recipe.itemInput(1).isPresent() ? recipe.itemInputCount(1) : 0, fluid, true);
                if (fluid.matches(press.getNitrogenTank().getFluid())) return match;
                if (waiting == null) waiting = match;
            }
            if (waiting != null) return waiting;
        }
        for (var holder : level.getRecipeManager().getAllRecipesFor(CircuitPressingRecipe.Type.INSTANCE)) {
            if (assigned != null && !assigned.equals(holder.id())) continue;
            var ingredients = holder.value().getIngredients();
            if (ingredients.size() == 2 && ingredients.get(0).test(input) && ingredients.get(1).test(material))
                return new Match(holder.id(), holder.value().getResultItem(level.registryAccess()), 1, 1, null, false);
        }
        return null;
    }

    private static void setActive(ServerLevel level, CircuitPressBlockEntity press, boolean active) {
        var state = press.getBlockState();
        int next = active ? 2 : 1;
        if (state.hasProperty(CircuitPressBlock.BLOCKSTATE) && state.getValue(CircuitPressBlock.BLOCKSTATE) != next)
            level.setBlock(press.getBlockPos(), state.setValue(CircuitPressBlock.BLOCKSTATE, next), 3);
    }

    public static int getEnergyStored(LevelAccessor level, BlockPos pos, Direction direction) {
        if (level instanceof ILevelExtension extension) {
            IEnergyStorage energy = extension.getCapability(Capabilities.EnergyStorage.BLOCK, pos, direction);
            if (energy != null) return energy.getEnergyStored();
        }
        return 0;
    }
}
