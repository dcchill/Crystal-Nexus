package net.crystalnexus.guide;

import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.processing.MachineTier;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

import static net.crystalnexus.processing.MachineTier.*;

/** Projects grouped by when they're useful, including builds that need parts from more than one tier. */
public enum GuideMachine {
    STEAM_CHAMBER(IRON, CrystalnexusModItems.STEAM_CHAMBER),
    STEAM_COLLECTOR(IRON, CrystalnexusModItems.STEAM_COLLECTOR),
    STEAM_ENGINE(IRON, CrystalnexusModItems.STEAM_ENGINE),
    CRYSTAL_PURIFIER(IRON, CrystalnexusModItems.CRYSTAL_PURIFIER, CrystalnexusModItems.CRYSTALIZED_ALLOY),
    IRON_SMELTER(IRON, CrystalnexusModItems.IRON_SMELTER, Items.IRON_INGOT),
    CONVEYER_BELT(IRON, CrystalnexusModItems.CONVEYER_BELT),
    SPLITTER(IRON, CrystalnexusModItems.SPLITTER),
    FLUID_PACKAGER(IRON, CrystalnexusModItems.FLUID_PACKAGER, CrystalnexusModItems.OIL_FUEL_CELL),

    CRYSTAL_CRUSHER(CRYSTAL, CrystalnexusModItems.CRYSTAL_CRUSHER, CrystalnexusModItems.CHLOROPHYTE_DUST),
    DUST_SEPARATOR(CRYSTAL, CrystalnexusModItems.DUST_SEPARATOR, CrystalnexusModItems.CHLOROPHYTE_NUGGET),
    PARTS_ASSEMBLER(CRYSTAL, CrystalnexusModItems.PARTS_ASSEMBLER, CrystalnexusModItems.IRON_MACHINE_BOLT),
    CRYSTAL_SMELTER(CRYSTAL, CrystalnexusModItems.CRYSTAL_SMELTER, CrystalnexusModItems.CHLOROPHYTE_INGOT),
    CHEMICAL_REACTION_CHAMBER(CRYSTAL, CrystalnexusModItems.CHEMICAL_REACTION_CHAMBER, CrystalnexusModItems.SILICON),
    ORE_WASHER(CRYSTAL, CrystalnexusModItems.ORE_WASHER, CrystalnexusModItems.IRON_DUST),
    REFINERY(CRYSTAL, CrystalnexusModItems.REFINERY, CrystalnexusModItems.COPPER_DUST),
    NODE_MINER(CRYSTAL, CrystalnexusModItems.NODE_MINER, Items.RAW_IRON),
    NODE_EXTRACTOR(CRYSTAL, CrystalnexusModItems.NODE_EXTRACTOR),
    PISTON_GENERATOR(CRYSTAL, CrystalnexusModItems.PISTON_GENERATOR),
    CRYSTAL_CRAFTING_FACTORY(CRYSTAL, CrystalnexusModItems.CRYSTAL_CRAFTING_FACTORY),
    CRYSTAL_TRANSFORMER(CRYSTAL, CrystalnexusModItems.CRYSTAL_TRANSFORMER),
    OXYGEN_COLLECTOR(CRYSTAL, CrystalnexusModItems.OXYGEN_COLLECTOR),
    EXTRACTINATOR(CRYSTAL, CrystalnexusModItems.EXTRACTINATOR, Items.IRON_NUGGET),
    ITEM_CHARGER(CRYSTAL, CrystalnexusModItems.ITEM_CHARGER),
    BATTERY(CRYSTAL, CrystalnexusModItems.BATTERY),
    CRAFTING_FACTORY(CRYSTAL, CrystalnexusModItems.CRAFTING_FACTORY),

