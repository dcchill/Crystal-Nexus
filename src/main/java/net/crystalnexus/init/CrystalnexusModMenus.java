/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.crystalnexus.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.Registries;
import net.minecraft.client.Minecraft;

import net.crystalnexus.world.inventory.WasteOutputGuiMenu;
import net.crystalnexus.world.inventory.ArcFurnaceMenu;
import net.crystalnexus.world.inventory.WarpPadGuiMenu;
import net.crystalnexus.world.inventory.UltimaSmelterGuiMenu;
import net.crystalnexus.world.inventory.TurbineGUIMenu;
import net.crystalnexus.world.inventory.TesseractGuiMenu;
import net.crystalnexus.world.inventory.SteamEngineGUIMenu;
import net.crystalnexus.world.inventory.SteamChamberGUIMenu;
import net.crystalnexus.world.inventory.SmartSplitterGUIMenu;
import net.crystalnexus.world.inventory.SingularityMatrixGUIMenu;
import net.crystalnexus.world.inventory.SingularityCompressorGUIMenu;
import net.crystalnexus.world.inventory.SeparatorGuiMenu;
import net.crystalnexus.world.inventory.ReactorGUIMenu;
import net.crystalnexus.world.inventory.ControlRodGuiMenu;
import net.crystalnexus.world.inventory.SolarEngineMenu;
import net.crystalnexus.world.inventory.PlasmaGeneratorMenu;
import net.crystalnexus.world.inventory.GasolineGeneratorMenu;
import net.crystalnexus.world.inventory.ReactionGUIMenu;
import net.crystalnexus.world.inventory.QuarryGUIMenu;
import net.crystalnexus.world.inventory.HyperLaserQuarryMenu;
import net.crystalnexus.world.inventory.QuantumMinerGUIMenu;
import net.crystalnexus.world.inventory.PistonGenGUIMenu;
import net.crystalnexus.world.inventory.OreProGUIMenu;
import net.crystalnexus.world.inventory.OreGenGUIMenu;
import net.crystalnexus.world.inventory.NodeMinerGUIMenu;
import net.crystalnexus.world.inventory.NodeExtractorGUIMenu;
import net.crystalnexus.world.inventory.MultiblockGuiPage6Menu;
import net.crystalnexus.world.inventory.MultiblockGuiPage5Menu;
import net.crystalnexus.world.inventory.MultiblockGuiPage4Menu;
import net.crystalnexus.world.inventory.MultiblockGuiPage3Menu;
import net.crystalnexus.world.inventory.MultiblockGuiPage2Menu;
import net.crystalnexus.world.inventory.MultiblockGuiPage1Menu;
import net.crystalnexus.world.inventory.MatterTransmutationGUIMenu;
import net.crystalnexus.world.inventory.ItemElevatorGuiMenu;
import net.crystalnexus.world.inventory.ItemElevatorGuiDownMenu;
import net.crystalnexus.world.inventory.ItemCollectorGUIMenu;
import net.crystalnexus.world.inventory.ItemChargerGuiMenu;
import net.crystalnexus.world.inventory.IronSmelterGuiMenu;
import net.crystalnexus.world.inventory.PartsAssemblerMenu;
import net.crystalnexus.world.inventory.InverterGuiMenu;
import net.crystalnexus.world.inventory.FluidPackagerGUIMenu;
import net.crystalnexus.world.inventory.FactoryItemControllerGuiMenu;
import net.crystalnexus.world.inventory.FactoryControllerGuiMenu;
import net.crystalnexus.world.inventory.ExtractinatorGuiMenu;
import net.crystalnexus.world.inventory.EnergyExtractorGUIMenu;
import net.crystalnexus.world.inventory.DepotMenu;
import net.crystalnexus.world.inventory.DepotCliMenu;
import net.crystalnexus.world.inventory.DepotCableConnectionMenu;
import net.crystalnexus.world.inventory.CraftingProcessorMenu;
import net.crystalnexus.world.inventory.CrystalPurifierGUIMenu;
import net.crystalnexus.world.inventory.CrusherGuiMenu;
import net.crystalnexus.world.inventory.MasticatorMenu;
import net.crystalnexus.world.inventory.HemolyzerMenu;
import net.crystalnexus.world.inventory.HemochanterMenu;
import net.crystalnexus.world.inventory.CelestialGearForgeMenu;
import net.crystalnexus.world.inventory.CraftingFactoryGUIMenu;
import net.crystalnexus.world.inventory.ContainerGUIMenu;
import net.crystalnexus.world.inventory.ComputationClusterGUIMenu;
import net.crystalnexus.world.inventory.CircuitPressGUIMenu;
import net.crystalnexus.world.inventory.ChemicalReactionChamberGUIMenu;
import net.crystalnexus.world.inventory.FluidChemicalReactionChamberGUIMenu;
import net.crystalnexus.world.inventory.CryogenicFlashFreezerMenu;
import net.crystalnexus.world.inventory.RefineryMenu;
import net.crystalnexus.world.inventory.TemporalExploiterMenu;
import net.crystalnexus.world.inventory.BlueprintGUIMenu;
import net.crystalnexus.world.inventory.BlockPlacerGuiMenu;
import net.crystalnexus.world.inventory.BioSIMGuiMenu;
import net.crystalnexus.world.inventory.BioMGuiMenu;
import net.crystalnexus.world.inventory.BioMCGuiMenu;
import net.crystalnexus.world.inventory.BatteryMonitorGuiMenu;
import net.crystalnexus.world.inventory.AcceleratorGuiMenu;
import net.crystalnexus.world.inventory.GravitationalArrayMenu;
import net.crystalnexus.world.inventory.CometForgeMenu;
import net.crystalnexus.world.inventory.SolarSimulatorMenu;
import net.crystalnexus.world.inventory.AOEChargerGuiMenu;
import net.crystalnexus.world.inventory.NeutronFluxChamberHatchMenu;
import net.crystalnexus.network.MenuStateUpdateMessage;
import net.crystalnexus.CrystalnexusMod;

