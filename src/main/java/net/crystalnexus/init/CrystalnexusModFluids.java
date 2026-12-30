/*
 * MCreator note: This file will be REGENERATED on each build.
 */
package net.crystalnexus.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ItemBlockRenderTypes;

import net.crystalnexus.fluid.SteamFluid;
import net.crystalnexus.fluid.OverfuelFluid;
import net.crystalnexus.fluid.TemporalEssenceFluid;
import net.crystalnexus.fluid.GasolineFluid;
import net.crystalnexus.fluid.CrudeOilFluid;
import net.crystalnexus.fluid.SulfuricAcidFluid;
import net.crystalnexus.fluid.AcidicSlurryFluid;
import net.crystalnexus.fluid.ResinFluid;
import net.crystalnexus.fluid.InversionSolutionFluid;
import net.crystalnexus.fluid.MineralSlurryFluid;
import net.crystalnexus.fluid.OreTailingsFluid;
import net.crystalnexus.fluid.ArgonFluid;
import net.crystalnexus.fluid.NeutronFluxFluid;
import net.crystalnexus.fluid.OxygenFluid;
import net.crystalnexus.fluid.AtmosphereFluid;
import net.crystalnexus.fluid.NitrogenFluid;
import net.crystalnexus.fluid.BloodFluid;
import net.crystalnexus.CrystalnexusMod;

