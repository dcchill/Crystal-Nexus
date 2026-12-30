package net.crystalnexus.procedures;

import net.crystalnexus.block.entity.ReactionChamberComputerBlockEntity;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.util.EeMatterEconomy;
import net.crystalnexus.util.MachineUpgradeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public final class ReactionComputerOnTickUpdateProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z) {
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!(world instanceof ServerLevel level) || !(level.getBlockEntity(pos) instanceof ReactionChamberComputerBlockEntity machine)) return;
        var structure = ReactionBlocksCheckerProcedure.executeFromController(world, pos);
        var data = machine.getPersistentData();
        var previous = data.copy();
        boolean due = net.crystalnexus.util.MachineMaintenance.due(machine);
        int animation = structure == null || due ? 1 : 2;
        var state = machine.getBlockState();
        if (state.getBlock().getStateDefinition().getProperty("blockstate") instanceof IntegerProperty property
                && property.getPossibleValues().contains(animation) && state.getValue(property) != animation)
            level.setBlock(pos, state.setValue(property, animation), 3);
        if (structure == null) {
            data.putDouble("progress", 0);
            data.remove("reactionGeometry");
        } else {
            int output = CenteredMultiblockDimensions.reactionOutputMultiplier(structure.minBounds, structure.maxBounds);
            int energy = EeMatterEconomy.creationCost(output);
            ItemStack upgrade = machine.getItem(1);
            int duration = (int) Math.ceil(MachineUpgradeHelper.processingTime(upgrade, 50, 25, 5));
            String geometry = structure.minBounds + ":" + structure.maxBounds + ":" + duration;
            if (!geometry.equals(data.getString("reactionGeometry"))) {
                data.putString("reactionGeometry", geometry);
                data.putDouble("progress", 0);
            }
            data.putDouble("maxProgress", duration);
            data.putInt("reactionCost", energy);
            for (int step = 0; step < MachineUpgradeHelper.parallelCraftCount(upgrade) && !net.crystalnexus.util.MachineMaintenance.due(machine); step++) {
                ItemStack current = machine.getItem(0);
                ItemStack result = new ItemStack(CrystalnexusModItems.EE_MATTER.get(), output);
                if (!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, result)
                    || current.getCount() + output > result.getMaxStackSize() || machine.getEnergyStorage().getEnergyStored() < energy) break;
                double progress = data.getDouble("progress") + 1;
                if (net.crystalnexus.util.MachineSync.isUpdateTick(level.getGameTime(), pos))
                    level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, x + 0.5, y + 0.5, z + 0.5, 1, 0.5, 0, 0.5, 0);
                if (progress >= duration && machine.getEnergyStorage().consume(energy)) {
                    machine.setItem(0, result.copyWithCount(current.getCount() + output));
                    level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, x + 0.5, y + 0.5, z + 0.5, 5, 0.5, 0, 0.5, 0);
                    progress = 0;
                }
                data.putDouble("progress", progress);
            }
        }
        if (!previous.equals(data)) machine.machineSync.dataChanged();
    }
}