import java.util.Map;

public class CrystalnexusModMenus {
	public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(Registries.MENU, CrystalnexusMod.MODID);
	public static final DeferredHolder<MenuType<?>, MenuType<CrystalPurifierGUIMenu>> CRYSTAL_PURIFIER_GUI = REGISTRY.register("crystal_purifier_gui", () -> IMenuTypeExtension.create(CrystalPurifierGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CrusherGuiMenu>> CRUSHER_GUI = REGISTRY.register("crusher_gui", () -> IMenuTypeExtension.create(CrusherGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<MasticatorMenu>> MASTICATOR = REGISTRY.register("gene_splicer", () -> IMenuTypeExtension.create(MasticatorMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<HemolyzerMenu>> HEMOLYZER = REGISTRY.register("hemolyzer", () -> IMenuTypeExtension.create(HemolyzerMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<HemochanterMenu>> HEMOCHANTER = REGISTRY.register("hemochanter", () -> IMenuTypeExtension.create(HemochanterMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CelestialGearForgeMenu>> CELESTIAL_GEAR_FORGE = REGISTRY.register("celestial_gear_forge", () -> IMenuTypeExtension.create(CelestialGearForgeMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<SeparatorGuiMenu>> SEPARATOR_GUI = REGISTRY.register("separator_gui", () -> IMenuTypeExtension.create(SeparatorGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<OreGenGUIMenu>> ORE_GEN_GUI = REGISTRY.register("ore_gen_gui", () -> IMenuTypeExtension.create(OreGenGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<net.crystalnexus.world.inventory.MawMenu>> MAW = REGISTRY.register("maw", () -> IMenuTypeExtension.create(net.crystalnexus.world.inventory.MawMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ItemCollectorGUIMenu>> ITEM_COLLECTOR_GUI = REGISTRY.register("item_collector_gui", () -> IMenuTypeExtension.create(ItemCollectorGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ExtractinatorGuiMenu>> EXTRACTINATOR_GUI = REGISTRY.register("extractinator_gui", () -> IMenuTypeExtension.create(ExtractinatorGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ReactorGUIMenu>> REACTOR_GUI = REGISTRY.register("reactor_gui", () -> IMenuTypeExtension.create(ReactorGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ControlRodGuiMenu>> CONTROL_ROD_GUI = REGISTRY.register("control_rod_gui", () -> IMenuTypeExtension.create(ControlRodGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<IronSmelterGuiMenu>> IRON_SMELTER_GUI = REGISTRY.register("iron_smelter_gui", () -> IMenuTypeExtension.create(IronSmelterGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ArcFurnaceMenu>> ARC_FURNACE = REGISTRY.register("arc_furnace", () -> IMenuTypeExtension.create(ArcFurnaceMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<net.crystalnexus.world.inventory.DroneMenu>> DRONE = REGISTRY.register("drone", () -> IMenuTypeExtension.create(net.crystalnexus.world.inventory.DroneMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<net.crystalnexus.world.inventory.AssemblyLineMenu>> ASSEMBLY_LINE = REGISTRY.register("assembly_line", () -> IMenuTypeExtension.create(net.crystalnexus.world.inventory.AssemblyLineMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<PartsAssemblerMenu>> PARTS_ASSEMBLER = REGISTRY.register("parts_assembler", () -> IMenuTypeExtension.create(PartsAssemblerMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<net.crystalnexus.world.inventory.ProcessingModuleMenu>> PROCESSING_MODULE = REGISTRY.register("processing_module", () -> IMenuTypeExtension.create(net.crystalnexus.world.inventory.ProcessingModuleMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<TesseractGuiMenu>> TESSERACT_GUI = REGISTRY.register("tesseract_gui", () -> IMenuTypeExtension.create(TesseractGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CircuitPressGUIMenu>> CIRCUIT_PRESS_GUI = REGISTRY.register("circuit_press_gui", () -> IMenuTypeExtension.create(CircuitPressGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<FactoryControllerGuiMenu>> FACTORY_CONTROLLER_GUI = REGISTRY.register("factory_controller_gui", () -> IMenuTypeExtension.create(FactoryControllerGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<FactoryItemControllerGuiMenu>> FACTORY_ITEM_CONTROLLER_GUI = REGISTRY.register("factory_item_controller_gui", () -> IMenuTypeExtension.create(FactoryItemControllerGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<InverterGuiMenu>> INVERTER_GUI = REGISTRY.register("inverter_gui", () -> IMenuTypeExtension.create(InverterGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ReactionGUIMenu>> REACTION_GUI = REGISTRY.register("reaction_gui", () -> IMenuTypeExtension.create(ReactionGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<UltimaSmelterGuiMenu>> ULTIMA_SMELTER_GUI = REGISTRY.register("ultima_smelter_gui", () -> IMenuTypeExtension.create(UltimaSmelterGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<EnergyExtractorGUIMenu>> ENERGY_EXTRACTOR_GUI = REGISTRY.register("energy_extractor_gui", () -> IMenuTypeExtension.create(EnergyExtractorGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<MatterTransmutationGUIMenu>> MATTER_TRANSMUTATION_GUI = REGISTRY.register("matter_transmutation_gui", () -> IMenuTypeExtension.create(MatterTransmutationGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<BlockPlacerGuiMenu>> BLOCK_PLACER_GUI = REGISTRY.register("block_placer_gui", () -> IMenuTypeExtension.create(BlockPlacerGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<SingularityCompressorGUIMenu>> SINGULARITY_COMPRESSOR_GUI = REGISTRY.register("singularity_compressor_gui", () -> IMenuTypeExtension.create(SingularityCompressorGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ChemicalReactionChamberGUIMenu>> CHEMICAL_REACTION_CHAMBER_GUI = REGISTRY.register("chemical_reaction_chamber_gui", () -> IMenuTypeExtension.create(ChemicalReactionChamberGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<FluidChemicalReactionChamberGUIMenu>> FLUID_CHEMICAL_REACTION_CHAMBER_GUI = REGISTRY.register("fluid_chemical_reaction_chamber_gui", () -> IMenuTypeExtension.create(FluidChemicalReactionChamberGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CryogenicFlashFreezerMenu>> CRYOGENIC_FLASH_FREEZER = REGISTRY.register("cryogenic_flash_freezer", () -> IMenuTypeExtension.create(CryogenicFlashFreezerMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<RefineryMenu>> REFINERY_GUI = REGISTRY.register("refinery_gui", () -> IMenuTypeExtension.create(RefineryMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<TemporalExploiterMenu>> TEMPORAL_EXPLOITER = REGISTRY.register("temporal_exploiter", () -> IMenuTypeExtension.create(TemporalExploiterMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ContainerGUIMenu>> CONTAINER_GUI = REGISTRY.register("container_gui", () -> IMenuTypeExtension.create(ContainerGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<QuantumMinerGUIMenu>> QUANTUM_MINER_GUI = REGISTRY.register("quantum_miner_gui", () -> IMenuTypeExtension.create(QuantumMinerGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<TurbineGUIMenu>> TURBINE_GUI = REGISTRY.register("turbine_gui", () -> IMenuTypeExtension.create(TurbineGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<OreProGUIMenu>> ORE_PRO_GUI = REGISTRY.register("ore_pro_gui", () -> IMenuTypeExtension.create(OreProGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<BioMGuiMenu>> BIO_M_GUI = REGISTRY.register("bio_m_gui", () -> IMenuTypeExtension.create(BioMGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<BioMCGuiMenu>> BIO_MC_GUI = REGISTRY.register("bio_mc_gui", () -> IMenuTypeExtension.create(BioMCGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<BioSIMGuiMenu>> BIO_SIM_GUI = REGISTRY.register("bio_sim_gui", () -> IMenuTypeExtension.create(BioSIMGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<BatteryMonitorGuiMenu>> BATTERY_MONITOR_GUI = REGISTRY.register("battery_monitor_gui", () -> IMenuTypeExtension.create(BatteryMonitorGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<MultiblockGuiPage1Menu>> MULTIBLOCK_GUI_PAGE_1 = REGISTRY.register("multiblock_gui_page_1", () -> IMenuTypeExtension.create(MultiblockGuiPage1Menu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<MultiblockGuiPage2Menu>> MULTIBLOCK_GUI_PAGE_2 = REGISTRY.register("multiblock_gui_page_2", () -> IMenuTypeExtension.create(MultiblockGuiPage2Menu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<MultiblockGuiPage3Menu>> MULTIBLOCK_GUI_PAGE_3 = REGISTRY.register("multiblock_gui_page_3", () -> IMenuTypeExtension.create(MultiblockGuiPage3Menu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<MultiblockGuiPage4Menu>> MULTIBLOCK_GUI_PAGE_4 = REGISTRY.register("multiblock_gui_page_4", () -> IMenuTypeExtension.create(MultiblockGuiPage4Menu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<MultiblockGuiPage5Menu>> MULTIBLOCK_GUI_PAGE_5 = REGISTRY.register("multiblock_gui_page_5", () -> IMenuTypeExtension.create(MultiblockGuiPage5Menu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<WarpPadGuiMenu>> WARP_PAD_GUI = REGISTRY.register("warp_pad_gui", () -> IMenuTypeExtension.create(WarpPadGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<PistonGenGUIMenu>> PISTON_GEN_GUI = REGISTRY.register("piston_gen_gui", () -> IMenuTypeExtension.create(PistonGenGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<SteamChamberGUIMenu>> STEAM_CHAMBER_GUI = REGISTRY.register("steam_chamber_gui", () -> IMenuTypeExtension.create(SteamChamberGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ItemElevatorGuiMenu>> ITEM_ELEVATOR_GUI = REGISTRY.register("item_elevator_gui", () -> IMenuTypeExtension.create(ItemElevatorGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ItemElevatorGuiDownMenu>> ITEM_ELEVATOR_GUI_DOWN = REGISTRY.register("item_elevator_gui_down", () -> IMenuTypeExtension.create(ItemElevatorGuiDownMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CraftingFactoryGUIMenu>> CRAFTING_FACTORY_GUI = REGISTRY.register("crafting_factory_gui", () -> IMenuTypeExtension.create(CraftingFactoryGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<NodeMinerGUIMenu>> NODE_MINER_GUI = REGISTRY.register("node_miner_gui", () -> IMenuTypeExtension.create(NodeMinerGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<SteamEngineGUIMenu>> STEAM_ENGINE_GUI = REGISTRY.register("steam_engine_gui", () -> IMenuTypeExtension.create(SteamEngineGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<SingularityMatrixGUIMenu>> SINGULARITY_MATRIX_GUI = REGISTRY.register("singularity_matrix_gui", () -> IMenuTypeExtension.create(SingularityMatrixGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<DepotMenu>> DEPOT = REGISTRY.register("depot", () -> IMenuTypeExtension.create(DepotMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<DepotCliMenu>> DEPOT_CLI = REGISTRY.register("depot_cli", () -> IMenuTypeExtension.create(DepotCliMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<DepotCableConnectionMenu>> DEPOT_CABLE_CONNECTION = REGISTRY.register("depot_cable_connection", () -> IMenuTypeExtension.create(DepotCableConnectionMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CraftingProcessorMenu>> CRAFTING_PROCESSOR = REGISTRY.register("crafting_processor", () -> IMenuTypeExtension.create(CraftingProcessorMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<WasteOutputGuiMenu>> WASTE_OUTPUT_GUI = REGISTRY.register("waste_output_gui", () -> IMenuTypeExtension.create(WasteOutputGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<NodeExtractorGUIMenu>> NODE_EXTRACTOR_GUI = REGISTRY.register("node_extractor_gui", () -> IMenuTypeExtension.create(NodeExtractorGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<FluidPackagerGUIMenu>> FLUID_PACKAGER_GUI = REGISTRY.register("fluid_packager_gui", () -> IMenuTypeExtension.create(FluidPackagerGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<SmartSplitterGUIMenu>> SMART_SPLITTER_GUI = REGISTRY.register("smart_splitter_gui", () -> IMenuTypeExtension.create(SmartSplitterGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ComputationClusterGUIMenu>> COMPUTATION_CLUSTER_GUI = REGISTRY.register("computation_cluster_gui", () -> IMenuTypeExtension.create(ComputationClusterGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<AcceleratorGuiMenu>> ACCELERATOR_GUI = REGISTRY.register("accelerator_gui", () -> IMenuTypeExtension.create(AcceleratorGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<QuarryGUIMenu>> QUARRY_GUI = REGISTRY.register("quarry_gui", () -> IMenuTypeExtension.create(QuarryGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<HyperLaserQuarryMenu>> HYPER_LASER_QUARRY = REGISTRY.register("hyper_laser_quarry", () -> IMenuTypeExtension.create(HyperLaserQuarryMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ItemChargerGuiMenu>> ITEM_CHARGER_GUI = REGISTRY.register("item_charger_gui", () -> IMenuTypeExtension.create(ItemChargerGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<AOEChargerGuiMenu>> AOE_CHARGER_GUI = REGISTRY.register("aoe_charger_gui", () -> IMenuTypeExtension.create(AOEChargerGuiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<NeutronFluxChamberHatchMenu>> NEUTRON_FLUX_CHAMBER_HATCH = REGISTRY.register("neutron_flux_chamber_hatch", () -> IMenuTypeExtension.create(NeutronFluxChamberHatchMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<BlueprintGUIMenu>> BLUEPRINT_GUI = REGISTRY.register("blueprint_gui", () -> IMenuTypeExtension.create(BlueprintGUIMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<MultiblockGuiPage6Menu>> MULTIBLOCK_GUI_PAGE_6 = REGISTRY.register("multiblock_gui_page_6", () -> IMenuTypeExtension.create(MultiblockGuiPage6Menu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<net.crystalnexus.world.inventory.ZeroPointMenu>> ZERO_POINT = REGISTRY.register("zero_point", () -> IMenuTypeExtension.create(net.crystalnexus.world.inventory.ZeroPointMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<GravitationalArrayMenu>> GRAVITATIONAL_ARRAY = REGISTRY.register("gravitational_array", () -> IMenuTypeExtension.create(GravitationalArrayMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CometForgeMenu>> COMET_FORGE = REGISTRY.register("comet_forge", () -> IMenuTypeExtension.create(CometForgeMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<net.crystalnexus.world.inventory.HeavenshatterMenu>> HEAVENSHATTER = REGISTRY.register("heavenshatter", () -> IMenuTypeExtension.create(net.crystalnexus.world.inventory.HeavenshatterMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<SolarSimulatorMenu>> SOLAR_SIMULATOR = REGISTRY.register("solar_simulator", () -> IMenuTypeExtension.create(SolarSimulatorMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<SolarEngineMenu>> SOLAR_ENGINE = REGISTRY.register("solar_engine", () -> IMenuTypeExtension.create(SolarEngineMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<PlasmaGeneratorMenu>> PLASMA_GENERATOR = REGISTRY.register("plasma_generator", () -> IMenuTypeExtension.create(PlasmaGeneratorMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<net.crystalnexus.world.inventory.IndustrialPlantMenu>> INDUSTRIAL_PLANT = REGISTRY.register("industrial_plant", () -> IMenuTypeExtension.create(net.crystalnexus.world.inventory.IndustrialPlantMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<GasolineGeneratorMenu>> DIESEL_GENERATOR = REGISTRY.register("diesel_generator", () -> IMenuTypeExtension.create(GasolineGeneratorMenu::new));

	public static final DeferredHolder<MenuType<?>, MenuType<net.crystalnexus.world.inventory.ConveyorFilterMenu>> CONVEYOR_FILTER = REGISTRY.register("conveyor_filter", () -> IMenuTypeExtension.create(net.crystalnexus.world.inventory.ConveyorFilterMenu::new));

	public interface MenuAccessor {
		Map<String, Object> getMenuState();

		Map<Integer, Slot> getSlots();

		default void sendMenuStateUpdate(Player player, int elementType, String name, Object elementState, boolean needClientUpdate) {
			getMenuState().put(elementType + ":" + name, elementState);
			if (player instanceof ServerPlayer serverPlayer) {
				PacketDistributor.sendToPlayer(serverPlayer, new MenuStateUpdateMessage(elementType, name, elementState));
			} else if (player.level().isClientSide) {
				if (Minecraft.getInstance().screen instanceof CrystalnexusModScreens.ScreenAccessor accessor && needClientUpdate)
					accessor.updateMenuState(elementType, name, elementState);
				PacketDistributor.sendToServer(new MenuStateUpdateMessage(elementType, name, elementState));
			}
		}

		default <T> T getMenuState(int elementType, String name, T defaultValue) {
			try {
				return (T) getMenuState().getOrDefault(elementType + ":" + name, defaultValue);
			} catch (ClassCastException e) {
				return defaultValue;
			}
		}
	}
}
