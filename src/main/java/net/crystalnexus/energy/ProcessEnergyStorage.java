package net.crystalnexus.energy;

import net.neoforged.neoforge.energy.EnergyStorage;
import net.crystalnexus.util.MachineMaintenance;
import net.minecraft.world.level.block.entity.BlockEntity;

/** External FE transfer limits are independent of the cost of an internal recipe. */
public class ProcessEnergyStorage extends EnergyStorage {
    private final Runnable onChanged;
    private final BlockEntity machine;

    public ProcessEnergyStorage(int capacity, int maxReceive, int maxExtract, Runnable onChanged) {
        this(null, capacity, maxReceive, maxExtract, onChanged);
    }

    public ProcessEnergyStorage(BlockEntity machine, int capacity, int maxReceive, int maxExtract, Runnable onChanged) {
        super(capacity, maxReceive, maxExtract, 0);
        this.machine = machine;
        this.onChanged = onChanged;
    }

    public boolean consume(int amount) {
        if (amount < 0 || energy < amount || amount > 0 && MachineMaintenance.due(machine)) return false;
        if (amount > 0) {
            energy -= amount;
            MachineMaintenance.recordWork(machine, amount);
            onChanged.run();
        }
        return true;
    }

    @Override
    public int receiveEnergy(int amount, boolean simulate) {
        int received = super.receiveEnergy(amount, simulate);
        if (!simulate && received > 0) onChanged.run();
        return received;
    }

    @Override
    public int extractEnergy(int amount, boolean simulate) {
        int extracted = super.extractEnergy(amount, simulate);
        if (!simulate && extracted > 0) onChanged.run();
        return extracted;
    }
}
