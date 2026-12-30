package net.crystalnexus.radiation;

import java.util.ArrayList;
import java.util.List;

import net.crystalnexus.block.entity.FluidChemicalReactionChamberBlockEntity;
import net.crystalnexus.block.entity.ShieldedWasteDrumBlockEntity;
import net.crystalnexus.block.entity.RefineryBlockEntity;
import net.crystalnexus.block.entity.FluidPackagerBlockEntity;
import net.crystalnexus.block.entity.TankBlockEntity;
import net.crystalnexus.block.entity.RegionalDepositBlockEntity;
import net.crystalnexus.block.entity.ShieldedFluidCaskBlockEntity;
import net.crystalnexus.block.entity.PipeStraightBlockEntity;
import net.crystalnexus.block.entity.PipeJunctionBlockEntity;
import net.crystalnexus.block.entity.IndustrialFluidPumpBlockEntity;
import net.crystalnexus.block.entity.NodeExtractorBlockEntity;
import net.crystalnexus.block.entity.NodeMinerBlockEntity;
import net.crystalnexus.block.entity.ReactorComputerBlockEntity;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.item.ReactorFuelCellItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.IItemHandler;

/** Radiation samples only loaded chunks, skipping sections without radioactive blocks. */
public final class RadiationScan {
    public static final int RANGE = 32;
    public static final int VERTICAL_RANGE = 24;

    private RadiationScan() {}

    public record Source(BlockPos pos, double strength) {}
    public record Reading(double total, BlockPos strongestPos) {}

