/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.crystalnexus.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.core.registries.BuiltInRegistries;

import net.crystalnexus.block.entity.ZeroPointBlockEntity;
import net.crystalnexus.block.entity.PlasmaBlockEntity;
import net.crystalnexus.block.entity.ChlorophyteSolarPanelBlockEntity;
import net.crystalnexus.block.entity.ArcFurnaceBlockEntity;
import net.crystalnexus.block.entity.OxygenCollectorBlockEntity;
import net.crystalnexus.block.entity.WarpPadBlockEntity;
import net.crystalnexus.block.entity.UltimaSmelterBlockEntity;
import net.crystalnexus.block.entity.TurbineBlockEntity;
import net.crystalnexus.block.entity.TesseractOutputBlockEntity;
import net.crystalnexus.block.entity.TesseractBlockEntity;
import net.crystalnexus.block.entity.TankBlockEntity;
import net.crystalnexus.block.entity.CrystalTankBlockEntity;
import net.crystalnexus.block.entity.TemporalExploiterBlockEntity;
import net.crystalnexus.block.entity.SteamEngineUpgradeBlockEntity;
import net.crystalnexus.block.entity.SteamEngineBlockEntity;
import net.crystalnexus.block.entity.SteamCollectorBlockEntity;
import net.crystalnexus.block.entity.SteamChamberBlockEntity;
import net.crystalnexus.block.entity.SmokeEmitterBlockEntity;
import net.crystalnexus.block.entity.SmartSplitterBlockEntity;
import net.crystalnexus.block.entity.SingularityMatrixBlockEntity;
import net.crystalnexus.block.entity.SingularityCompressorBlockEntity;
import net.crystalnexus.block.entity.ReactorWasteOutputBlockEntity;
import net.crystalnexus.block.entity.ReactorComputerBlockEntity;
import net.crystalnexus.block.entity.ReactorControlRodBlockEntity;
import net.crystalnexus.block.entity.ReactionChamberComputerBlockEntity;
import net.crystalnexus.block.entity.RadPlaceholderBlockEntity;
import net.crystalnexus.block.entity.QuarryBlockEntity;
import net.crystalnexus.block.entity.QuantumMinerBlockEntity;
import net.crystalnexus.block.entity.PistonGeneratorBlockEntity;
import net.crystalnexus.block.entity.PipeStraightBlockEntity;
import net.crystalnexus.block.entity.PipeJunctionBlockEntity;
import net.crystalnexus.block.entity.ParticleAcceleratorTubeBlockEntity;
import net.crystalnexus.block.entity.ParticleAcceleratorControllerBlockEntity;
import net.crystalnexus.block.entity.GravitationalArrayControllerBlockEntity;
import net.crystalnexus.block.entity.CometForgeControllerBlockEntity;
import net.crystalnexus.block.entity.SolarSimulatorControllerBlockEntity;
import net.crystalnexus.block.entity.SolarEngineControllerBlockEntity;
import net.crystalnexus.block.entity.PlasmaGeneratorControllerBlockEntity;
import net.crystalnexus.block.entity.GasolineGeneratorControllerBlockEntity;
import net.crystalnexus.block.entity.MultiblockItemOutputBlockEntity;
import net.crystalnexus.block.entity.MultiblockItemInputBlockEntity;
import net.crystalnexus.block.entity.MultiblockFluidOutputBlockEntity;
import net.crystalnexus.block.entity.OreProcessorBlockEntity;
import net.crystalnexus.block.entity.NodeMinerBlockEntity;
import net.crystalnexus.block.entity.NodeExtractorBlockEntity;
import net.crystalnexus.block.entity.MultiblockResearchStationBlockEntity;
import net.crystalnexus.block.entity.MatterTransmutationTableBlockEntity;
import net.crystalnexus.block.entity.MachineblockBlockEntity;
import net.crystalnexus.block.entity.MachineEnergyInputBlockEntity;
import net.crystalnexus.block.entity.MachineEnergyOutputBlockEntity;
import net.crystalnexus.block.entity.InfiniteEnergySourceBlockEntity;
import net.crystalnexus.block.entity.MachineFluidInputBlockEntity;
import net.crystalnexus.block.entity.MachineCoreBlockEntity;
import net.crystalnexus.block.entity.ItemElevatorDownBlockEntity;
import net.crystalnexus.block.entity.ItemElevatorBlockEntity;
import net.crystalnexus.block.entity.ItemCollectorBlockEntity;
import net.crystalnexus.block.entity.ItemChargerBlockEntity;
import net.crystalnexus.block.entity.IronSmelterBlockEntity;
import net.crystalnexus.block.entity.PartsAssemblerBlockEntity;
import net.crystalnexus.block.entity.InvertiumSmelterBlockEntity;
import net.crystalnexus.block.entity.InverterBlockEntity;
import net.crystalnexus.block.entity.InvertPistonGeneratorBlockEntity;
import net.crystalnexus.block.entity.FluidPackagerBlockEntity;
import net.crystalnexus.block.entity.FactoryOutputControllerBlockEntity;
import net.crystalnexus.block.entity.FactoryItemControllerBlockEntity;
import net.crystalnexus.block.entity.FactoryControllerBlockEntity;
import net.crystalnexus.block.entity.ExtractinatorBlockEntity;
import net.crystalnexus.block.entity.EnergyExtractorBlockEntity;
import net.crystalnexus.block.entity.EnergyCableMk2BlockEntity;
import net.crystalnexus.block.entity.HyperEnergyCableBlockEntity;
import net.crystalnexus.block.entity.ZeroCableBlockEntity;
import net.crystalnexus.block.entity.ElectromagnetBlockEntity;
import net.crystalnexus.block.entity.EEBatteryBlockEntity;
import net.crystalnexus.block.entity.DustSeparatorBlockEntity;
import net.crystalnexus.block.entity.DepotUploaderBlockEntity;
import net.crystalnexus.block.entity.DepotDownloaderBlockEntity;
import net.crystalnexus.block.entity.DepotControllerBlockEntity;
import net.crystalnexus.block.entity.DepotCliBlockEntity;
import net.crystalnexus.block.entity.DepotCableBlockEntity;
import net.crystalnexus.block.entity.CraftingUpgradeBlockEntity;
import net.crystalnexus.block.entity.CraftingCoreBlockEntity;
import net.crystalnexus.block.entity.CrystalSmelterBlockEntity;
import net.crystalnexus.block.entity.CrystalPurifierBlockEntity;
import net.crystalnexus.block.entity.CrystalGuideBlockEntity;
import net.crystalnexus.block.entity.CrystalCrusherBlockEntity;
import net.crystalnexus.block.entity.MasticatorBlockEntity;
import net.crystalnexus.block.entity.HemolyzerBlockEntity;
import net.crystalnexus.block.entity.HemochanterBlockEntity;
import net.crystalnexus.block.entity.CelestialGearForgeBlockEntity;
import net.crystalnexus.block.entity.CraftingFactoryBlockEntity;
import net.crystalnexus.block.entity.ConveyerBeltOutputBlockEntity;
import net.crystalnexus.block.entity.ConveyerBeltInputBlockEntity;
import net.crystalnexus.block.entity.ConveyerBeltBlockEntity;
import net.crystalnexus.block.entity.ProcessingModuleBlockEntity;
import net.crystalnexus.block.entity.ContainerBlockEntity;
import net.crystalnexus.block.entity.ComputationClusterBlockEntity;
import net.crystalnexus.block.entity.CircuitPressBlockEntity;
import net.crystalnexus.block.entity.ChlorophyteSmelterBlockEntity;
import net.crystalnexus.block.entity.ChlorophyteAcceleratorBlockEntity;
import net.crystalnexus.block.entity.ChemicalReactionChamberBlockEntity;
import net.crystalnexus.block.entity.FluidChemicalReactionChamberBlockEntity;
import net.crystalnexus.block.entity.MegaChemicalReactionChamberBlockEntity;
import net.crystalnexus.block.entity.CryogenicFlashFreezerBlockEntity;
import net.crystalnexus.block.entity.RefineryBlockEntity;
import net.crystalnexus.block.entity.BlueprintControllerBlockEntity;
import net.crystalnexus.block.entity.BlueprintBaseBlockEntity;
import net.crystalnexus.block.entity.BluTNTBlockEntity;
import net.crystalnexus.block.entity.BlockPlacerBlockEntity;
import net.crystalnexus.block.entity.BlackHoleTntBlockEntity;
import net.crystalnexus.block.entity.BiomaticSimulatorBlockEntity;
import net.crystalnexus.block.entity.BiomaticConstructorBlockEntity;
import net.crystalnexus.block.entity.BiomaticComposterBlockEntity;
import net.crystalnexus.block.entity.BatteryMonitorBlockEntity;
import net.crystalnexus.block.entity.BatteryBlockEntity;
import net.crystalnexus.block.entity.BasicEnergyCableBlockEntity;
import net.crystalnexus.block.entity.AOEChargerBlockEntity;
import net.crystalnexus.block.entity.NeutronFluxChamberHatchBlockEntity;
import net.crystalnexus.CrystalnexusMod;

