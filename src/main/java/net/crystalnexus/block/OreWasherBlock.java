package net.crystalnexus.block;

import net.crystalnexus.processing.MachineTier;
import net.crystalnexus.processing.TieredMachineBlock;

public final class OreWasherBlock extends FluidChemicalReactionChamberBlock implements TieredMachineBlock {
    @Override public MachineTier machineTier() {
        return MachineTier.CRYSTAL;
    }
}
