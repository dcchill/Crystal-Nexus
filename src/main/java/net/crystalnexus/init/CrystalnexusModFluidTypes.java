/*
 * MCreator note: This file will be REGENERATED on each build.
 */
package net.crystalnexus.init;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.fluids.FluidType;

import net.crystalnexus.fluid.types.SteamFluidType;
import net.crystalnexus.fluid.types.OverfuelFluidType;
import net.crystalnexus.fluid.types.TemporalEssenceFluidType;
import net.crystalnexus.fluid.types.GasolineFluidType;
import net.crystalnexus.fluid.types.CrudeOilFluidType;
import net.crystalnexus.fluid.types.SulfuricAcidFluidType;
import net.crystalnexus.fluid.types.AcidicSlurryFluidType;
import net.crystalnexus.fluid.types.ResinFluidType;
import net.crystalnexus.fluid.types.InversionSolutionFluidType;
import net.crystalnexus.fluid.types.MineralSlurryFluidType;
import net.crystalnexus.fluid.types.OreTailingsFluidType;
import net.crystalnexus.fluid.types.ArgonFluidType;
import net.crystalnexus.fluid.types.NeutronFluxFluidType;
import net.crystalnexus.fluid.types.OxygenFluidType;
import net.crystalnexus.fluid.types.NitrogenFluidType;
import net.crystalnexus.fluid.types.AtmosphereFluidType;
import net.crystalnexus.fluid.types.BloodFluidType;
import net.crystalnexus.CrystalnexusMod;

public class CrystalnexusModFluidTypes {
	public static final DeferredRegister<FluidType> REGISTRY = DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, CrystalnexusMod.MODID);
	public static final DeferredHolder<FluidType, FluidType> CRUDE_OIL_TYPE = REGISTRY.register("crude_oil", () -> new CrudeOilFluidType());
	public static final DeferredHolder<FluidType, FluidType> SULFURIC_ACID_TYPE = REGISTRY.register("sulfuric_acid", SulfuricAcidFluidType::new);
	public static final DeferredHolder<FluidType, FluidType> ACIDIC_SLURRY_TYPE = REGISTRY.register("acidic_slurry", AcidicSlurryFluidType::new);
	public static final DeferredHolder<FluidType, FluidType> RESIN_TYPE = REGISTRY.register("resin", ResinFluidType::new);
	public static final DeferredHolder<FluidType, FluidType> INVERSION_SOLUTION_TYPE = REGISTRY.register("inversion_solution", InversionSolutionFluidType::new);
	public static final DeferredHolder<FluidType, FluidType> GASOLINE_TYPE = REGISTRY.register("gasoline", () -> new GasolineFluidType());
	public static final DeferredHolder<FluidType, FluidType> STEAM_TYPE = REGISTRY.register("steam", () -> new SteamFluidType());
	public static final DeferredHolder<FluidType, FluidType> OVERFUEL_TYPE = REGISTRY.register("overfuel", () -> new OverfuelFluidType());
	public static final DeferredHolder<FluidType, FluidType> TEMPORAL_ESSENCE_TYPE = REGISTRY.register("temporal_essence", () -> new TemporalEssenceFluidType());
	public static final DeferredHolder<FluidType, FluidType> MINERAL_SLURRY_TYPE = REGISTRY.register("mineral_slurry", MineralSlurryFluidType::new);
	public static final DeferredHolder<FluidType, FluidType> ORE_TAILINGS_TYPE = REGISTRY.register("ore_tailings", OreTailingsFluidType::new);
	public static final DeferredHolder<FluidType, FluidType> HEAVY_OIL_TYPE = REGISTRY.register("heavy_oil", () -> new net.crystalnexus.fluid.types.IndustrialProcessFluidType(1400, 2500));
	public static final DeferredHolder<FluidType, FluidType> PETROLEUM_GAS_TYPE = REGISTRY.register("petroleum_gas", () -> new net.crystalnexus.fluid.types.IndustrialProcessFluidType(-100, 200));
	public static final DeferredHolder<FluidType, FluidType> HIGH_PRESSURE_STEAM_TYPE = REGISTRY.register("high_pressure_steam", () -> new net.crystalnexus.fluid.types.IndustrialProcessFluidType(-100, 100));
	public static final DeferredHolder<FluidType, FluidType> RADIOACTIVE_SLURRY_TYPE = REGISTRY.register("radioactive_slurry", () -> new net.crystalnexus.fluid.types.IndustrialProcessFluidType(1800, 3000));
	public static final DeferredHolder<FluidType, FluidType> HOT_COOLANT_TYPE = REGISTRY.register("hot_coolant", () -> new net.crystalnexus.fluid.types.IndustrialProcessFluidType(1100, 1000));
	public static final DeferredHolder<FluidType, FluidType> DRILLING_MUD_TYPE = REGISTRY.register("drilling_mud", () -> new net.crystalnexus.fluid.types.IndustrialProcessFluidType(1600, 2500));
	public static final DeferredHolder<FluidType, FluidType> SPENT_DRILLING_MUD_TYPE = REGISTRY.register("spent_drilling_mud", () -> new net.crystalnexus.fluid.types.IndustrialProcessFluidType(1800, 3500));
	public static final DeferredHolder<FluidType, FluidType> SULFUR_DIOXIDE_TYPE = REGISTRY.register("sulfur_dioxide", () -> new net.crystalnexus.fluid.types.IndustrialProcessFluidType(-50, 150));
	public static final DeferredHolder<FluidType, FluidType> ARGON_TYPE = REGISTRY.register("argon", ArgonFluidType::new);
	public static final DeferredHolder<FluidType, FluidType> NEUTRON_FLUX_TYPE = REGISTRY.register("neutron_flux", NeutronFluxFluidType::new);
	public static final DeferredHolder<FluidType, FluidType> OXYGEN_TYPE = REGISTRY.register("oxygen", OxygenFluidType::new);
	public static final DeferredHolder<FluidType, FluidType> NITROGEN_TYPE = REGISTRY.register("nitrogen", NitrogenFluidType::new);
	public static final DeferredHolder<FluidType, FluidType> ATMOSPHERE_TYPE = REGISTRY.register("atmosphere", AtmosphereFluidType::new);
	public static final DeferredHolder<FluidType, FluidType> BLOOD_TYPE = REGISTRY.register("blood", BloodFluidType::new);
}
