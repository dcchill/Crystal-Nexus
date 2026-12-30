package net.crystalnexus.reactor;

import net.crystalnexus.block.entity.ReactorComputerBlockEntity;
import net.crystalnexus.block.entity.ReactorCoreBlockEntity;
import net.crystalnexus.block.entity.ReactorControlRodBlockEntity;
import net.crystalnexus.item.ReactorFuelCellItem;
import net.crystalnexus.init.CrystalnexusModGameRules;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
public final class ReactorSimulation {
	/** Layout-sized storage; block entities and reactivity are refreshed on every simulation call. */
	public static final class Scratch {
		private ReactorLayout layout;
		private ReactorCoreBlockEntity[] cores = new ReactorCoreBlockEntity[0];
		private BlockPos[] controlPositions = new BlockPos[0];
		private double[] reactivities = new double[0];
		private int[] controlIndices = new int[0];

		private void refresh(LevelAccessor world, ReactorLayout current) {
			if (layout != current) {
				layout = current;
				int size = current.fuelRods().size();
				cores = new ReactorCoreBlockEntity[size];
				controlIndices = new int[size];
				var columns = new java.util.LinkedHashMap<BlockPos, Integer>();
				for (int i = 0; i < size; i++) {
					controlIndices[i] = columns.computeIfAbsent(current.fuelRods().get(i).controlRodPos(), key -> columns.size());
				}
				controlPositions = columns.keySet().toArray(BlockPos[]::new);
				reactivities = new double[controlPositions.length];
			}
			for (int i = 0; i < cores.length; i++) {
				cores[i] = world.getBlockEntity(current.fuelRods().get(i).pos()) instanceof ReactorCoreBlockEntity core ? core : null;
			}
			for (int i = 0; i < controlPositions.length; i++) {
				reactivities[i] = world.getBlockEntity(controlPositions[i]) instanceof ReactorControlRodBlockEntity control
						? control.getReactivity() : 1.0;
			}
		}
	}

	private ReactorSimulation() {
	}