    CIRCUIT_PRESS(CHLOROPHYTE, CrystalnexusModItems.CIRCUIT_PRESS, CrystalnexusModItems.BLANK_CHIP),
    COMPUTATION_CLUSTER(CHLOROPHYTE, CrystalnexusModItems.COMPUTATION_CLUSTER, CrystalnexusModItems.SSD),
    CHLOROPHYTE_SOLAR_PANEL(CHLOROPHYTE, CrystalnexusModItems.CHLOROPHYTE_SOLAR_PANEL),
    CHLOROPHYTE_CRUSHER(CHLOROPHYTE, CrystalnexusModItems.CHLOROPHYTE_CRUSHER, CrystalnexusModItems.IRON_DUST),
    CHLOROPHYTE_DUST_SEPARATOR(CHLOROPHYTE, CrystalnexusModItems.CHLOROPHYTE_DUST_SEPARATOR, CrystalnexusModItems.COPPER_NUGGET),
    CHLOROPHYTE_SMELTER(CHLOROPHYTE, CrystalnexusModItems.CHLOROPHYTE_SMELTER, Items.IRON_INGOT),
    CHLOROPHYTE_REFINERY(CHLOROPHYTE, CrystalnexusModItems.CHLOROPHYTE_REFINERY, CrystalnexusModItems.SYNTHETIC_RUBBER),
    BIOMATIC_COMPOSTER(CHLOROPHYTE, CrystalnexusModItems.BIOMATIC_COMPOSTER, CrystalnexusModItems.BIOMASS),
    BIOMATIC_CONSTRUCTOR(CHLOROPHYTE, CrystalnexusModItems.BIOMATIC_CONSTRUCTOR, Items.OAK_SAPLING),
    CHLOROPHYTE_ACCELERATOR(CHLOROPHYTE, CrystalnexusModItems.CHLOROPHYTE_ACCELERATOR),
    ITEM_COLLECTOR(CHLOROPHYTE, CrystalnexusModItems.ITEM_COLLECTOR),
    PROCESSING_PRESS_MODULE(CHLOROPHYTE, CrystalnexusModItems.PROCESSING_PRESS_MODULE),

    INVERTER(INVERTIUM, CrystalnexusModItems.INVERTER, CrystalnexusModItems.INVERTIUM_INGOT),
    FLUID_CHEMICAL_REACTION_CHAMBER(INVERTIUM, CrystalnexusModItems.FLUID_CHEMICAL_REACTION_CHAMBER, CrystalnexusModItems.TITANIUM_INGOT),
    MEGA_CHEMICAL_REACTION_CHAMBER(INVERTIUM, CrystalnexusModItems.MEGA_CHEMICAL_REACTION_CHAMBER, CrystalnexusModItems.PRINTED_CIRCUIT_BOARD),
    INVERTIUM_SMELTER(INVERTIUM, CrystalnexusModItems.INVERTIUM_SMELTER, CrystalnexusModItems.INVERTIUM_INGOT),
    INVERT_PISTON_GENERATOR(INVERTIUM, CrystalnexusModItems.INVERT_PISTON_GENERATOR),
    BIOMATIC_SIMULATOR(INVERTIUM, CrystalnexusModItems.BIOMATIC_SIMULATOR),
    AOE_CHARGER(INVERTIUM, CrystalnexusModItems.AOE_CHARGER),

