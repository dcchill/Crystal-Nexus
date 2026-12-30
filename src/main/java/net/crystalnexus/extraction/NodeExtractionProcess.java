package net.crystalnexus.extraction;

import java.util.ArrayList;
import java.util.List;
import net.crystalnexus.block.entity.NodeExtractorBlockEntity;
import net.crystalnexus.block.entity.NodeMinerBlockEntity;
import net.crystalnexus.block.entity.RegionalDepositBlockEntity;
import net.crystalnexus.energy.ProcessEnergyStorage;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.item.ExtractionHeadItem;
import net.crystalnexus.util.MachineSync;
import net.crystalnexus.util.MachineUpgradeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** The normal node machines use the same paid cycle for renewable nodes and surveyed reserves. */
public final class NodeExtractionProcess {
    private NodeExtractionProcess() {}

    public static void tickMiner(ServerLevel level, NodeMinerBlockEntity miner) {
        tick(level, miner, miner.getEnergyStorage(), miner.machineSync, 3, null, miner.drilling());
    }

    public static void tickExtractor(ServerLevel level, NodeExtractorBlockEntity extractor) {
        tick(level, extractor, extractor.getEnergyStorage(), extractor.machineSync, 0, extractor.getFluidTank(), extractor.drilling());
    }

    private static void tick(ServerLevel level, BaseContainerBlockEntity machine, ProcessEnergyStorage energy,
            MachineSync sync, int upgradeSlot, @Nullable FluidTank tank, DrillingFluidCircuit drilling) {
        int steps = MachineUpgradeHelper.parallelCraftCount(machine.getItem(upgradeSlot));
        for (int i = 0; i < steps; i++) {
            if (!workStep(level, machine, energy, sync, upgradeSlot, tank, drilling)) break;
        }
        String status = machine.getPersistentData().getString("extractionStatus");
        boolean active = status.equals("Extracting") || status.equals("Batch extracted");
        if (active && level.getGameTime() % 4 == 0) {
            BlockPos pos = machine.getBlockPos();
            level.sendParticles(ParticleTypes.DUST_PLUME, pos.getX() + .5, pos.getY() + .35, pos.getZ() + .5,
                1, .25, .1, .25, 0);
        }
        var state = machine.getBlockState();
        if (state.getBlock().getStateDefinition().getProperty("blockstate") instanceof IntegerProperty animation) {
            int next = active ? 2 : 1;
            if (state.getValue(animation) != next)
                level.setBlock(machine.getBlockPos(), state.setValue(animation, next), 3);
        }
    }

