package net.crystalnexus.energy;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ProcessEnergyStorageTest {
    @Test
    void internalRecipePaysFullCostBeyondExternalLimit() {
        AtomicInteger updates = new AtomicInteger();
        var energy = new ProcessEnergyStorage(1_000_000, 1_000_000, 2_048, updates::incrementAndGet);
        assertEquals(524_288, energy.receiveEnergy(524_288, false));
        assertEquals(2_048, energy.extractEnergy(524_288, true));
        assertEquals(1, updates.get(), "Simulation must not dirty storage");
        assertTrue(energy.consume(524_288));
        assertEquals(0, energy.getEnergyStored());
        assertEquals(2, updates.get(), "Recipe must notify once for the entire debit");
    }

    @Test
    void incompleteRecipeLeavesEnergyUntouchedAndZeroExternalExtractStillAllowsProcessing() {
        AtomicInteger updates = new AtomicInteger();
        var energy = new ProcessEnergyStorage(8_192, 8_192, 0, updates::incrementAndGet);
        energy.receiveEnergy(4_096, false);
        assertFalse(energy.consume(8_192));
        assertEquals(4_096, energy.getEnergyStored());
        assertEquals(1, updates.get());
        assertEquals(0, energy.extractEnergy(4_096, false));
        assertTrue(energy.consume(4_096));
        assertEquals(0, energy.getEnergyStored());
        assertEquals(2, updates.get());
    }
}