    AZURINE_BLAST_FURNACE(TITANIUM, CrystalnexusModItems.AZURINE_BLAST_FURNACE, CrystalnexusModItems.CARBON_COMPOSITE),
    REACTION_CHAMBER_COMPUTER(TITANIUM, CrystalnexusModItems.REACTION_CHAMBER_COMPUTER, CrystalnexusModItems.EE_MATTER),
    DISTILLATION_TOWER(TITANIUM, CrystalnexusModItems.DISTILLATION_TOWER),
    INDUSTRIAL_BOILER(TITANIUM, CrystalnexusModItems.INDUSTRIAL_BOILER),
    INDUSTRIAL_TURBINE(TITANIUM, CrystalnexusModItems.INDUSTRIAL_TURBINE),
    DIESEL_GENERATOR_CONTROLLER(TITANIUM, CrystalnexusModItems.DIESEL_GENERATOR_CONTROLLER),
    AZURINE_PRESS(TITANIUM, CrystalnexusModItems.AZURINE_PRESS, CrystalnexusModItems.TITANIUM_SHEET),
    AZURINE_LATHE(TITANIUM, CrystalnexusModItems.AZURINE_LATHE, CrystalnexusModItems.TITANIUM_MACHINE_BOLT),
    INVERTIUM_REFINERY(TITANIUM, CrystalnexusModItems.INVERTIUM_REFINERY),
    ASSEMBLY_LINE_CONTROLLER(TITANIUM, CrystalnexusModItems.ASSEMBLY_LINE_CONTROLLER),
    FLUID_APPLICATOR(TITANIUM, CrystalnexusModItems.FLUID_APPLICATOR),
    CRYOGENIC_FLASH_FREEZER_HATCH(TITANIUM, CrystalnexusModItems.CRYOGENIC_FLASH_FREEZER_HATCH, CrystalnexusModItems.TUNGSTEN),
    INVERTIUM_CRUSHER(TITANIUM, CrystalnexusModItems.INVERTIUM_CRUSHER, CrystalnexusModItems.OBSIDIAN_DUST),
    INVERTIUM_DUST_SEPARATOR(TITANIUM, CrystalnexusModItems.INVERTIUM_DUST_SEPARATOR, Items.GOLD_NUGGET),
    TITANIUM_CRAFTING_FACTORY(TITANIUM, CrystalnexusModItems.TITANIUM_CRAFTING_FACTORY),
    TITANIUM_EXTRACTINATOR(TITANIUM, CrystalnexusModItems.TITANIUM_EXTRACTINATOR, Items.IRON_NUGGET),
    HEAT_EXCHANGER(TITANIUM, CrystalnexusModItems.HEAT_EXCHANGER),
    PROCESSING_ENGRAVER_MODULE(TITANIUM, CrystalnexusModItems.PROCESSING_ENGRAVER_MODULE, CrystalnexusModItems.BLANK_CHIP),
    PROCESSING_WELDER_MODULE(TITANIUM, CrystalnexusModItems.PROCESSING_WELDER_MODULE, CrystalnexusModItems.CARBON_CHIP),

    MATTER_TRANSMUTATION_TABLE(CARBON, CrystalnexusModItems.MATTER_TRANSMUTATION_TABLE, CrystalnexusModItems.ENERGIZED_SILICON),
    AUTOMATED_ASSEMBLER(CARBON, CrystalnexusModItems.AUTOMATED_ASSEMBLER, CrystalnexusModItems.TITANIUM_CARBIDE_ELECTRIC_MOTOR),
    SINGULARITY_COMPRESSOR(CARBON, CrystalnexusModItems.SINGULARITY_COMPRESSOR, CrystalnexusModItems.IRON_SINGULARITY),
    ORE_PROCESSOR(CARBON, CrystalnexusModItems.ORE_PROCESSOR),
    ELECTROMAGNET(CARBON, CrystalnexusModItems.ELECTROMAGNET),
    NEUTRON_FLUX_CHAMBER_HATCH(CARBON, CrystalnexusModItems.NEUTRON_FLUX_CHAMBER_HATCH),
    TESSERACT(CARBON, CrystalnexusModItems.TESSERACT),
    EE_BATTERY(CARBON, CrystalnexusModItems.EE_BATTERY),

    TITANIUM_CARBIDE_CIRCUIT_PRESS(TITANIUM_CARBIDE, CrystalnexusModItems.TITANIUM_CARBIDE_CIRCUIT_PRESS, CrystalnexusModItems.OMEGA_CHIP),
    ARC_FURNACE(TITANIUM_CARBIDE, CrystalnexusModItems.ARC_FURNACE, CrystalnexusModItems.HOT_TUNGSTEN),
    PARTICLE_ACCELERATOR_CONTROLLER(TITANIUM_CARBIDE, CrystalnexusModItems.PARTICLE_ACCELERATOR_CONTROLLER, CrystalnexusModItems.TUNGSTEN_DUST),
    INDUSTRIAL_CENTRIFUGE(TITANIUM_CARBIDE, CrystalnexusModItems.INDUSTRIAL_CENTRIFUGE),
    REACTOR_COMPUTER(TITANIUM_CARBIDE, CrystalnexusModItems.REACTOR_COMPUTER),
    PLASMA_GENERATOR_CONTROLLER(TITANIUM_CARBIDE, CrystalnexusModItems.PLASMA_GENERATOR_CONTROLLER),
    QUARRY(TITANIUM_CARBIDE, CrystalnexusModItems.QUARRY),
    FERROSTEEL_PRESS(TITANIUM_CARBIDE, CrystalnexusModItems.FERROSTEEL_PRESS, CrystalnexusModItems.TITANIUM_CARBIDE_SHEET),
    FERROSTEEL_LATHE(TITANIUM_CARBIDE, CrystalnexusModItems.FERROSTEEL_LATHE, CrystalnexusModItems.TITANIUM_CARBIDE_MACHINE_BOLT),
    FERROSTEEL_TRANSFORMER(TITANIUM_CARBIDE, CrystalnexusModItems.FERROSTEEL_TRANSFORMER),
    FERROSTEEL_FLUID_PUMP(TITANIUM_CARBIDE, CrystalnexusModItems.FERROSTEEL_FLUID_PUMP),