    private static boolean workStep(ServerLevel level, BaseContainerBlockEntity machine, ProcessEnergyStorage energy,
            MachineSync sync, int upgradeSlot, @Nullable FluidTank tank, DrillingFluidCircuit drilling) {
        BlockPos sourcePos = machine.getBlockPos().below();
        ItemStack upgrade = machine.getItem(upgradeSlot);
        boolean pumping = tank != null;
        BlockState source = level.getBlockState(sourcePos);
        String key = BuiltInRegistries.BLOCK.getKey(source.getBlock()) + "/" + ExtractionHeadItem.tier(upgrade);
        var data = machine.getPersistentData();
        if (!key.equals(data.getString("extractionSource"))) {
            if (data.contains("extractionSource")) sync.setDouble("progress", 0);
            data.putString("extractionSource", key);
            sync.dataChanged();
        }

        RegionalDepositBlockEntity deposit = level.getBlockEntity(sourcePos) instanceof RegionalDepositBlockEntity regional ? regional : null;
        int yield = ExtractionHeadItem.yield(upgrade);
        int requested = pumping ? 100 * yield : yield;
        int baseEnergy;
        ItemStack primary = ItemStack.EMPTY, secondary = ItemStack.EMPTY;
        FluidStack fluid = FluidStack.EMPTY;
        int units = requested;

        if (deposit != null) {
            deposit.initialize();
            DepositKind kind = deposit.kind();
            if (kind.fluid() != pumping) return blocked(machine, sync, "Wrong extraction machine");
            if (deposit.remaining() <= 0) return blocked(machine, sync, "Deposit exhausted");
            if (ExtractionHeadItem.tier(upgrade) < kind.requiredHead())
                return blocked(machine, sync, kind.requiredHead() == 1 ? "Azurine head required" : "Ferrosteel head required");
            requested *= deposit.grade().multiplier;
            units = Math.min(requested, deposit.remaining());
            primary = kind.primary(units);
            secondary = kind.secondary(deposit.associatedOutput(units));
            fluid = kind.fluid(units);
            baseEnergy = kind.energy();
        } else if (pumping && source.is(CrystalnexusModBlocks.OIL_NODE.get())) {
            fluid = new FluidStack(CrystalnexusModFluids.CRUDE_OIL.get(), units);
            baseEnergy = 2_048;
        } else if (pumping && source.is(CrystalnexusModBlocks.LAVA_NODE.get())) {
            fluid = new FluidStack(Fluids.LAVA, units);
            baseEnergy = 2_048;
        } else if (!pumping && source.is(CrystalnexusModBlocks.IRON_NODE.get())) {
            primary = new ItemStack(Items.RAW_IRON, units);
            baseEnergy = 1_024;
        } else if (!pumping && source.is(CrystalnexusModBlocks.COPPER_NODE.get())) {
            primary = new ItemStack(Items.RAW_COPPER, units);
            baseEnergy = 1_024;
        } else if (!pumping && source.is(CrystalnexusModBlocks.GOLD_NODE.get())) {
            primary = new ItemStack(Items.RAW_GOLD, units);
            baseEnergy = 2_048;
        } else if (!pumping && source.is(CrystalnexusModBlocks.ANCIENT_DEBRIS_NODE.get())) {
            primary = new ItemStack(CrystalnexusModItems.CARBON_COMPOSITE.get(), units);
            baseEnergy = 8_192;
        } else {
            sync.setDouble("progress", 0);
            return blocked(machine, sync, "No compatible deposit");
        }

        int mudCost = ExtractionHeadItem.tier(upgrade) > 0 ? 50 * yield : 0;
        boolean radioactive = deposit != null && deposit.kind() == DepositKind.BLUTONIUM;
        boolean wet = drilling.ready(mudCost, radioactive);
        int energyCost = MachineUpgradeHelper.energyCost(upgrade, Math.max(1, Math.ceilDiv(baseEnergy * yield * units, requested)));
        if (wet) energyCost = Math.ceilDiv(energyCost * 4, 5);
        double baseDuration = pumping ? MachineUpgradeHelper.processingTime(upgrade, 25, 20, 10)
            : MachineUpgradeHelper.processingTime(upgrade, 250, 200, 75);
        double duration = Math.max(1, Math.ceil(MachineUpgradeHelper.cookTime(upgrade, baseDuration)
            / ExtractionHeadItem.speed(upgrade) * (wet ? .75 : 1)));
        sync.setDouble("maxProgress", duration);
        if (energy.getEnergyStored() < energyCost) return blocked(machine, sync, "Insufficient FE");

        double progress = Math.min(duration, data.getDouble("progress") + 1);
        sync.setDouble("progress", progress);
        if (progress < duration) {
            setStatus(machine, sync, "Extracting");
            return true;
        }

        List<ItemStack> products = pumping ? List.of() : planProducts(machine, primary, secondary);
        if (pumping ? tank.fill(fluid, IFluidHandler.FluidAction.SIMULATE) != fluid.getAmount() : products.isEmpty())
            return blocked(machine, sync, "Output blocked");

        // All local output slots and the reserve were checked before charging the completed batch.
        if (!energy.consume(energyCost)) return blocked(machine, sync, "Insufficient FE");
        if (deposit != null) deposit.withdraw(units);
        if (wet) drilling.recordCycle(mudCost, radioactive);
        if (pumping) tank.fill(fluid, IFluidHandler.FluidAction.EXECUTE);
        else for (int i = 0; i < products.size(); i++) machine.setItem(i, products.get(i));
        if (upgrade.getItem() instanceof ExtractionHeadItem) {
            if (upgrade.getDamageValue() + 1 >= upgrade.getMaxDamage()) machine.setItem(upgradeSlot, ItemStack.EMPTY);
            else {
                upgrade.setDamageValue(upgrade.getDamageValue() + 1);
                machine.setItem(upgradeSlot, upgrade);
            }
        }
        sync.setDouble("progress", 0);
        sync.changed();
        setStatus(machine, sync, "Batch extracted");
        return true;
    }

    private static List<ItemStack> planProducts(BaseContainerBlockEntity machine, ItemStack primary, ItemStack secondary) {
        List<ItemStack> slots = new ArrayList<>(3);
        for (int i = 0; i < 3; i++) slots.add(machine.getItem(i).copy());
        if (!fit(slots, primary) || !fit(slots, secondary)) return List.of();
        return slots;
    }

    private static boolean fit(List<ItemStack> slots, ItemStack product) {
        int remaining = product.getCount();
        for (int i = 0; i < slots.size() && remaining > 0; i++) {
            ItemStack slot = slots.get(i);
            if (!slot.isEmpty() && ItemStack.isSameItemSameComponents(slot, product)) {
                int moved = Math.min(remaining, Math.min(64, product.getMaxStackSize()) - slot.getCount());
                if (moved <= 0) continue;
                slots.set(i, product.copyWithCount(slot.getCount() + moved));
                remaining -= moved;
            }
        }
        for (int i = 0; i < slots.size() && remaining > 0; i++) {
            if (!slots.get(i).isEmpty()) continue;
            int moved = Math.min(remaining, Math.min(64, product.getMaxStackSize()));
            slots.set(i, product.copyWithCount(moved));
            remaining -= moved;
        }
        return remaining == 0;
    }

    private static boolean blocked(BaseContainerBlockEntity machine, MachineSync sync, String status) {
        setStatus(machine, sync, status);
        return false;
    }

    private static void setStatus(BaseContainerBlockEntity machine, MachineSync sync, String status) {
        var data = machine.getPersistentData();
        if (!status.equals(data.getString("extractionStatus"))) {
            data.putString("extractionStatus", status);
            sync.dataChanged();
        }
    }

    public static String status(net.minecraft.world.level.block.entity.BlockEntity machine) {
        String status = machine.getPersistentData().getString("extractionStatus");
        return status.isEmpty() ? "Awaiting extraction" : status;
    }
}
