package net.crystalnexus.extraction;

import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;

/** Geological reserves count primary items or millibuckets; associated minerals are deterministic. */
public enum DepositKind {
    IRON("Iron / sulfur", 256, 1_024, 0, 8),
    COPPER("Copper / gold", 256, 1_024, 0, 8),
    AZURINE("Azurine / clay", 192, 2_048, 1, 6),
    BLUTONIUM("Blutonium / radioactive gangue", 128, 4_096, 2, 4),
    OIL("Crude oil", 96_000, 2_048, 0, 0);

    private final String label;
    private final int reserve, energy, requiredHead, byproductInterval;
    DepositKind(String label, int reserve, int energy, int requiredHead, int byproductInterval) {
        this.label = label;
        this.reserve = reserve;
        this.energy = energy;
        this.requiredHead = requiredHead;
        this.byproductInterval = byproductInterval;
    }

    public String label() { return label; }
    public int baseReserve() { return reserve; }
    public int energy() { return energy; }
    public int requiredHead() { return requiredHead; }
    public int byproductInterval() { return byproductInterval; }
    public boolean fluid() { return this == OIL; }

    public ItemStack primary(int amount) {
        return switch (this) {
            case IRON -> new ItemStack(Items.RAW_IRON, amount);
            case COPPER -> new ItemStack(Items.RAW_COPPER, amount);
            case AZURINE -> new ItemStack(CrystalnexusModItems.RAW_ILMENITE.get(), amount);
            case BLUTONIUM -> new ItemStack(CrystalnexusModItems.RAW_BLUTONIUM.get(), amount);
            case OIL -> ItemStack.EMPTY;
        };
    }

    public ItemStack secondary(int amount) {
        if (amount <= 0) return ItemStack.EMPTY;
        return switch (this) {
            case IRON -> new ItemStack(CrystalnexusModItems.SULFUR_DUST.get(), amount);
            case COPPER -> new ItemStack(Items.RAW_GOLD, amount);
            case AZURINE -> new ItemStack(Items.CLAY_BALL, amount);
            case BLUTONIUM -> new ItemStack(CrystalnexusModItems.RADIOACTIVE_GANGUE.get(), amount);
            case OIL -> ItemStack.EMPTY;
        };
    }

    public FluidStack fluid(int amount) {
        return fluid() ? new FluidStack(CrystalnexusModFluids.CRUDE_OIL.get(), amount) : FluidStack.EMPTY;
    }
}