    GRAVITATIONAL_ARRAY_CONTROLLER(TUNGSTEN, CrystalnexusModItems.GRAVITATIONAL_ARRAY_CONTROLLER, CrystalnexusModItems.YELLOW_DWARF_STAR),
    SOLAR_SIMULATOR_CONTROLLER(TUNGSTEN, CrystalnexusModItems.SOLAR_SIMULATOR_CONTROLLER),
    OBSIDRAX_TRANSFORMER(TUNGSTEN, CrystalnexusModItems.OBSIDRAX_TRANSFORMER),
    GRAVITY_CONTROL_POINT(TUNGSTEN, CrystalnexusModItems.GRAVITY_CONTROL_POINT),
    DEPOT_CONTROLLER(TUNGSTEN, CrystalnexusModItems.DEPOT_CONTROLLER),
    TEMPORAL_EXPLOITER(TUNGSTEN, CrystalnexusModItems.TEMPORAL_EXPLOITER),
    WARP_PAD(TUNGSTEN, CrystalnexusModItems.WARP_PAD),

    ZERO_POINT(HYPER, CrystalnexusModItems.ZERO_POINT),
    SOLAR_ENGINE_CONTROLLER(HYPER, CrystalnexusModItems.SOLAR_ENGINE_CONTROLLER),
    COMET_FORGE_CONTROLLER(HYPER, CrystalnexusModItems.COMET_FORGE_CONTROLLER, CrystalnexusModItems.RESOURCE_COMET),
    QUANTUM_MINER(HYPER, CrystalnexusModItems.QUANTUM_MINER, Items.RAW_COPPER),
    SINGULARITY_MATRIX(HYPER, CrystalnexusModItems.SINGULARITY_MATRIX, CrystalnexusModItems.EE_MATTER),
    HYPER_LASER_QUARRY(HYPER, CrystalnexusModItems.HYPER_LASER_QUARRY),
    NANOFABRICATOR(HYPER, CrystalnexusModItems.NANOFABRICATOR, CrystalnexusModItems.OMEGA_CHIP),
    HYPER_CRUSHER(HYPER, CrystalnexusModItems.HYPER_CRUSHER, CrystalnexusModItems.OBSIDIAN_DUST),
    HYPER_DUST_SEPARATOR(HYPER, CrystalnexusModItems.HYPER_DUST_SEPARATOR, CrystalnexusModItems.CHLOROPHYTE_NUGGET),
    HYPER_REFINERY(HYPER, CrystalnexusModItems.HYPER_REFINERY, CrystalnexusModItems.GOLD_DUST),
    HYPER_CRAFTING_FACTORY(HYPER, CrystalnexusModItems.HYPER_CRAFTING_FACTORY),
    CELESTIAL_GEAR_FORGE(HYPER, CrystalnexusModItems.CELESTIAL_GEAR_FORGE);

    private final MachineTier tier;
    private final ItemLike item;
    private final ItemLike example;
    private final String key;

    GuideMachine(MachineTier tier, ItemLike item) {
        this(tier, item, Items.AIR);
    }

    GuideMachine(MachineTier tier, ItemLike item, ItemLike example) {
        this.tier = tier;
        this.item = item;
        this.example = example;
        key = "guide.crystalnexus.machine." + name().toLowerCase(Locale.ROOT);
    }