@EventBusSubscriber
public class CrystalnexusModBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, CrystalnexusMod.MODID);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ASSEMBLY_LINE_CONTROLLER = register("assembly_line_controller", CrystalnexusModBlocks.ASSEMBLY_LINE_CONTROLLER, net.crystalnexus.block.entity.AssemblyLineControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CRYSTAL_PURIFIER = register("crystal_purifier", CrystalnexusModBlocks.CRYSTAL_PURIFIER, CrystalPurifierBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CRYSTAL_CRUSHER = registerMany("crystal_crusher", CrystalCrusherBlockEntity::new,
		CrystalnexusModBlocks.CRYSTAL_CRUSHER, CrystalnexusModBlocks.CHLOROPHYTE_CRUSHER,
		CrystalnexusModBlocks.INVERTIUM_CRUSHER, CrystalnexusModBlocks.HYPER_CRUSHER);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MASTICATOR = register("gene_splicer", CrystalnexusModBlocks.MASTICATOR, MasticatorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> HEMOLYZER = register("hemolyzer", CrystalnexusModBlocks.HEMOLYZER, HemolyzerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> HEMOCHANTER = register("hemochanter", CrystalnexusModBlocks.HEMOCHANTER, HemochanterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CELESTIAL_GEAR_FORGE = register("celestial_gear_forge", CrystalnexusModBlocks.CELESTIAL_GEAR_FORGE, CelestialGearForgeBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> DUST_SEPARATOR = registerMany("dust_separator", DustSeparatorBlockEntity::new,
		CrystalnexusModBlocks.DUST_SEPARATOR, CrystalnexusModBlocks.CHLOROPHYTE_DUST_SEPARATOR,
		CrystalnexusModBlocks.INVERTIUM_DUST_SEPARATOR, CrystalnexusModBlocks.HYPER_DUST_SEPARATOR);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CRYSTAL_GUIDE = register("crystal_guide", CrystalnexusModBlocks.CRYSTAL_GUIDE, CrystalGuideBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MAW = register("maw", CrystalnexusModBlocks.MAW, net.crystalnexus.block.entity.MawBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ITEM_COLLECTOR = register("item_collector", CrystalnexusModBlocks.ITEM_COLLECTOR, ItemCollectorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> EXTRACTINATOR = registerMany("extractinator", ExtractinatorBlockEntity::new,
		CrystalnexusModBlocks.EXTRACTINATOR, CrystalnexusModBlocks.TITANIUM_EXTRACTINATOR);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CHLOROPHYTE_ACCELERATOR = register("chlorophyte_accelerator", CrystalnexusModBlocks.CHLOROPHYTE_ACCELERATOR, ChlorophyteAcceleratorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> REACTOR_COMPUTER = register("reactor_computer", CrystalnexusModBlocks.REACTOR_COMPUTER, ReactorComputerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> REACTOR_CORE = register("reactor_core", CrystalnexusModBlocks.REACTOR_CORE, net.crystalnexus.block.entity.ReactorCoreBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> REACTOR_CONTROL_ROD = register("reactor_control_rod", CrystalnexusModBlocks.REACTOR_CONTROL_ROD, ReactorControlRodBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> IRON_SMELTER = register("iron_smelter", CrystalnexusModBlocks.IRON_SMELTER, IronSmelterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ARC_FURNACE = registerMany("arc_furnace", ArcFurnaceBlockEntity::new,
		CrystalnexusModBlocks.ARC_FURNACE, CrystalnexusModBlocks.AZURINE_BLAST_FURNACE);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> PARTS_ASSEMBLER = REGISTRY.register("parts_assembler", () -> BlockEntityType.Builder.of(PartsAssemblerBlockEntity::new, CrystalnexusModBlocks.PARTS_ASSEMBLER.get(), CrystalnexusModBlocks.AZURINE_LATHE.get(), CrystalnexusModBlocks.FERROSTEEL_LATHE.get(), CrystalnexusModBlocks.AZURINE_PRESS.get(), CrystalnexusModBlocks.FERROSTEEL_PRESS.get()).build(null));
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CRYSTAL_SMELTER = register("crystal_smelter", CrystalnexusModBlocks.CRYSTAL_SMELTER, CrystalSmelterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> INVERTIUM_SMELTER = register("invertium_smelter", CrystalnexusModBlocks.INVERTIUM_SMELTER, InvertiumSmelterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CHLOROPHYTE_SMELTER = register("chlorophyte_smelter", CrystalnexusModBlocks.CHLOROPHYTE_SMELTER, ChlorophyteSmelterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> TESSERACT = register("tesseract", CrystalnexusModBlocks.TESSERACT, TesseractBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> TESSERACT_OUTPUT = register("tesseract_output", CrystalnexusModBlocks.TESSERACT_OUTPUT, TesseractOutputBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CIRCUIT_PRESS = registerMany("circuit_press", CircuitPressBlockEntity::new,
			CrystalnexusModBlocks.CIRCUIT_PRESS, CrystalnexusModBlocks.TITANIUM_CARBIDE_CIRCUIT_PRESS);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> BLU_TNT = register("blu_tnt", CrystalnexusModBlocks.BLU_TNT, BluTNTBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> FACTORY_CONTROLLER = register("factory_controller", CrystalnexusModBlocks.FACTORY_CONTROLLER, FactoryControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> FACTORY_ITEM_CONTROLLER = register("factory_item_controller", CrystalnexusModBlocks.FACTORY_ITEM_CONTROLLER, FactoryItemControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> FACTORY_OUTPUT_CONTROLLER = register("factory_output_controller", CrystalnexusModBlocks.FACTORY_OUTPUT_CONTROLLER, FactoryOutputControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> INVERTER = register("inverter", CrystalnexusModBlocks.INVERTER, InverterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> REACTION_CHAMBER_COMPUTER = register("reaction_chamber_computer", CrystalnexusModBlocks.REACTION_CHAMBER_COMPUTER, ReactionChamberComputerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ULTIMA_SMELTER = register("ultima_smelter", CrystalnexusModBlocks.ULTIMA_SMELTER, UltimaSmelterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ENERGY_EXTRACTOR = register("energy_extractor", CrystalnexusModBlocks.ENERGY_EXTRACTOR, EnergyExtractorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CHLOROPHYTE_SOLAR_PANEL = register("chlorophyte_solar_panel", CrystalnexusModBlocks.CHLOROPHYTE_SOLAR_PANEL, ChlorophyteSolarPanelBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MATTER_TRANSMUTATION_TABLE = register("matter_transmutation_table", CrystalnexusModBlocks.MATTER_TRANSMUTATION_TABLE, MatterTransmutationTableBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> BLOCK_PLACER = register("block_placer", CrystalnexusModBlocks.BLOCK_PLACER, BlockPlacerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> SINGULARITY_COMPRESSOR = register("singularity_compressor", CrystalnexusModBlocks.SINGULARITY_COMPRESSOR, SingularityCompressorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ZERO_POINT = register("zero_point", CrystalnexusModBlocks.ZERO_POINT, ZeroPointBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CHEMICAL_REACTION_CHAMBER = register("chemical_reaction_chamber", CrystalnexusModBlocks.CHEMICAL_REACTION_CHAMBER, ChemicalReactionChamberBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> FLUID_CHEMICAL_REACTION_CHAMBER = registerMany("fluid_chemical_reaction_chamber", FluidChemicalReactionChamberBlockEntity::new, CrystalnexusModBlocks.FLUID_CHEMICAL_REACTION_CHAMBER, CrystalnexusModBlocks.ORE_WASHER);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MEGA_CHEMICAL_REACTION_CHAMBER = register("mega_chemical_reaction_chamber", CrystalnexusModBlocks.MEGA_CHEMICAL_REACTION_CHAMBER, MegaChemicalReactionChamberBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CRYOGENIC_FLASH_FREEZER = register("cryogenic_flash_freezer", CrystalnexusModBlocks.CRYOGENIC_FLASH_FREEZER_HATCH, CryogenicFlashFreezerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> REFINERY = registerMany("refinery", RefineryBlockEntity::new,
		CrystalnexusModBlocks.REFINERY, CrystalnexusModBlocks.CHLOROPHYTE_REFINERY,
		CrystalnexusModBlocks.INVERTIUM_REFINERY, CrystalnexusModBlocks.HYPER_REFINERY);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> TEMPORAL_EXPLOITER = register("temporal_exploiter", CrystalnexusModBlocks.TEMPORAL_EXPLOITER, TemporalExploiterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CONTAINER = register("container", CrystalnexusModBlocks.CONTAINER, ContainerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> QUANTUM_MINER = register("quantum_miner", CrystalnexusModBlocks.QUANTUM_MINER, QuantumMinerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> BATTERY = register("battery", CrystalnexusModBlocks.BATTERY, BatteryBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> EE_BATTERY = register("ee_battery", CrystalnexusModBlocks.EE_BATTERY, EEBatteryBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> TURBINE = register("turbine", CrystalnexusModBlocks.TURBINE, TurbineBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MACHINEBLOCK = register("machineblock", CrystalnexusModBlocks.MACHINEBLOCK, MachineblockBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ORE_PROCESSOR = register("ore_processor", CrystalnexusModBlocks.ORE_PROCESSOR, OreProcessorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MACHINE_CORE = register("machine_core", CrystalnexusModBlocks.MACHINE_CORE, MachineCoreBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MACHINE_ENERGY_INPUT = register("machine_energy_input", CrystalnexusModBlocks.MACHINE_ENERGY_INPUT, MachineEnergyInputBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MACHINE_ENERGY_OUTPUT = register("machine_energy_output", CrystalnexusModBlocks.MACHINE_ENERGY_OUTPUT, MachineEnergyOutputBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> INFINITE_ENERGY_SOURCE = register("infinite_energy_source", CrystalnexusModBlocks.INFINITE_ENERGY_SOURCE, InfiniteEnergySourceBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> INDUSTRIAL_TRANSFORMER = registerMany("industrial_transformer", net.crystalnexus.block.entity.IndustrialTransformerBlockEntity::new, CrystalnexusModBlocks.CRYSTAL_TRANSFORMER, CrystalnexusModBlocks.FERROSTEEL_TRANSFORMER, CrystalnexusModBlocks.OBSIDRAX_TRANSFORMER);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MACHINE_FLUID_INPUT = register("machine_fluid_input", CrystalnexusModBlocks.MACHINE_FLUID_INPUT, MachineFluidInputBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> BIOMATIC_COMPOSTER = register("biomatic_composter", CrystalnexusModBlocks.BIOMATIC_COMPOSTER, BiomaticComposterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> BIOMATIC_CONSTRUCTOR = register("biomatic_constructor", CrystalnexusModBlocks.BIOMATIC_CONSTRUCTOR, BiomaticConstructorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> BIOMATIC_SIMULATOR = register("biomatic_simulator", CrystalnexusModBlocks.BIOMATIC_SIMULATOR, BiomaticSimulatorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> BATTERY_MONITOR = register("battery_monitor", CrystalnexusModBlocks.BATTERY_MONITOR, BatteryMonitorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MULTIBLOCK_RESEARCH_STATION = register("multiblock_research_station", CrystalnexusModBlocks.MULTIBLOCK_RESEARCH_STATION, MultiblockResearchStationBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> WARP_PAD = register("warp_pad", CrystalnexusModBlocks.WARP_PAD, WarpPadBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> PISTON_GENERATOR = register("piston_generator", CrystalnexusModBlocks.PISTON_GENERATOR, PistonGeneratorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> INVERT_PISTON_GENERATOR = register("invert_piston_generator", CrystalnexusModBlocks.INVERT_PISTON_GENERATOR, InvertPistonGeneratorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> PIPE_STRAIGHT = registerMany("pipe_straight", PipeStraightBlockEntity::new,
		CrystalnexusModBlocks.PIPE_STRAIGHT, CrystalnexusModBlocks.COPPER_FLUID_PIPE, CrystalnexusModBlocks.FERROSTEEL_FLUID_PIPE);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> INDUSTRIAL_FLUID_PUMP = registerMany("industrial_fluid_pump", net.crystalnexus.block.entity.IndustrialFluidPumpBlockEntity::new, CrystalnexusModBlocks.AZURINE_FLUID_PUMP, CrystalnexusModBlocks.FERROSTEEL_FLUID_PUMP);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> PIPE_JUNCTION = register("pipe_junction", CrystalnexusModBlocks.PIPE_JUNCTION, PipeJunctionBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> STEAM_COLLECTOR = register("steam_collector", CrystalnexusModBlocks.STEAM_COLLECTOR, SteamCollectorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> STEAM_CHAMBER = register("steam_chamber", CrystalnexusModBlocks.STEAM_CHAMBER, SteamChamberBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CONVEYER_BELT = registerMany("conveyer_belt", ConveyerBeltBlockEntity::new,
		CrystalnexusModBlocks.CONVEYER_BELT, CrystalnexusModBlocks.TITANIUM_CONVEYER_BELT, CrystalnexusModBlocks.METEORITE_CONVEYER_BELT);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> PROCESSING_MODULE = registerMany("processing_module", ProcessingModuleBlockEntity::new,
		CrystalnexusModBlocks.FLUID_APPLICATOR, CrystalnexusModBlocks.AUTOMATED_ASSEMBLER, CrystalnexusModBlocks.PROCESSING_PRESS_MODULE, CrystalnexusModBlocks.PROCESSING_ENGRAVER_MODULE, CrystalnexusModBlocks.PROCESSING_DRILL_MODULE, CrystalnexusModBlocks.NANOFABRICATOR, CrystalnexusModBlocks.PROCESSING_WELDER_MODULE);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CONVEYER_BELT_INPUT = register("conveyer_belt_input", CrystalnexusModBlocks.CONVEYER_BELT_INPUT, ConveyerBeltInputBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CONVEYER_BELT_OUTPUT = register("conveyer_belt_output", CrystalnexusModBlocks.CONVEYER_BELT_OUTPUT, ConveyerBeltOutputBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ITEM_ELEVATOR = register("item_elevator", CrystalnexusModBlocks.ITEM_ELEVATOR, ItemElevatorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ITEM_ELEVATOR_DOWN = register("item_elevator_down", CrystalnexusModBlocks.ITEM_ELEVATOR_DOWN, ItemElevatorDownBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CRAFTING_FACTORY = registerMany("crafting_factory", CraftingFactoryBlockEntity::new,
			CrystalnexusModBlocks.CRAFTING_FACTORY, CrystalnexusModBlocks.CRYSTAL_CRAFTING_FACTORY, CrystalnexusModBlocks.TITANIUM_CRAFTING_FACTORY,
			CrystalnexusModBlocks.HYPER_CRAFTING_FACTORY);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> NODE_MINER = register("node_miner", CrystalnexusModBlocks.NODE_MINER, NodeMinerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> REGIONAL_DEPOSIT = registerMany("regional_deposit", net.crystalnexus.block.entity.RegionalDepositBlockEntity::new, CrystalnexusModBlocks.IRON_DEPOSIT, CrystalnexusModBlocks.COPPER_DEPOSIT, CrystalnexusModBlocks.AZURINE_DEPOSIT, CrystalnexusModBlocks.BLUTONIUM_DEPOSIT, CrystalnexusModBlocks.OIL_RESERVOIR);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> STEAM_ENGINE = register("steam_engine", CrystalnexusModBlocks.STEAM_ENGINE, SteamEngineBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> STEAM_ENGINE_UPGRADE = register("steam_engine_upgrade", CrystalnexusModBlocks.STEAM_ENGINE_UPGRADE, SteamEngineUpgradeBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> SINGULARITY_MATRIX = register("singularity_matrix", CrystalnexusModBlocks.SINGULARITY_MATRIX, SingularityMatrixBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> DEPOT_UPLOADER = register("depot_uploader", CrystalnexusModBlocks.DEPOT_UPLOADER, DepotUploaderBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> DEPOT_DOWNLOADER = register("depot_downloader", CrystalnexusModBlocks.DEPOT_DOWNLOADER, DepotDownloaderBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> DEPOT_CONTROLLER = register("depot_controller", CrystalnexusModBlocks.DEPOT_CONTROLLER, DepotControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> DEPOT_CLI = register("depot_cli", CrystalnexusModBlocks.DEPOT_CLI, DepotCliBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> DEPOT_CABLE = register("depot_cable", CrystalnexusModBlocks.DEPOT_CABLE, DepotCableBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CRAFTING_UPGRADE = register("crafting_upgrade", CrystalnexusModBlocks.CRAFTING_UPGRADE, CraftingUpgradeBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CRAFTING_CORE = register("crafting_core", CrystalnexusModBlocks.CRAFTING_CORE, CraftingCoreBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> SHIELDED_WASTE_DRUM = register("shielded_waste_drum", CrystalnexusModBlocks.SHIELDED_WASTE_DRUM, net.crystalnexus.block.entity.ShieldedWasteDrumBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> SHIELDED_FLUID_CASK = register("shielded_fluid_cask", CrystalnexusModBlocks.SHIELDED_FLUID_CASK, net.crystalnexus.block.entity.ShieldedFluidCaskBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> RADIATION_MONITOR = register("radiation_monitor", CrystalnexusModBlocks.RADIATION_MONITOR, net.crystalnexus.block.entity.RadiationMonitorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> FACTORY_MONITOR = register("factory_monitor", CrystalnexusModBlocks.FACTORY_MONITOR, net.crystalnexus.block.entity.FactoryMonitorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> REACTOR_SAFETY_CONTROLLER = register("reactor_safety_controller", CrystalnexusModBlocks.REACTOR_SAFETY_CONTROLLER, net.crystalnexus.block.entity.ReactorSafetyControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> REACTOR_WASTE_OUTPUT = register("reactor_waste_output", CrystalnexusModBlocks.REACTOR_WASTE_OUTPUT, ReactorWasteOutputBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ENERGY_CABLE_MK_2 = register("energy_cable_mk_2", CrystalnexusModBlocks.ENERGY_CABLE_MK_2, EnergyCableMk2BlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> BASIC_ENERGY_CABLE = register("basic_energy_cable", CrystalnexusModBlocks.BASIC_ENERGY_CABLE, BasicEnergyCableBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> HYPER_ENERGY_CABLE = register("hyper_energy_cable", CrystalnexusModBlocks.HYPER_ENERGY_CABLE, HyperEnergyCableBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ZERO_CABLE = register("zero_cable", CrystalnexusModBlocks.ZERO_CABLE, ZeroCableBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> NODE_EXTRACTOR = register("node_extractor", CrystalnexusModBlocks.NODE_EXTRACTOR, NodeExtractorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> OXYGEN_COLLECTOR = register("atmosphere_collector", CrystalnexusModBlocks.OXYGEN_COLLECTOR, OxygenCollectorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> TANK = register("tank", CrystalnexusModBlocks.TANK, TankBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> CRYSTAL_TANK = register("crystal_tank", CrystalnexusModBlocks.CRYSTAL_TANK, CrystalTankBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> DEV_FLUID_TANK = register("dev_fluid_tank", CrystalnexusModBlocks.DEV_FLUID_TANK, net.crystalnexus.block.entity.DevFluidTankBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> FLUID_PACKAGER = register("fluid_packager", CrystalnexusModBlocks.FLUID_PACKAGER, FluidPackagerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> SPLITTER = register("splitter", CrystalnexusModBlocks.SPLITTER, net.crystalnexus.block.entity.ItemRouterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MERGER = register("merger", CrystalnexusModBlocks.MERGER, net.crystalnexus.block.entity.ItemRouterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> SMART_SPLITTER = register("smart_splitter", CrystalnexusModBlocks.SMART_SPLITTER, SmartSplitterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> COMPUTATION_CLUSTER = register("computation_cluster", CrystalnexusModBlocks.COMPUTATION_CLUSTER, ComputationClusterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> PARTICLE_ACCELERATOR_TUBE = register("particle_accelerator_tube", CrystalnexusModBlocks.PARTICLE_ACCELERATOR_TUBE, ParticleAcceleratorTubeBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> PARTICLE_ACCELERATOR_CONTROLLER = register("particle_accelerator_controller", CrystalnexusModBlocks.PARTICLE_ACCELERATOR_CONTROLLER,
			ParticleAcceleratorControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ELECTROMAGNET = register("electromagnet", CrystalnexusModBlocks.ELECTROMAGNET, ElectromagnetBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> QUARRY = registerMany("quarry", QuarryBlockEntity::new,
		CrystalnexusModBlocks.QUARRY, CrystalnexusModBlocks.HYPER_LASER_QUARRY);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> RAD_PLACEHOLDER = register("rad_placeholder", CrystalnexusModBlocks.RAD_PLACEHOLDER, RadPlaceholderBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> ITEM_CHARGER = register("item_charger", CrystalnexusModBlocks.ITEM_CHARGER, ItemChargerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> AOE_CHARGER = register("aoe_charger", CrystalnexusModBlocks.AOE_CHARGER, AOEChargerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> NEUTRON_FLUX_CHAMBER_HATCH = register("neutron_flux_chamber_hatch", CrystalnexusModBlocks.NEUTRON_FLUX_CHAMBER_HATCH, NeutronFluxChamberHatchBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> SMOKE_EMITTER = register("smoke_emitter", CrystalnexusModBlocks.SMOKE_EMITTER, SmokeEmitterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> BLUEPRINT_BASE = register("blueprint_base", CrystalnexusModBlocks.BLUEPRINT_BASE, BlueprintBaseBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> BLUEPRINT_CONTROLLER = register("blueprint_controller", CrystalnexusModBlocks.BLUEPRINT_CONTROLLER, BlueprintControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> BLACK_HOLE_TNT = register("black_hole_tnt", CrystalnexusModBlocks.BLACK_HOLE_TNT, BlackHoleTntBlockEntity::new);

	
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> GRAVITATIONAL_ARRAY_CONTROLLER = register("gravitational_array_controller", CrystalnexusModBlocks.GRAVITATIONAL_ARRAY_CONTROLLER,
			GravitationalArrayControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> COMET_FORGE_CONTROLLER = register("comet_forge_controller", CrystalnexusModBlocks.COMET_FORGE_CONTROLLER,
			CometForgeControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> HEAVENSHATTER_BEAM_CONTROLLER = register("heavenshatter_beam_controller", CrystalnexusModBlocks.HEAVENSHATTER_BEAM_CONTROLLER,
			net.crystalnexus.block.entity.HeavenshatterBeamControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> SOLAR_SIMULATOR_CONTROLLER = register("solar_simulator_controller", CrystalnexusModBlocks.SOLAR_SIMULATOR_CONTROLLER,
			SolarSimulatorControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> SOLAR_ENGINE_CONTROLLER = register("solar_engine_controller", CrystalnexusModBlocks.SOLAR_ENGINE_CONTROLLER,
			SolarEngineControllerBlockEntity::new);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> PLASMA_BLOCK = register("plasma_block", CrystalnexusModBlocks.PLASMA_BLOCK,
        PlasmaBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> PLASMA_GENERATOR_CONTROLLER = register("plasma_generator_controller", CrystalnexusModBlocks.PLASMA_GENERATOR_CONTROLLER,
			PlasmaGeneratorControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> INDUSTRIAL_PLANT = registerMany("industrial_plant", net.crystalnexus.block.entity.IndustrialPlantBlockEntity::new,
		CrystalnexusModBlocks.DISTILLATION_TOWER, CrystalnexusModBlocks.INDUSTRIAL_BOILER, CrystalnexusModBlocks.HEAT_EXCHANGER, CrystalnexusModBlocks.INDUSTRIAL_TURBINE, CrystalnexusModBlocks.INDUSTRIAL_CENTRIFUGE);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> DIESEL_GENERATOR_CONTROLLER = register("diesel_generator_controller", CrystalnexusModBlocks.DIESEL_GENERATOR_CONTROLLER,
			GasolineGeneratorControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MULTIBLOCK_ITEM_OUTPUT = register("multiblock_item_output", CrystalnexusModBlocks.MULTIBLOCK_ITEM_OUTPUT,
			MultiblockItemOutputBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MULTIBLOCK_ITEM_INPUT = register("multiblock_item_input", CrystalnexusModBlocks.MULTIBLOCK_ITEM_INPUT,
		MultiblockItemInputBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> MULTIBLOCK_FLUID_OUTPUT = register("multiblock_fluid_output", CrystalnexusModBlocks.MULTIBLOCK_FLUID_OUTPUT,
		MultiblockFluidOutputBlockEntity::new);
	
	private static DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> register(String registryname, DeferredHolder<Block, Block> block, BlockEntityType.BlockEntitySupplier<?> supplier) {
		return REGISTRY.register(registryname, () -> BlockEntityType.Builder.of(supplier, block.get()).build(null));
	}

	@SafeVarargs
	private static DeferredHolder<BlockEntityType<?>, BlockEntityType<?>> registerMany(String registryname,
			BlockEntityType.BlockEntitySupplier<?> supplier, DeferredHolder<Block, Block>... blocks) {
		return REGISTRY.register(registryname, () -> BlockEntityType.Builder.of(supplier,
			java.util.Arrays.stream(blocks).map(DeferredHolder::get).toArray(Block[]::new)).build(null));
	}

	@SubscribeEvent
	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PROCESSING_MODULE.get(), (be, side) ->
            ((ProcessingModuleBlockEntity) be).hasFluidTank() ? ((ProcessingModuleBlockEntity) be).fluidTank() : null);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, PROCESSING_MODULE.get(), (be, side) -> ((ProcessingModuleBlockEntity) be).energy());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PROCESSING_MODULE.get(), (be, side) ->
			be instanceof ProcessingModuleBlockEntity module && module.hasMaterialSlot() ? new SidedInvWrapper(module, side) : null);
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, MASTICATOR.get(), (blockEntity, side) -> ((MasticatorBlockEntity) blockEntity).getAutomationFluidHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ASSEMBLY_LINE_CONTROLLER.get(), (be, side) -> ((net.crystalnexus.block.entity.AssemblyLineControllerBlockEntity) be).ports);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ASSEMBLY_LINE_CONTROLLER.get(), (be, side) -> ((net.crystalnexus.block.entity.AssemblyLineControllerBlockEntity) be).energy);
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRYSTAL_PURIFIER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 3, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CRYSTAL_PURIFIER.get(), (blockEntity, side) -> ((CrystalPurifierBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRYSTAL_CRUSHER.get(), (blockEntity, side) -> new net.crystalnexus.assembly.AssemblyLineItemHandler(blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CRYSTAL_CRUSHER.get(), (blockEntity, side) -> ((CrystalCrusherBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MASTICATOR.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 4, 5));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HEMOLYZER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 1, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HEMOLYZER.get(), (blockEntity, side) -> ((HemolyzerBlockEntity) blockEntity).getAutomationFluidHandler());
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HEMOLYZER.get(), (blockEntity, side) -> ((HemolyzerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HEMOCHANTER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CELESTIAL_GEAR_FORGE.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 10, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HEMOCHANTER.get(), (blockEntity, side) -> ((HemochanterBlockEntity) blockEntity).getAutomationFluidHandler());
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HEMOCHANTER.get(), (blockEntity, side) -> ((HemochanterBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DUST_SEPARATOR.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, 4));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, DUST_SEPARATOR.get(), (blockEntity, side) -> ((DustSeparatorBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRYSTAL_GUIDE.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MAW.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ITEM_COLLECTOR.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 1, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EXTRACTINATOR.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 7, 8));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, EXTRACTINATOR.get(), (blockEntity, side) -> ((ExtractinatorBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CHLOROPHYTE_ACCELERATOR.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CHLOROPHYTE_ACCELERATOR.get(), (blockEntity, side) -> ((ChlorophyteAcceleratorBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, REACTOR_COMPUTER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 1, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, REACTOR_CORE.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, REACTOR_COMPUTER.get(), (blockEntity, side) -> ((ReactorComputerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, REACTOR_COMPUTER.get(), (blockEntity, side) -> ((ReactorComputerBlockEntity) blockEntity).getAutomationFluidHandler());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, IRON_SMELTER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, 3));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, IRON_SMELTER.get(), (blockEntity, side) -> ((IronSmelterBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ARC_FURNACE.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 3, 4));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ARC_FURNACE.get(), (blockEntity, side) -> ((ArcFurnaceBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PARTS_ASSEMBLER.get(), (blockEntity, side) -> new net.crystalnexus.assembly.AssemblyLineItemHandler(blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, PARTS_ASSEMBLER.get(), (blockEntity, side) -> ((PartsAssemblerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRYSTAL_SMELTER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, 3));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CRYSTAL_SMELTER.get(), (blockEntity, side) -> ((CrystalSmelterBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, INVERTIUM_SMELTER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, 3));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, INVERTIUM_SMELTER.get(), (blockEntity, side) -> ((InvertiumSmelterBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CHLOROPHYTE_SMELTER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, 3));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CHLOROPHYTE_SMELTER.get(), (blockEntity, side) -> ((ChlorophyteSmelterBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TESSERACT.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TESSERACT.get(), (blockEntity, side) -> ((TesseractBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TESSERACT_OUTPUT.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TESSERACT_OUTPUT.get(), (blockEntity, side) -> ((TesseractOutputBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CIRCUIT_PRESS.get(), (blockEntity, side) -> new net.crystalnexus.assembly.AssemblyLineItemHandler(blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CIRCUIT_PRESS.get(), (blockEntity, side) -> ((CircuitPressBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CIRCUIT_PRESS.get(), (blockEntity, side) ->
			((CircuitPressBlockEntity) blockEntity).getAutomationFluidHandler());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BLU_TNT.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FACTORY_CONTROLLER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, FACTORY_CONTROLLER.get(), (blockEntity, side) -> ((FactoryControllerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FACTORY_ITEM_CONTROLLER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, FACTORY_ITEM_CONTROLLER.get(), (blockEntity, side) -> ((FactoryItemControllerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FACTORY_OUTPUT_CONTROLLER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, FACTORY_OUTPUT_CONTROLLER.get(), (blockEntity, side) -> ((FactoryOutputControllerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, INVERTER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, INVERTER.get(), (blockEntity, side) -> ((InverterBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, REACTION_CHAMBER_COMPUTER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 1, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, REACTION_CHAMBER_COMPUTER.get(), (blockEntity, side) -> ((ReactionChamberComputerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ULTIMA_SMELTER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ULTIMA_SMELTER.get(), (blockEntity, side) -> ((UltimaSmelterBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ENERGY_EXTRACTOR.get(), (blockEntity, side) -> ((EnergyExtractorBlockEntity) blockEntity).automationItems(side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ENERGY_EXTRACTOR.get(), (blockEntity, side) -> ((EnergyExtractorBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CHLOROPHYTE_SOLAR_PANEL.get(), (blockEntity, side) -> ((ChlorophyteSolarPanelBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MATTER_TRANSMUTATION_TABLE.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 9, 10));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, MATTER_TRANSMUTATION_TABLE.get(), (blockEntity, side) -> ((MatterTransmutationTableBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BLOCK_PLACER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, BLOCK_PLACER.get(), (blockEntity, side) -> ((BlockPlacerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SINGULARITY_COMPRESSOR.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, SINGULARITY_COMPRESSOR.get(), (blockEntity, side) -> ((SingularityCompressorBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ZERO_POINT.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ZERO_POINT.get(), (blockEntity, side) -> ((ZeroPointBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CHEMICAL_REACTION_CHAMBER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 4, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CHEMICAL_REACTION_CHAMBER.get(), (blockEntity, side) -> ((ChemicalReactionChamberBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FLUID_CHEMICAL_REACTION_CHAMBER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 3, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, FLUID_CHEMICAL_REACTION_CHAMBER.get(), (blockEntity, side) -> ((FluidChemicalReactionChamberBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLUID_CHEMICAL_REACTION_CHAMBER.get(), (blockEntity, side) -> ((FluidChemicalReactionChamberBlockEntity) blockEntity).getFluidHandler());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MEGA_CHEMICAL_REACTION_CHAMBER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 3, 4));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, MEGA_CHEMICAL_REACTION_CHAMBER.get(), (blockEntity, side) -> ((MegaChemicalReactionChamberBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, MEGA_CHEMICAL_REACTION_CHAMBER.get(), (blockEntity, side) -> ((MegaChemicalReactionChamberBlockEntity) blockEntity).getFluidHandler());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRYOGENIC_FLASH_FREEZER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, 3));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CRYOGENIC_FLASH_FREEZER.get(), (blockEntity, side) -> ((CryogenicFlashFreezerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CRYOGENIC_FLASH_FREEZER.get(), (blockEntity, side) -> ((CryogenicFlashFreezerBlockEntity) blockEntity).getFluidHandler());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NEUTRON_FLUX_CHAMBER_HATCH.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, NEUTRON_FLUX_CHAMBER_HATCH.get(), (blockEntity, side) -> ((NeutronFluxChamberHatchBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, REFINERY.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, 3));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, REFINERY.get(), (blockEntity, side) -> ((RefineryBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, REFINERY.get(), (blockEntity, side) -> ((RefineryBlockEntity) blockEntity).getFluidHandler());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TEMPORAL_EXPLOITER.get(), (blockEntity, side) ->
			side != null && side == blockEntity.getBlockState().getValue(net.crystalnexus.block.TemporalExploiterBlock.FACING).getOpposite()
				? ((TemporalExploiterBlockEntity) blockEntity).getFluidInput() : null);
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CONTAINER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, QUANTUM_MINER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 9, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, QUANTUM_MINER.get(), (blockEntity, side) -> ((QuantumMinerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BATTERY.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, BATTERY.get(), (blockEntity, side) -> ((BatteryBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EE_BATTERY.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, EE_BATTERY.get(), (blockEntity, side) -> ((EEBatteryBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TURBINE.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 0, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TURBINE.get(), (blockEntity, side) -> ((TurbineBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MACHINEBLOCK.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ORE_PROCESSOR.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 0, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ORE_PROCESSOR.get(), (blockEntity, side) -> ((OreProcessorBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MACHINE_CORE.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MACHINE_ENERGY_INPUT.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, MACHINE_ENERGY_INPUT.get(), (blockEntity, side) -> ((MachineEnergyInputBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, MACHINE_ENERGY_OUTPUT.get(), (blockEntity, side) -> ((MachineEnergyOutputBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, INFINITE_ENERGY_SOURCE.get(), (blockEntity, side) -> ((InfiniteEnergySourceBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, INDUSTRIAL_TRANSFORMER.get(), (blockEntity, side) -> ((net.crystalnexus.block.entity.IndustrialTransformerBlockEntity) blockEntity).energy(side));
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, MACHINE_FLUID_INPUT.get(), (blockEntity, side) -> ((MachineFluidInputBlockEntity) blockEntity).getFluidInput());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BIOMATIC_COMPOSTER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, BIOMATIC_COMPOSTER.get(), (blockEntity, side) -> ((BiomaticComposterBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BIOMATIC_CONSTRUCTOR.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, BIOMATIC_CONSTRUCTOR.get(), (blockEntity, side) -> ((BiomaticConstructorBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BIOMATIC_SIMULATOR.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, 3));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, BIOMATIC_SIMULATOR.get(), (blockEntity, side) -> ((BiomaticSimulatorBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BATTERY_MONITOR.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MULTIBLOCK_RESEARCH_STATION.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, WARP_PAD.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, WARP_PAD.get(), (blockEntity, side) -> ((WarpPadBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PISTON_GENERATOR.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, PISTON_GENERATOR.get(), (blockEntity, side) -> ((PistonGeneratorBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PISTON_GENERATOR.get(), (blockEntity, side) -> ((PistonGeneratorBlockEntity) blockEntity).getAutomationFluidHandler());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, INVERT_PISTON_GENERATOR.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, INVERT_PISTON_GENERATOR.get(), (blockEntity, side) -> ((InvertPistonGeneratorBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, INVERT_PISTON_GENERATOR.get(), (blockEntity, side) -> ((InvertPistonGeneratorBlockEntity) blockEntity).getAutomationFluidHandler());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PIPE_STRAIGHT.get(), (blockEntity, side) -> ((PipeStraightBlockEntity) blockEntity).getFluidHandler(side));
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SHIELDED_FLUID_CASK.get(), (blockEntity, side) -> ((net.crystalnexus.block.entity.ShieldedFluidCaskBlockEntity) blockEntity).tank());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, REACTOR_SAFETY_CONTROLLER.get(), (blockEntity, side) -> ((net.crystalnexus.block.entity.ReactorSafetyControllerBlockEntity) blockEntity).fluid());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, INDUSTRIAL_FLUID_PUMP.get(), (blockEntity, side) -> ((net.crystalnexus.block.entity.IndustrialFluidPumpBlockEntity) blockEntity).fluid(side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, INDUSTRIAL_FLUID_PUMP.get(), (blockEntity, side) -> ((net.crystalnexus.block.entity.IndustrialFluidPumpBlockEntity) blockEntity).energy());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PIPE_JUNCTION.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PIPE_JUNCTION.get(), (blockEntity, side) -> ((PipeJunctionBlockEntity) blockEntity).getFluidTank());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STEAM_COLLECTOR.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STEAM_COLLECTOR.get(), (blockEntity, side) -> ((SteamCollectorBlockEntity) blockEntity).getAutomationFluidHandler());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STEAM_CHAMBER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 3, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CONVEYER_BELT.get(), (blockEntity, side) -> ((net.crystalnexus.block.entity.ConveyerBeltBaseBlockEntity) blockEntity).itemHandler(side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CONVEYER_BELT_INPUT.get(), (blockEntity, side) -> ((net.crystalnexus.block.entity.ConveyerBeltBaseBlockEntity) blockEntity).itemHandler(side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CONVEYER_BELT_OUTPUT.get(), (blockEntity, side) -> ((net.crystalnexus.block.entity.ConveyerBeltBaseBlockEntity) blockEntity).itemHandler(side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ITEM_ELEVATOR.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ITEM_ELEVATOR_DOWN.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRAFTING_FACTORY.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 11, 11));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CRAFTING_FACTORY.get(), (blockEntity, side) -> ((CraftingFactoryBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NODE_MINER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 3, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, NODE_MINER.get(), (blockEntity, side) -> ((NodeMinerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STEAM_ENGINE.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 0, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, STEAM_ENGINE.get(), (blockEntity, side) -> ((SteamEngineBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STEAM_ENGINE.get(), (blockEntity, side) -> ((SteamEngineBlockEntity) blockEntity).getAutomationFluidHandler());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STEAM_ENGINE_UPGRADE.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, STEAM_ENGINE_UPGRADE.get(), (blockEntity, side) -> ((SteamEngineUpgradeBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STEAM_ENGINE_UPGRADE.get(), (blockEntity, side) -> ((SteamEngineUpgradeBlockEntity) blockEntity).getAutomationFluidHandler());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SINGULARITY_MATRIX.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DEPOT_UPLOADER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DEPOT_DOWNLOADER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, DEPOT_CONTROLLER.get(), (blockEntity, side) -> ((DepotControllerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SHIELDED_WASTE_DRUM.get(), (blockEntity, side) -> new net.neoforged.neoforge.items.wrapper.InvWrapper((net.minecraft.world.Container) blockEntity));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, REACTOR_WASTE_OUTPUT.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ENERGY_CABLE_MK_2.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ENERGY_CABLE_MK_2.get(), (blockEntity, side) -> ((EnergyCableMk2BlockEntity) blockEntity).getEnergyStorage(side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BASIC_ENERGY_CABLE.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, BASIC_ENERGY_CABLE.get(), (blockEntity, side) -> ((BasicEnergyCableBlockEntity) blockEntity).getEnergyStorage(side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HYPER_ENERGY_CABLE.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HYPER_ENERGY_CABLE.get(), (blockEntity, side) -> ((HyperEnergyCableBlockEntity) blockEntity).getEnergyStorage(side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ZERO_CABLE.get(), (blockEntity, side) -> ((ZeroCableBlockEntity) blockEntity).getEnergyStorage(side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NODE_EXTRACTOR.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 0, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, NODE_EXTRACTOR.get(), (blockEntity, side) -> ((NodeExtractorBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, NODE_EXTRACTOR.get(), (blockEntity, side) -> ((NodeExtractorBlockEntity) blockEntity).getAutomationFluidHandler(side));
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, NODE_MINER.get(), (blockEntity, side) -> ((NodeMinerBlockEntity) blockEntity).drilling().handler(null, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, OXYGEN_COLLECTOR.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, OXYGEN_COLLECTOR.get(), (blockEntity, side) -> ((OxygenCollectorBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, OXYGEN_COLLECTOR.get(), (blockEntity, side) -> ((OxygenCollectorBlockEntity) blockEntity).getAutomationFluidHandler());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TANK.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TANK.get(), (blockEntity, side) -> ((TankBlockEntity) blockEntity).getFluidTank());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRYSTAL_TANK.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CRYSTAL_TANK.get(), (blockEntity, side) -> ((CrystalTankBlockEntity) blockEntity).getFluidTank());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, DEV_FLUID_TANK.get(), (blockEntity, side) -> ((net.crystalnexus.block.entity.DevFluidTankBlockEntity) blockEntity).tank());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FLUID_PACKAGER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, FLUID_PACKAGER.get(), (blockEntity, side) -> ((FluidPackagerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLUID_PACKAGER.get(), (blockEntity, side) -> ((FluidPackagerBlockEntity) blockEntity).getAutomationFluidHandler());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SPLITTER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MERGER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SMART_SPLITTER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMPUTATION_CLUSTER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, COMPUTATION_CLUSTER.get(), (blockEntity, side) -> ((ComputationClusterBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PARTICLE_ACCELERATOR_TUBE.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PARTICLE_ACCELERATOR_CONTROLLER.get(), (blockEntity, side) -> ((ParticleAcceleratorControllerBlockEntity) blockEntity).automationItems());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PARTICLE_ACCELERATOR_CONTROLLER.get(), (blockEntity, side) -> ((ParticleAcceleratorControllerBlockEntity) blockEntity).automationFluids(side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ELECTROMAGNET.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ELECTROMAGNET.get(), (blockEntity, side) -> ((ElectromagnetBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, QUARRY.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 9, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, QUARRY.get(), (blockEntity, side) -> ((QuarryBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RAD_PLACEHOLDER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ITEM_CHARGER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 2, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ITEM_CHARGER.get(), (blockEntity, side) -> ((ItemChargerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, AOE_CHARGER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 0, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, AOE_CHARGER.get(), (blockEntity, side) -> ((AOEChargerBlockEntity) blockEntity).getEnergyStorage());
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SMOKE_EMITTER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BLUEPRINT_BASE.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BLUEPRINT_CONTROLLER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BLACK_HOLE_TNT.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, GRAVITATIONAL_ARRAY_CONTROLLER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 5, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COMET_FORGE_CONTROLLER.get(), (blockEntity, side) -> new net.crystalnexus.world.inventory.MachineUpgradeItemHandler((WorldlyContainer) blockEntity, side, 5, Integer.MAX_VALUE));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SOLAR_SIMULATOR_CONTROLLER.get(), (blockEntity, side) ->
			new net.crystalnexus.block.entity.SolarSimulatorItemHandler((net.crystalnexus.block.entity.SolarSimulatorControllerBlockEntity) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SOLAR_ENGINE_CONTROLLER.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MULTIBLOCK_ITEM_OUTPUT.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MULTIBLOCK_ITEM_INPUT.get(), (blockEntity, side) -> new SidedInvWrapper((WorldlyContainer) blockEntity, side));
		event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, INDUSTRIAL_PLANT.get(), (blockEntity, side) -> {
            var plant = (net.crystalnexus.block.entity.IndustrialPlantBlockEntity) blockEntity;
            return plant.kind().itemOutputs() == 0 ? null : plant.products();
        });
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, INDUSTRIAL_PLANT.get(), (blockEntity, side) -> ((net.crystalnexus.block.entity.IndustrialPlantBlockEntity) blockEntity).fluidHandler(side));
		event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, INDUSTRIAL_PLANT.get(), (blockEntity, side) -> ((net.crystalnexus.block.entity.IndustrialPlantBlockEntity) blockEntity).energyHandler());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, MULTIBLOCK_FLUID_OUTPUT.get(), (blockEntity, side) -> ((MultiblockFluidOutputBlockEntity) blockEntity).getFluidOutput());
		event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, NEUTRON_FLUX_CHAMBER_HATCH.get(), (blockEntity, side) -> ((NeutronFluxChamberHatchBlockEntity) blockEntity).getAutomationFluidHandler());
	}
}