	public static void tick(LevelAccessor world, BlockPos pos, ReactorComputerBlockEntity computer) {
		CompoundTag data = computer.getPersistentData();
		long extractedEnergy = computer.consumeExtractedEnergy();
		double irradiationDraw = data.getDouble("lastIrradiationFE");
		double demandHeatFactor = ReactorBalance.demandHeatFactor(extractedEnergy + (long) irradiationDraw, data.getDouble("lastFEt") + irradiationDraw);
		data.putDouble("lastIrradiationFE", 0);
		data.putDouble("lastFEOutput", extractedEnergy);
		data.putDouble("maxFEt", 0);
        double temperature = Math.max(ReactorBalance.AMBIENT_TEMPERATURE, data.getDouble("heat"));
        if (temperature < ReactorBalance.MAX_TEMPERATURE) data.putInt("overheatTicks", 0);
        if (temperature >= ReactorBalance.SCRAM_TEMPERATURE && !computer.isScrammed()) computer.scram();
        ReactorLayout layout = computer.getCachedLayout();
		int radius = data.getInt("multiblockRadius");
		if (!data.getBoolean("canOpenInventory") || radius <= 0 || layout == null || !layout.valid) {
			data.putDouble("maxCooling", 0);
            data.putDouble("lastFEt", 0);
            double decay = decayHeat(data);
            data.putDouble("heatGenerated", decay);
            data.putDouble("heatRemoved", passiveHeatLoss(temperature));
            data.putDouble("heat", Math.clamp(temperature + decay - passiveHeatLoss(temperature),
                ReactorBalance.AMBIENT_TEMPERATURE, ReactorBalance.MAX_TEMPERATURE + 250));
            data.putDouble("coolantDemand", 0);
            data.putDouble("coolantUsed", 0);
            setStatus(world, pos, computer, layout == null ? "Offline" : layout.reason, 1);
			return;
		}
		double coolantEfficiency = coolantEfficiency(computer);
		double maxCooling = Math.min(layout.coolantCapacityMbT, computer.availableCoolant())
				* ReactorBalance.HEAT_PER_MB_COOLANT * coolantEfficiency + passiveHeatLoss(temperature);
		data.putDouble("maxCooling", maxCooling);
        if (computer.isScrammed()) {
            flushPendingWaste(computer);
            coolIdle(world, pos, computer, layout, temperature);
            return;
        }
        if (!flushPendingWaste(computer)) {
            coolIdle(world, pos, computer, layout, temperature);
            if (!computer.isScrammed()) setStatus(world, pos, computer, "Waste output blocked", 1);
            return;
        }
        Scratch scratch = computer.simulationScratch();
		scratch.refresh(world, layout);
		int darkMatterCells = 0;
		for (ReactorCoreBlockEntity core : scratch.cores) {
			if (core != null) {
				for (int slot = 0; slot < 3; slot++) {
					if (core.getItem(slot).is(CrystalnexusModItems.DARK_MATTER_FUEL_CELL.get())) darkMatterCells++;
				}
			}
		}
		double output = 0, heat = 0, activeRods = 0;
		for (int i = 0; i < scratch.cores.length; i++) {
			ReactorCoreBlockEntity core = scratch.cores[i];
			if (core == null) continue;
			ReactorLayout.FuelRod rod = layout.fuelRods().get(i);
			double insertion = scratch.reactivities[scratch.controlIndices[i]];
			for (int slot = 0; slot < 3; slot++) {
				if (!(core.getItem(slot).getItem() instanceof ReactorFuelCellItem cell)) continue;
				double feMultiplier = cell.feMultiplier();
				double heatMultiplier = cell.heatMultiplier();
				if (core.getItem(slot).is(CrystalnexusModItems.NEUTRONIC_REDSTONE_FUEL_CELL.get())
						&& (slot == 0 || !core.getItem(slot - 1).is(CrystalnexusModItems.NEUTRONIC_REDSTONE_FUEL_CELL.get()))
						&& (slot == 2 || !core.getItem(slot + 1).is(CrystalnexusModItems.NEUTRONIC_REDSTONE_FUEL_CELL.get()))) {
						feMultiplier *= 2;
						heatMultiplier *= 2;
				}
				if (core.getItem(slot).is(CrystalnexusModItems.DARK_MATTER_FUEL_CELL.get())) {
					feMultiplier *= ReactorBalance.darkMatterResonanceMultiplier(darkMatterCells);
				}
				output += rod.output() * insertion * feMultiplier / 3.0;
				heat += rod.heat() * insertion * heatMultiplier / 3.0;
				activeRods += insertion / 3.0;
			}
		}
		if (activeRods <= 0 || computer.getItem(2).getCount() >= 64) {
			coolIdle(world, pos, computer, layout, temperature);
            if (computer.getItem(2).getCount() >= 64 && !computer.isScrammed())
                setStatus(world, pos, computer, "Waste output blocked", 1);
			return;
		}
		double fuelPower = 1.0;
		if (computer.getItem(1).getItem() == CrystalnexusModItems.REACTOR_UPGRADE.get()) {
			fuelPower *= 1.50;
		}
		boolean permafrost = computer.getItem(1).getItem() == CrystalnexusModItems.REACTOR_UPGRADE_PERMAFROST.get();
		double tempEfficiency = temperatureCurve(temperature);
		int unthrottledFe = (int) Math.round(ReactorBalance.BASE_FE_PER_ROD_T * output * layout.fuelEfficiency * fuelPower * tempEfficiency);
		double unthrottledHeat = ReactorBalance.BASE_HEAT_PER_ROD_T * heat * fuelPower;
		unthrottledHeat *= 1.0 + Math.max(0, layout.fuelRods - layout.fuelColumns) * 0.08;
		unthrottledHeat *= demandHeatFactor;
		int coolantDemand = runningCoolantDemand(temperature, unthrottledHeat, coolantEfficiency);
		int coolantCapacity = layout.coolantCapacityMbT;
		int coolantOffset = permafrost ? (int) Math.floor(coolantDemand * ReactorBalance.PERMAFROST_COOLANT_OFFSET) : 0;
		data.putDouble("maxCooling", maxCooling + coolantOffset * ReactorBalance.HEAT_PER_MB_COOLANT * coolantEfficiency);
		int actualDemand = Math.max(0, coolantDemand - coolantOffset);
		int coolantUsed = 0;
		if (actualDemand > 0 && coolantCapacity > 0) {
			coolantUsed = computer.consumeCoolant(Math.min(actualDemand, coolantCapacity));
		}
		double operatingFactor = coolantDemand == 0 ? 1.0
				: Math.max(ReactorBalance.MIN_OPERATING_FACTOR, (coolantOffset + coolantUsed) / (double) coolantDemand);
		int fe = (int) Math.round(unthrottledFe * operatingFactor);
		double heatGenerated = unthrottledHeat * operatingFactor;
		double heatRemoved = (coolantOffset + coolantUsed) * ReactorBalance.HEAT_PER_MB_COOLANT * coolantEfficiency;
		double passiveHeatLoss = passiveHeatLoss(temperature);
		double nextTemperature = Math.max(ReactorBalance.AMBIENT_TEMPERATURE, temperature + heatGenerated - heatRemoved - passiveHeatLoss);
		data.putDouble("heat", Math.min(nextTemperature, ReactorBalance.MAX_TEMPERATURE + 250));
		data.putDouble("decayHeat", Math.max(data.getDouble("decayHeat") * ReactorBalance.DECAY_HEAT_RETENTION, heatGenerated * ReactorBalance.DECAY_HEAT_FRACTION));
		data.putDouble("maxHeat", ReactorBalance.MAX_TEMPERATURE);
		data.putDouble("lastFEt", fe);
		data.putDouble("heatGenerated", heatGenerated);
		data.putDouble("heatRemoved", heatRemoved + passiveHeatLoss);
		data.putDouble("coolantDemand", coolantDemand);
		data.putDouble("coolantCapacity", coolantCapacity);
		data.putDouble("coolantUsed", coolantUsed);
		data.putDouble("fuelEfficiency", layout.fuelEfficiency);
		data.putDouble("fuelColumns", layout.fuelColumns);
		data.putDouble("activeCoolantChannels", layout.activeCoolantChannels);
		if (nextTemperature >= ReactorBalance.SCRAM_TEMPERATURE) {
			computer.scram();
			setStatus(world, pos, computer, "SCRAM", 1);
			return;
		}
		int netFe = computer.divertPowerToIrradiation(fe, activeRods);
		data.putDouble("lastIrradiationFE", fe - netFe);
		fe = netFe;
		data.putDouble("lastFEt", fe);
		computer.getEnergyStorage().generateEnergy(fe, false);
		data.putDouble("maxFEt", fe);
		progressFuelCycle(computer, layout, scratch, operatingFactor, activeRods);
		String status = coolantCapacity < actualDemand ? "Cooling Capacity Limited"
				: coolantUsed < actualDemand ? "Coolant Limited" : "Stable";
		setStatus(world, pos, computer, status, 2);
		if (world instanceof ServerLevel level) {
			level.sendParticles(ParticleTypes.VAULT_CONNECTION, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0.5, 0, 0.5, 0);
		}
	}