    public MachineTier tier() { return tier; }
    public ItemStack icon() { return new ItemStack(item); }
    public ItemStack example() { return new ItemStack(example); }
    public Component label() { return Component.translatable(key); }
    public Component tip() { return Component.translatable(key + ".tip"); }

    public static List<GuideMachine> inTier(MachineTier tier) {
        return Arrays.stream(values()).filter(machine -> machine.tier == tier).toList();
    }

    public static ItemStack frame(MachineTier tier) {
        ItemLike frame = switch (tier) {
            case IRON -> CrystalnexusModItems.MACHINE_FRAME;
            case CRYSTAL -> CrystalnexusModItems.CRYSTAL_MACHINE_FRAME;
            case CHLOROPHYTE -> CrystalnexusModItems.CHLOROPHYTE_MACHINE_FRAME;
            case INVERTIUM -> CrystalnexusModItems.INVERTIUM_MACHINE_FRAME;
            case TITANIUM -> CrystalnexusModItems.TITANIUM_MACHINE_FRAME;
            case CARBON -> CrystalnexusModItems.CARBON_MACHINE_FRAME;
            case TITANIUM_CARBIDE -> CrystalnexusModItems.TITANIUM_CARBIDE_MACHINE_FRAME;
            case TUNGSTEN -> CrystalnexusModItems.TUNGSTEN_MACHINE_FRAME;
            case HYPER -> CrystalnexusModItems.HYPER_MACHINE_FRAME;
        };
        return new ItemStack(frame);
    }

    public static GuideMachine forGoal(Milestone goal) {
        return switch (goal) {
            case IRON -> STEAM_CHAMBER;
            case STEAM -> STEAM_ENGINE;
            case ALLOY, ORES -> CRYSTAL_CRUSHER;
            case PARTS -> PARTS_ASSEMBLER;
            case MINING -> NODE_MINER;
            case CHLOROPHYTE, CHIPS, UPGRADES, DRONES -> CIRCUIT_PRESS;
            case INVERTIUM -> INVERTER;
            case CHEMISTRY, BOARDS -> FLUID_CHEMICAL_REACTION_CHAMBER;
            case AZURINE -> AZURINE_BLAST_FURNACE;
            case OIL -> DISTILLATION_TOWER;
            case TURBINES -> INDUSTRIAL_TURBINE;
            case MATTER -> REACTION_CHAMBER_COMPUTER;
            case ASSEMBLY -> ASSEMBLY_LINE_CONTROLLER;
            case CARBON, TRANSMUTATION -> MATTER_TRANSMUTATION_TABLE;
            case MOTORS -> AUTOMATED_ASSEMBLER;
            case COMPRESSION -> SINGULARITY_COMPRESSOR;
            case FERROSTEEL, PRECISION -> TITANIUM_CARBIDE_CIRCUIT_PRESS;
            case NUCLEAR -> REACTOR_COMPUTER;
            case BEAMS, DARK -> PARTICLE_ACCELERATOR_CONTROLLER;
            case RECYCLING -> INDUSTRIAL_CENTRIFUGE;
            case QUARRYING -> QUARRY;
            case PLASMA -> PLASMA_GENERATOR_CONTROLLER;
            case METEORITES -> ARC_FURNACE;
            case OBSIDRAX, GRAVITY, STARS -> GRAVITATIONAL_ARRAY_CONTROLLER;
            case STORAGE -> DEPOT_CONTROLLER;
            case SIMULATION -> SOLAR_SIMULATOR_CONTROLLER;
            case HYPER, STABILIZER, ZERO -> ZERO_POINT;
            case COMETS -> COMET_FORGE_CONTROLLER;
            case SOLAR -> SOLAR_ENGINE_CONTROLLER;
        };
    }

    public static EnumSet<GuideMachine> discovered(ServerPlayer player) {
        var found = EnumSet.noneOf(GuideMachine.class);
        for (var machine : values()) {
            if (Milestone.hasSeen(player, machine.item)) found.add(machine);
        }
        return found;
    }
}