public class CrystalnexusModFluids {
	public static final DeferredRegister<Fluid> REGISTRY = DeferredRegister.create(BuiltInRegistries.FLUID, CrystalnexusMod.MODID);
	public static final DeferredHolder<Fluid, FlowingFluid> CRUDE_OIL = REGISTRY.register("crude_oil", () -> new CrudeOilFluid.Source());
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_CRUDE_OIL = REGISTRY.register("flowing_crude_oil", () -> new CrudeOilFluid.Flowing());
	public static final DeferredHolder<Fluid, FlowingFluid> SULFURIC_ACID = REGISTRY.register("sulfuric_acid", SulfuricAcidFluid.Source::new);
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_SULFURIC_ACID = REGISTRY.register("flowing_sulfuric_acid", SulfuricAcidFluid.Flowing::new);
	public static final DeferredHolder<Fluid, FlowingFluid> ACIDIC_SLURRY = REGISTRY.register("acidic_slurry", AcidicSlurryFluid.Source::new);
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_ACIDIC_SLURRY = REGISTRY.register("flowing_acidic_slurry", AcidicSlurryFluid.Flowing::new);
	public static final DeferredHolder<Fluid, FlowingFluid> RESIN = REGISTRY.register("resin", ResinFluid.Source::new);
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_RESIN = REGISTRY.register("flowing_resin", ResinFluid.Flowing::new);
	public static final DeferredHolder<Fluid, FlowingFluid> INVERSION_SOLUTION = REGISTRY.register("inversion_solution", InversionSolutionFluid.Source::new);
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_INVERSION_SOLUTION = REGISTRY.register("flowing_inversion_solution", InversionSolutionFluid.Flowing::new);
	public static final DeferredHolder<Fluid, FlowingFluid> GASOLINE = REGISTRY.register("gasoline", () -> new GasolineFluid.Source());
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_GASOLINE = REGISTRY.register("flowing_gasoline", () -> new GasolineFluid.Flowing());
	public static final DeferredHolder<Fluid, FlowingFluid> STEAM = REGISTRY.register("steam", () -> new SteamFluid.Source());
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_STEAM = REGISTRY.register("flowing_steam", () -> new SteamFluid.Flowing());
	public static final DeferredHolder<Fluid, FlowingFluid> OVERFUEL = REGISTRY.register("overfuel", () -> new OverfuelFluid.Source());
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_OVERFUEL = REGISTRY.register("flowing_overfuel", () -> new OverfuelFluid.Flowing());
	public static final DeferredHolder<Fluid, FlowingFluid> TEMPORAL_ESSENCE = REGISTRY.register("temporal_essence", () -> new TemporalEssenceFluid.Source());
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_TEMPORAL_ESSENCE = REGISTRY.register("flowing_temporal_essence", () -> new TemporalEssenceFluid.Flowing());
	public static final DeferredHolder<Fluid, FlowingFluid> MINERAL_SLURRY = REGISTRY.register("mineral_slurry", MineralSlurryFluid.Source::new);
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_MINERAL_SLURRY = REGISTRY.register("flowing_mineral_slurry", MineralSlurryFluid.Flowing::new);
	public static final DeferredHolder<Fluid, FlowingFluid> ORE_TAILINGS = REGISTRY.register("ore_tailings", OreTailingsFluid.Source::new);
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_ORE_TAILINGS = REGISTRY.register("flowing_ore_tailings", OreTailingsFluid.Flowing::new);
	public static final DeferredHolder<Fluid, FlowingFluid> HEAVY_OIL = REGISTRY.register("heavy_oil", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Source(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.HEAVY_OIL_TYPE, () -> CrystalnexusModFluids.HEAVY_OIL.get(), () -> CrystalnexusModFluids.FLOWING_HEAVY_OIL.get()).tickRate(25).explosionResistance(100f)));
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_HEAVY_OIL = REGISTRY.register("flowing_heavy_oil", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Flowing(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.HEAVY_OIL_TYPE, () -> CrystalnexusModFluids.HEAVY_OIL.get(), () -> CrystalnexusModFluids.FLOWING_HEAVY_OIL.get()).tickRate(25).explosionResistance(100f)));
	public static final DeferredHolder<Fluid, FlowingFluid> PETROLEUM_GAS = REGISTRY.register("petroleum_gas", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Source(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.PETROLEUM_GAS_TYPE, () -> CrystalnexusModFluids.PETROLEUM_GAS.get(), () -> CrystalnexusModFluids.FLOWING_PETROLEUM_GAS.get()).tickRate(25).explosionResistance(100f)));
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_PETROLEUM_GAS = REGISTRY.register("flowing_petroleum_gas", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Flowing(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.PETROLEUM_GAS_TYPE, () -> CrystalnexusModFluids.PETROLEUM_GAS.get(), () -> CrystalnexusModFluids.FLOWING_PETROLEUM_GAS.get()).tickRate(25).explosionResistance(100f)));
	public static final DeferredHolder<Fluid, FlowingFluid> HIGH_PRESSURE_STEAM = REGISTRY.register("high_pressure_steam", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Source(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.HIGH_PRESSURE_STEAM_TYPE, () -> CrystalnexusModFluids.HIGH_PRESSURE_STEAM.get(), () -> CrystalnexusModFluids.FLOWING_HIGH_PRESSURE_STEAM.get()).tickRate(25).explosionResistance(100f)));
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_HIGH_PRESSURE_STEAM = REGISTRY.register("flowing_high_pressure_steam", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Flowing(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.HIGH_PRESSURE_STEAM_TYPE, () -> CrystalnexusModFluids.HIGH_PRESSURE_STEAM.get(), () -> CrystalnexusModFluids.FLOWING_HIGH_PRESSURE_STEAM.get()).tickRate(25).explosionResistance(100f)));
	public static final DeferredHolder<Fluid, FlowingFluid> RADIOACTIVE_SLURRY = REGISTRY.register("radioactive_slurry", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Source(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.RADIOACTIVE_SLURRY_TYPE, () -> CrystalnexusModFluids.RADIOACTIVE_SLURRY.get(), () -> CrystalnexusModFluids.FLOWING_RADIOACTIVE_SLURRY.get()).tickRate(25).explosionResistance(100f)));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_RADIOACTIVE_SLURRY = REGISTRY.register("flowing_radioactive_slurry", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Flowing(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.RADIOACTIVE_SLURRY_TYPE, () -> CrystalnexusModFluids.RADIOACTIVE_SLURRY.get(), () -> CrystalnexusModFluids.FLOWING_RADIOACTIVE_SLURRY.get()).tickRate(25).explosionResistance(100f)));
    public static final DeferredHolder<Fluid, FlowingFluid> HOT_COOLANT = REGISTRY.register("hot_coolant", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Source(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.HOT_COOLANT_TYPE, () -> CrystalnexusModFluids.HOT_COOLANT.get(), () -> CrystalnexusModFluids.FLOWING_HOT_COOLANT.get()).tickRate(25).explosionResistance(100f)));
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_HOT_COOLANT = REGISTRY.register("flowing_hot_coolant", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Flowing(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.HOT_COOLANT_TYPE, () -> CrystalnexusModFluids.HOT_COOLANT.get(), () -> CrystalnexusModFluids.FLOWING_HOT_COOLANT.get()).tickRate(25).explosionResistance(100f)));
    public static final DeferredHolder<Fluid, FlowingFluid> DRILLING_MUD = REGISTRY.register("drilling_mud", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Source(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.DRILLING_MUD_TYPE, () -> CrystalnexusModFluids.DRILLING_MUD.get(), () -> CrystalnexusModFluids.FLOWING_DRILLING_MUD.get()).tickRate(25).explosionResistance(100f)));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_DRILLING_MUD = REGISTRY.register("flowing_drilling_mud", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Flowing(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.DRILLING_MUD_TYPE, () -> CrystalnexusModFluids.DRILLING_MUD.get(), () -> CrystalnexusModFluids.FLOWING_DRILLING_MUD.get()).tickRate(25).explosionResistance(100f)));
    public static final DeferredHolder<Fluid, FlowingFluid> SPENT_DRILLING_MUD = REGISTRY.register("spent_drilling_mud", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Source(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.SPENT_DRILLING_MUD_TYPE, () -> CrystalnexusModFluids.SPENT_DRILLING_MUD.get(), () -> CrystalnexusModFluids.FLOWING_SPENT_DRILLING_MUD.get()).tickRate(25).explosionResistance(100f)));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_SPENT_DRILLING_MUD = REGISTRY.register("flowing_spent_drilling_mud", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Flowing(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.SPENT_DRILLING_MUD_TYPE, () -> CrystalnexusModFluids.SPENT_DRILLING_MUD.get(), () -> CrystalnexusModFluids.FLOWING_SPENT_DRILLING_MUD.get()).tickRate(25).explosionResistance(100f)));
    public static final DeferredHolder<Fluid, FlowingFluid> SULFUR_DIOXIDE = REGISTRY.register("sulfur_dioxide", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Source(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.SULFUR_DIOXIDE_TYPE, () -> CrystalnexusModFluids.SULFUR_DIOXIDE.get(), () -> CrystalnexusModFluids.FLOWING_SULFUR_DIOXIDE.get()).tickRate(25).explosionResistance(100f)));
    public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_SULFUR_DIOXIDE = REGISTRY.register("flowing_sulfur_dioxide", () -> new net.crystalnexus.fluid.IndustrialProcessFluid.Flowing(new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(CrystalnexusModFluidTypes.SULFUR_DIOXIDE_TYPE, () -> CrystalnexusModFluids.SULFUR_DIOXIDE.get(), () -> CrystalnexusModFluids.FLOWING_SULFUR_DIOXIDE.get()).tickRate(25).explosionResistance(100f)));
	public static final DeferredHolder<Fluid, FlowingFluid> ARGON = REGISTRY.register("argon", ArgonFluid.Source::new);
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_ARGON = REGISTRY.register("flowing_argon", ArgonFluid.Flowing::new);
	public static final DeferredHolder<Fluid, FlowingFluid> NEUTRON_FLUX = REGISTRY.register("neutron_flux", NeutronFluxFluid.Source::new);
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_NEUTRON_FLUX = REGISTRY.register("flowing_neutron_flux", NeutronFluxFluid.Flowing::new);
	public static final DeferredHolder<Fluid, FlowingFluid> OXYGEN = REGISTRY.register("oxygen", OxygenFluid.Source::new);
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_OXYGEN = REGISTRY.register("flowing_oxygen", OxygenFluid.Flowing::new);
	public static final DeferredHolder<Fluid, FlowingFluid> NITROGEN = REGISTRY.register("nitrogen", NitrogenFluid.Source::new);
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_NITROGEN = REGISTRY.register("flowing_nitrogen", NitrogenFluid.Flowing::new);
	public static final DeferredHolder<Fluid, FlowingFluid> ATMOSPHERE = REGISTRY.register("atmosphere", AtmosphereFluid.Source::new);
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_ATMOSPHERE = REGISTRY.register("flowing_atmosphere", AtmosphereFluid.Flowing::new);
	public static final DeferredHolder<Fluid, FlowingFluid> BLOOD = REGISTRY.register("blood", BloodFluid.Source::new);
	public static final DeferredHolder<Fluid, FlowingFluid> FLOWING_BLOOD = REGISTRY.register("flowing_blood", BloodFluid.Flowing::new);

	@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class FluidsClientSideHandler {
		@SubscribeEvent
		public static void clientSetup(FMLClientSetupEvent event) {
			ItemBlockRenderTypes.setRenderLayer(CrystalnexusModBlocks.TEMPORAL_EXPLOITER.get(), RenderType.cutout());
			ItemBlockRenderTypes.setRenderLayer(CRUDE_OIL.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_CRUDE_OIL.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(SULFURIC_ACID.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_SULFURIC_ACID.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(ACIDIC_SLURRY.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_ACIDIC_SLURRY.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(RESIN.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_RESIN.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(INVERSION_SOLUTION.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_INVERSION_SOLUTION.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(GASOLINE.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_GASOLINE.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(STEAM.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_STEAM.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(OVERFUEL.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_OVERFUEL.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(TEMPORAL_ESSENCE.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_TEMPORAL_ESSENCE.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(ARGON.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_ARGON.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(NEUTRON_FLUX.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_NEUTRON_FLUX.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(OXYGEN.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_OXYGEN.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(NITROGEN.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_NITROGEN.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(ATMOSPHERE.get(), RenderType.translucent());
			ItemBlockRenderTypes.setRenderLayer(FLOWING_ATMOSPHERE.get(), RenderType.translucent());
		}
	}
}
