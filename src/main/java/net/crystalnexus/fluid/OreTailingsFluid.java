package net.crystalnexus.fluid;

import net.crystalnexus.init.CrystalnexusModFluidTypes;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

/** Transported in tanks and pipes, retaining its source material. */
public abstract class OreTailingsFluid extends BaseFlowingFluid {
    private static final Properties PROPERTIES = new Properties(
        CrystalnexusModFluidTypes.ORE_TAILINGS_TYPE, CrystalnexusModFluids.ORE_TAILINGS,
        CrystalnexusModFluids.FLOWING_ORE_TAILINGS).tickRate(25).explosionResistance(100f);

    private OreTailingsFluid() { super(PROPERTIES); }

    public static final class Source extends OreTailingsFluid {
        @Override public int getAmount(FluidState state) { return 8; }
        @Override public boolean isSource(FluidState state) { return true; }
    }

    public static final class Flowing extends OreTailingsFluid {
        @Override protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }
        @Override public int getAmount(FluidState state) { return state.getValue(LEVEL); }
        @Override public boolean isSource(FluidState state) { return false; }
    }
}