	private static void coolIdle(LevelAccessor world, BlockPos pos, ReactorComputerBlockEntity computer, ReactorLayout layout, double temperature) {
		CompoundTag data = computer.getPersistentData();
		double decay = decayHeat(data);
		if (temperature <= ReactorBalance.AMBIENT_TEMPERATURE && decay == 0) {
			data.putDouble("heat", ReactorBalance.AMBIENT_TEMPERATURE);
			data.putDouble("lastFEt", 0);
			data.putDouble("heatGenerated", 0);
			data.putDouble("heatRemoved", 0);
			data.putDouble("coolantDemand", 0);
			data.putDouble("coolantUsed", 0);
			setStatus(world, pos, computer, computer.isScrammed() ? "SCRAM" : "Offline", 1);
			return;
		}
		int coolantCapacity = layout.coolantCapacityMbT;
		double coolantEfficiency = coolantEfficiency(computer);
		int coolantDemand = idleCoolantDemand(temperature, coolantEfficiency) + (int) Math.ceil(decay / (ReactorBalance.HEAT_PER_MB_COOLANT * coolantEfficiency));
		int coolantUsed = computer.consumeCoolant(Math.min(coolantDemand, coolantCapacity));
		double coolantHeatRemoved = coolantUsed * ReactorBalance.HEAT_PER_MB_COOLANT * coolantEfficiency;
		double passiveHeatLoss = passiveHeatLoss(temperature);
		double nextTemperature = Math.max(ReactorBalance.AMBIENT_TEMPERATURE, temperature + decay - coolantHeatRemoved - passiveHeatLoss);
		data.putDouble("heat", Math.min(nextTemperature, ReactorBalance.MAX_TEMPERATURE + 250));
		data.putDouble("maxHeat", ReactorBalance.MAX_TEMPERATURE);
		data.putDouble("lastFEt", 0);
		data.putDouble("heatGenerated", decay);
		data.putDouble("heatRemoved", coolantHeatRemoved + passiveHeatLoss);
		data.putDouble("coolantDemand", coolantDemand);
		data.putDouble("coolantCapacity", coolantCapacity);
		data.putDouble("coolantUsed", coolantUsed);
		data.putDouble("fuelEfficiency", layout.fuelEfficiency);
		data.putDouble("fuelColumns", layout.fuelColumns);
		data.putDouble("activeCoolantChannels", layout.activeCoolantChannels);
		if (nextTemperature >= ReactorBalance.SCRAM_TEMPERATURE && !computer.isScrammed()) computer.scram();
        setStatus(world, pos, computer, computer.isScrammed() ? "SCRAM" : "Cooling", 1);
        checkOverheat(world, computer, layout, nextTemperature);
    }

