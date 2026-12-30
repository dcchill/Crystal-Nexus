package net.crystalnexus.fluid.logistics;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/** Material limits for industrial fluid conduits. Tags allow pack authors to rate other fluids. */
public enum PipeRating {
    COPPER(1_250, false), CRYSTAL(5_000, true), FERROSTEEL(10_000, true);

    public static final TagKey<Fluid> PRESSURIZED = tag("pressurized_fluids");
    public static final TagKey<Fluid> CORROSIVE = tag("corrosive_fluids");
    private final int capacity;
    private final boolean sealed;

    PipeRating(int capacity, boolean sealed) {
        this.capacity = capacity;
        this.sealed = sealed;
    }

    private static TagKey<Fluid> tag(String path) {
        return TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("crystalnexus", path));
    }

    public int capacity() { return capacity; }
    public boolean sealed() { return sealed; }
    public boolean accepts(FluidStack stack) {
        return sealed || (!stack.is(PRESSURIZED) && !stack.is(CORROSIVE));
    }
}