    public static List<Source> collect(ServerLevel level, BlockPos center, int radius, int halfHeight) {
        List<Source> sources = new ArrayList<>();
        RadiationManager.collect(level, center, radius, halfHeight, sources);
        int minY = Math.max(level.getMinBuildHeight(), center.getY() - halfHeight);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, center.getY() + halfHeight);
        for (int cx = (center.getX() - radius) >> 4; cx <= (center.getX() + radius) >> 4; cx++) {
            for (int cz = (center.getZ() - radius) >> 4; cz <= (center.getZ() + radius) >> 4; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    BlockPos pos = be.getBlockPos();
                    if (be.isRemoved() || !inRange(pos, center, radius, halfHeight)) continue;
                    double strength = containerStrength(level, be);
                    if (strength > 0) sources.add(new Source(pos, strength));
                }
                for (int sy = minY >> 4; sy <= maxY >> 4; sy++) {
                    var section = chunk.getSection(level.getSectionIndexFromSectionY(sy));
                    if (!section.maybeHas(state -> state.is(RadiationTags.RADIOACTIVE_BLOCKS))) continue;
                    for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
                        var state = section.getBlockState(x, y, z);
                        if (!state.is(RadiationTags.RADIOACTIVE_BLOCKS)) continue;
                        BlockPos pos = new BlockPos((cx << 4) + x, (sy << 4) + y, (cz << 4) + z);
                        if (inRange(pos, center, radius, halfHeight))
                            sources.add(new Source(pos, state.is(CrystalnexusModBlocks.RAD_PLACEHOLDER.get()) ? 55 : 18));
                    }
                }
            }
        }
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(center).inflate(radius, halfHeight, radius))) {
            double strength = itemStrength(entity.getItem(), level.registryAccess());
            if (strength > 0 && inRange(entity.blockPosition(), center, radius, halfHeight))
                sources.add(new Source(entity.blockPosition(), strength));
        }
        return sources;
    }

    private static boolean inRange(BlockPos pos, BlockPos center, int radius, int height) {
        return Math.abs(pos.getY() - center.getY()) <= height && pos.distSqr(center) <= (double) radius * radius;
    }

    public static Reading sample(ServerLevel level, BlockPos center) {
        return readingAt(level, center, collect(level, center, RANGE, VERTICAL_RANGE));
    }

    public static Reading readingAt(ServerLevel level, BlockPos center, List<Source> sources) {
        double total = 0, strongest = 0;
        BlockPos strongestPos = null;
        for (Source source : sources) {
            double distance = source.pos().distSqr(center);
            if (distance > RANGE * RANGE) continue;
            double value = source.strength() / (1 + distance * 0.08);
            if (value < 0.001) continue;
            value *= shielding(level, source.pos(), center);
            total += value;
            if (value > strongest) {
                strongest = value;
                strongestPos = source.pos();
            }
        }
        return new Reading(total, strongestPos);
    }

    /** Each full shielding block reduces the remaining field to 15%. No chunk loads along the ray. */
    public static double shielding(ServerLevel level, BlockPos from, BlockPos to) {
        double transmission = 1;
        int steps = (int) Math.ceil(Math.sqrt(from.distSqr(to)) * 2);
        BlockPos previous = from;
        for (int i = 1; i < steps; i++) {
            double f = i / (double) steps;
            BlockPos pos = BlockPos.containing(from.getX() + .5 + (to.getX() - from.getX()) * f,
                from.getY() + .5 + (to.getY() - from.getY()) * f,
                from.getZ() + .5 + (to.getZ() - from.getZ()) * f);
            if (pos.equals(previous) || pos.equals(to)) continue;
            previous = pos;
            var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null) return 0;
            var shielding = chunk.getBlockState(pos);
            if (shielding.is(RadiationTags.HEAVY_SHIELDING)) transmission *= .02;
            else if (shielding.is(RadiationTags.SHIELDING)) transmission *= .15;
            if (transmission < .0001) return 0;
        }
        return transmission;
    }

    public static double itemStrength(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        double strength;
        if (stack.is(CrystalnexusModItems.SPENT_REACTOR_CELL.get())) strength = 24;
        else if (stack.is(CrystalnexusModItems.COOLED_REACTOR_CELL.get())) strength = 2;
        else if (stack.is(CrystalnexusModItems.BLUTONIUM_WASTE.get())) strength = .8;
        else if (stack.is(CrystalnexusModItems.RADIOACTIVE_GANGUE.get())) strength = .6;
        else if (stack.is(CrystalnexusModItems.VITRIFIED_NUCLEAR_WASTE.get())) strength = .005;
        else if (stack.getItem() instanceof ReactorFuelCellItem) strength = .25;
        else if (stack.is(CrystalnexusModItems.BLUTONIUM_INGOT.get())
                || stack.is(CrystalnexusModItems.BLUTONIUM_DUST.get())
                || stack.is(CrystalnexusModItems.PURE_BLUTONIUM.get())
                || stack.is(CrystalnexusModItems.RAW_BLUTONIUM.get())
                || stack.is(CrystalnexusModItems.BLUTONIUM_NUGGET.get())) strength = .4;
        else return 0;
        return strength * stack.getCount();
    }

    public static double itemStrength(ItemStack stack, HolderLookup.Provider registries) {
        double strength = itemStrength(stack);
        if (stack.isEmpty()) return strength;
        var handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler != null) {
            for (int i = 0; i < handler.getTanks(); i++)
                strength += fluidStrength(handler.getFluidInTank(i)) * stack.getCount();
        }
        var custom = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (custom != null) {
            var tag = custom.copyTag();
            if (tag.contains("spentDrillingMud"))
                strength += fluidStrength(FluidStack.parseOptional(registries, tag.getCompound("spentDrillingMud"))) * stack.getCount();
            if (tag.contains("shieldedFluid")) {
                strength += fluidStrength(FluidStack.parseOptional(registries, tag.getCompound("shieldedFluid")))
                    * ShieldedFluidCaskBlockEntity.TRANSMISSION * stack.getCount();
            } else if (tag.contains("legacyFluid")) {
                strength += fluidStrength(FluidStack.parseOptional(registries, tag.getCompound("legacyFluid"))) * stack.getCount();
            } else if (tag.contains("pumpFluid")) {
                var tank = new net.neoforged.neoforge.fluids.capability.templates.FluidTank(Integer.MAX_VALUE);
                tank.readFromNBT(registries, tag.getCompound("pumpFluid"));
                strength += fluidStrength(tank.getFluid()) * stack.getCount();
            }
        }
        return strength;
    }

    public static double containerStrength(ServerLevel level, BlockEntity be) {
        double strength = 0;
        if (be instanceof RegionalDepositBlockEntity deposit) return deposit.radiationStrength();
        // Leave unexplored loot containers unopened.
        if (be instanceof RandomizableContainerBlockEntity random && random.getLootTable() != null) return 0;
        if (be instanceof Container container) {
            for (int slot = 0; slot < container.getContainerSize(); slot++) strength += itemStrength(container.getItem(slot), level.registryAccess());
        } else {
            IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, be.getBlockPos(), null);
            if (items == null) for (Direction side : Direction.values()) {
                items = level.getCapability(Capabilities.ItemHandler.BLOCK, be.getBlockPos(), side);
                if (items != null) break;
            }
            if (items != null) for (int slot = 0; slot < items.getSlots(); slot++) strength += itemStrength(items.getStackInSlot(slot), level.registryAccess());
        }
        if (be instanceof FluidChemicalReactionChamberBlockEntity chemical) {
            for (int tank = 0; tank < 3; tank++) strength += fluidStrength(chemical.getTank(tank).getFluid());
        } else if (be instanceof RefineryBlockEntity refinery) {
            for (int tank = 0; tank < 2; tank++) strength += fluidStrength(refinery.getTank(tank).getFluid());
        } else if (be instanceof FluidPackagerBlockEntity packager) {
            strength += fluidStrength(packager.getFluidTank().getFluid());
        } else if (be instanceof net.crystalnexus.block.entity.IndustrialPlantBlockEntity plant) {
            for (int tank = 0; tank < plant.kind().inputs(); tank++) strength += fluidStrength(plant.inputTank(tank).getFluid());
            for (int tank = 0; tank < plant.kind().outputs(); tank++) strength += fluidStrength(plant.outputTank(tank).getFluid());
        } else if (be instanceof TankBlockEntity tank) {
            // The controller owns the entire connected tank's inventory.
            strength += fluidStrength(tank.getTank().getFluid());
        } else if (be instanceof ShieldedFluidCaskBlockEntity cask) {
            strength += fluidStrength(cask.tank().getFluid()) * ShieldedFluidCaskBlockEntity.TRANSMISSION;
        } else if (be instanceof PipeStraightBlockEntity pipe) {
            strength += fluidStrength(pipe.bufferedFluid());
        } else if (be instanceof PipeJunctionBlockEntity junction) {
            strength += fluidStrength(junction.getFluidTank().getFluid());
        } else if (be instanceof IndustrialFluidPumpBlockEntity pump) {
            strength += fluidStrength(pump.fluid(null).getFluidInTank(0));
        } else if (be instanceof NodeExtractorBlockEntity extractor) {
            strength += fluidStrength(extractor.getFluidTank().getFluid());
            strength += fluidStrength(extractor.drilling().spent().getFluid());
        } else if (be instanceof NodeMinerBlockEntity miner) {
            strength += fluidStrength(miner.drilling().spent().getFluid());
        } else if (be instanceof ReactorComputerBlockEntity reactor) {
            strength += .8 * Math.max(0, reactor.getPersistentData().getInt("pendingWaste"));
        }
        if (be instanceof ShieldedWasteDrumBlockEntity) strength *= .0001;
        return strength;
    }

    private static double fluidStrength(FluidStack stack) {
        return stack.is(RadiationTags.RADIOACTIVE_FLUIDS) ? stack.getAmount() * .04 : 0;
    }
}