    private static double decayHeat(CompoundTag data) {
        double heat = data.getDouble("decayHeat") * ReactorBalance.DECAY_HEAT_RETENTION;
        if (heat < 0.001) heat = 0;
        data.putDouble("decayHeat", heat);
        return heat;
    }

    private static void checkOverheat(LevelAccessor world, ReactorComputerBlockEntity computer, ReactorLayout layout, double temperature) {
        var data = computer.getPersistentData();
        if (temperature < ReactorBalance.MAX_TEMPERATURE) {
            data.putInt("overheatTicks", 0);
            return;
        }
        int ticks = Math.min(100, data.getInt("overheatTicks") + 1);
        data.putInt("overheatTicks", ticks);
        if (ticks < 100 || !(world instanceof ServerLevel level)
                || level.getGameRules().getBoolean(CrystalnexusModGameRules.DISABLE_MELTDOWNS)
                || layout.fuelRods().isEmpty()) return;
        BlockPos damaged = layout.fuelRods().get(0).pos();
        if (level.getBlockEntity(damaged) instanceof ReactorCoreBlockEntity) {
            level.setBlockAndUpdate(damaged, CrystalnexusModBlocks.RAD_PLACEHOLDER.get().defaultBlockState());
            computer.invalidateLayout();
            computer.updateLayoutCache(ReactorLayout.invalid("Core damaged"));
            data.putBoolean("canOpenInventory", false);
            data.putInt("overheatTicks", 0);
        }
	}

	private static double coolantEfficiency(ReactorComputerBlockEntity computer) {
		return computer.getFluidTank().getFluid().is(CrystalnexusModFluids.NITROGEN.get()) ? 2.5 : 1.0;
	}

	static int runningCoolantDemand(double temperature, double heatGenerated, double coolantEfficiency) {
		double requestedHeatRemoval = heatGenerated - passiveHeatLoss(temperature)
				+ (temperature - ReactorBalance.TARGET_TEMPERATURE) * ReactorBalance.COOLING_FEEDBACK_PER_DEGREE;
		return (int) Math.ceil(Math.max(0, requestedHeatRemoval) / (ReactorBalance.HEAT_PER_MB_COOLANT * coolantEfficiency));
	}

	private static int idleCoolantDemand(double temperature, double coolantEfficiency) {
		double requestedHeatRemoval = (temperature - ReactorBalance.AMBIENT_TEMPERATURE) * ReactorBalance.IDLE_COOLING_PER_DEGREE;
		return (int) Math.ceil(Math.max(0, requestedHeatRemoval) / (ReactorBalance.HEAT_PER_MB_COOLANT * coolantEfficiency));
	}

	private static double passiveHeatLoss(double temperature) {
		return Math.max(0, temperature - ReactorBalance.AMBIENT_TEMPERATURE) * ReactorBalance.PASSIVE_HEAT_LOSS_PER_DEGREE;
	}

