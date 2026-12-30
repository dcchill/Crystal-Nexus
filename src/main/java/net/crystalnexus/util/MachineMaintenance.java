package net.crystalnexus.util;

import net.crystalnexus.block.entity.*;
import net.crystalnexus.processing.MachineTier;
import net.crystalnexus.processing.TieredMachineBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Cumulative paid work, in FE-equivalent units. Idle time and external transfers never cause wear. */
public final class MachineMaintenance {
    public static final String WORK_TAG = "industrialServiceWork";
    public static final long SERVICE_LIMIT = 1_024_000_000L;
    public static final long SERVICE_WARNING = SERVICE_LIMIT * 4 / 5;

    private MachineMaintenance() {}

    public static boolean supports(BlockEntity machine) {
        if (machine == null) return false;
        if (machine instanceof IndustrialPlantBlockEntity || machine instanceof ParticleAcceleratorControllerBlockEntity
            || machine instanceof PlasmaGeneratorControllerBlockEntity || machine instanceof MatterTransmutationTableBlockEntity
            || machine instanceof GravitationalArrayControllerBlockEntity || machine instanceof ReactionChamberComputerBlockEntity) return true;
        if (!(machine.getBlockState().getBlock() instanceof TieredMachineBlock tier)
                || tier.machineTier().level() < MachineTier.TITANIUM_CARBIDE.level()) return false;
        return machine instanceof CrystalCrusherBlockEntity || machine instanceof DustSeparatorBlockEntity
            || machine instanceof IronSmelterBlockEntity || machine instanceof CrystalSmelterBlockEntity
            || machine instanceof ChlorophyteSmelterBlockEntity || machine instanceof InvertiumSmelterBlockEntity
            || machine instanceof CircuitPressBlockEntity || machine instanceof RefineryBlockEntity
            || machine instanceof FluidChemicalReactionChamberBlockEntity || machine instanceof PartsAssemblerBlockEntity
            || machine instanceof ArcFurnaceBlockEntity;
    }

    public static long work(BlockEntity machine) {
        return supports(machine) ? Math.clamp(machine.getPersistentData().getLong(WORK_TAG), 0, SERVICE_LIMIT) : 0;
    }

    public static boolean due(BlockEntity machine) { return work(machine) >= SERVICE_LIMIT; }
    public static boolean warning(BlockEntity machine) { return work(machine) >= SERVICE_WARNING; }
    public static int condition(BlockEntity machine) { return 100 - (int) (work(machine) * 100 / SERVICE_LIMIT); }

    public static void recordWork(BlockEntity machine, long amount) {
        if (amount <= 0 || !supports(machine) || machine.getLevel() == null || machine.getLevel().isClientSide()) return;
        long old = work(machine);
        long next = old + Math.min(amount, SERVICE_LIMIT - old);
        if (next == old) return;
        machine.getPersistentData().putLong(WORK_TAG, next);
        machine.setChanged();
        if (old < SERVICE_WARNING && next >= SERVICE_WARNING || next == SERVICE_LIMIT) sync(machine);
    }

    public static boolean service(BlockEntity machine) {
        if (!supports(machine) || machine.getLevel() == null || machine.getLevel().isClientSide() || work(machine) == 0) return false;
        machine.getPersistentData().remove(WORK_TAG);
        sync(machine);
        return true;
    }

    public static Component status(BlockEntity machine) {
        return Component.literal("Condition " + condition(machine) + "%" + (due(machine) ? " · Service required" : warning(machine) ? " · Service soon" : ""))
            .withColor(due(machine) ? 0xFF7777 : warning(machine) ? 0xFFCC75 : 0x85E0A3);
    }

    private static void sync(BlockEntity machine) {
        machine.setChanged();
        var level = machine.getLevel();
        if (level != null) level.sendBlockUpdated(machine.getBlockPos(), machine.getBlockState(), machine.getBlockState(), 2);
    }
}