	public static boolean isFuel(ItemStack fuel) {
		return fuel.getItem() instanceof ReactorFuelCellItem;
	}

	private static void progressFuelCycle(ReactorComputerBlockEntity computer, ReactorLayout layout, Scratch scratch,
			double operatingFactor, double activeRods) {
		CompoundTag data = computer.getPersistentData();
		double burn = activeRods * operatingFactor / Math.max(0.25, layout.fuelEfficiency)
				* ReactorBalance.FUEL_BURN_RATE_MULTIPLIER;
		for (int i = 0; i < scratch.cores.length; i++) {
			ReactorCoreBlockEntity core = scratch.cores[i];
			if (core == null) continue;
			double insertion = scratch.reactivities[scratch.controlIndices[i]];
			for (int slot = 0; slot < 3; slot++) {
				if (isFuel(core.getItem(slot))) core.addWear(slot, insertion * operatingFactor
						/ Math.max(0.25, layout.fuelEfficiency) * ReactorBalance.FUEL_BURN_RATE_MULTIPLIER);
			}
		}
		double maxProgress = 2000;
		double progress = data.getDouble("progress") + burn;
		data.putDouble("maxProgress", maxProgress);
		if (progress < maxProgress) {
			data.putDouble("progress", progress);
			return;
		}
		data.putDouble("progress", progress - maxProgress);
		int wasteProduced = Math.max(1, (int) Math.round(activeRods * ReactorBalance.WASTE_MULTIPLIER));
        data.putInt("pendingWaste", Math.max(0, data.getInt("pendingWaste")) + wasteProduced);
        flushPendingWaste(computer);
	}

    /** Preserve all produced waste even when a batch exceeds the last open output spaces. */
    private static boolean flushPendingWaste(ReactorComputerBlockEntity computer) {
        CompoundTag data = computer.getPersistentData();
        int pending = Math.max(0, data.getInt("pendingWaste"));
        if (pending == 0) return true;
        ItemStack current = computer.getItem(2);
        if (!current.isEmpty() && !current.is(CrystalnexusModItems.BLUTONIUM_WASTE.get())) return false;
        int moved = Math.min(pending, Math.max(0, 64 - current.getCount()));
        if (moved > 0) {
            computer.setItem(2, new ItemStack(CrystalnexusModItems.BLUTONIUM_WASTE.get(), current.getCount() + moved));
            data.putInt("pendingWaste", pending - moved);
            computer.machineSync.dataChanged();
        }
        return pending == moved;
    }

	static double temperatureCurve(double temperature) {
		return interpolate(temperature, ReactorBalance.AMBIENT_TEMPERATURE, 0.60,
				ReactorBalance.SCRAM_TEMPERATURE, 1.20);
	}

	private static double interpolate(double value, double lowerX, double lowerY, double upperX, double upperY) {
		return lowerY + (upperY - lowerY) * Math.min(1, Math.max(0, (value - lowerX) / (upperX - lowerX)));
	}

	private static void setStatus(LevelAccessor world, BlockPos pos, ReactorComputerBlockEntity computer, String status, int blockState) {
		CompoundTag data = computer.getPersistentData();
		boolean statusChanged = !status.equals(data.getString("reactorStatus"));
		data.putString("reactorStatus", status);
		computer.machineSync.dataChanged();
		if (world instanceof Level level) {
			var state = level.getBlockState(pos);
			boolean blockChanged = state.getBlock().getStateDefinition().getProperty("blockstate") instanceof net.minecraft.world.level.block.state.properties.IntegerProperty prop
					&& prop.getPossibleValues().contains(blockState) && state.getValue(prop) != blockState;
			if (blockChanged && state.getBlock().getStateDefinition().getProperty("blockstate") instanceof net.minecraft.world.level.block.state.properties.IntegerProperty prop) {
				level.setBlock(pos, state.setValue(prop, blockState), 3);
			}
			if (statusChanged || blockChanged)
				level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
			if (statusChanged && "SCRAM".equals(status) && !level.getLevelData().getGameRules().getBoolean(CrystalnexusModGameRules.DISABLE_MELTDOWNS)) {
				level.playSound(null, pos, BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("crystalnexus:reactor_failure")), SoundSource.BLOCKS, 1, 1);
			}
		}
	}
}
