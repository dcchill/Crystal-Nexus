package net.crystalnexus.processing;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ProgressionRecipeAuditTest {
    private static final Path RECIPES = Path.of("src/main/resources/data/crystalnexus/recipe");

    @Test
    void chlorophyteStartsAtCrystalProcessingWithoutVanillaSmeltingBypass() throws IOException {
        String profile = compact(Path.of(
            "src/main/resources/data/crystalnexus/crystalnexus/material_processing/chlorophyte.json"));
        assertTrue(profile.contains("\"minimum_machine_tier\":1"));
        assertTrue(profile.contains("\"disabled_auto_stages\":[\"slurry\"]"));

        List<Path> bypasses;
        try (var files = Files.list(RECIPES)) {
            bypasses = files.filter(path -> path.toString().endsWith(".json")).filter(path -> {
                try {
                    String recipe = compact(path);
                    boolean vanillaCooking = recipe.contains("\"type\":\"minecraft:smelting\"")
                        || recipe.contains("\"type\":\"minecraft:blasting\"");
                    return vanillaCooking && (recipe.contains("raw_chlorophyte")
                        || recipe.contains("chlorophyte_ore"));
                } catch (IOException exception) {
                    throw new RuntimeException(exception);
                }
            }).toList();
        }
        assertTrue(bypasses.isEmpty(), () -> "Direct Chlorophyte cooking bypasses: " + bypasses);
    }

    @Test
    void fabricatedElectricalAndControlPartsKeepTheirProgressionGates() throws IOException {
        assertContains("electric_motor_recipe.json", "c:plates/copper", "crystalnexus:stator");
        assertContains("stator_recipe.json", "c:rods/copper");
        assertContains("circuit_press_recipe.json", "c:plates/gold", "crystalnexus:chlorophyte_machine_frame");
        assertContains("computation_cluster_recipe.json", "c:rods/gold", "crystalnexus:computation_node");
        assertContains("blueprint_controller_recipe.json", "c:plates/gold", "crystalnexus:carbon_fiber");
    }

    @Test
    void parallelizationChipRequiresTheFerrosteelPressInputs() throws IOException {
        assertContains("parallelization_chip_recipe.json", "crystalnexus:ferrosteel_circuit_press",
            "crystalnexus:carbon_chip", "crystalnexus:silicon_wafer",
            "crystalnexus:nitrogen", "\"amount\":50", "crystalnexus:parallelization_chip");
        assertFalse(compact(RECIPES.resolve("parallelization_chip_recipe.json"))
            .contains("crystalnexus:circuit_pressing"));
    }

    @Test
    void hyperProcessingUsesCarbonBoltsAndPreviousTierMachines() throws IOException {
        for (String recipe : List.of("hyper_crusher_recipe.json", "hyper_dust_separator_recipe.json",
            "hyper_refinery_recipe.json", "hyper_machine_frame_recipe.json")) {
            String json = compact(RECIPES.resolve(recipe));
            assertTrue(json.contains("crystalnexus:machine_bolt"), recipe);
            assertFalse(json.contains("crystalnexus:iron_machine_bolt"), recipe);
        }
        assertContains("hyper_crusher_recipe.json", "crystalnexus:invertium_crusher");
        assertContains("hyper_dust_separator_recipe.json", "crystalnexus:invertium_dust_separator");
        assertContains("hyper_refinery_recipe.json", "crystalnexus:invertium_refinery");
    }

    @Test
    void lateGameMachinesAndMultiblockPortsRemainCraftable() throws IOException {
        assertContains("machine_energy_output_recipe.json", "crystalnexus:machine_energy_output",
            "crystalnexus:energy_cable_mk_2");
        assertContains("multiblock_item_output_recipe.json", "crystalnexus:multiblock_item_output",
            "crystalnexus:smart_splitter");
        assertContains("gravity_control_point_recipe.json", "crystalnexus:gravity_control_point",
            "crystalnexus:energy_singularity", "c:plates/azurine");
        assertContains("gravitational_array_controller_recipe.json", "crystalnexus:gravitational_array_controller",
            "crystalnexus:gravity_control_point", "crystalnexus:singularity_compressor");
        assertContains("solar_simulator_controller_recipe.json", "crystalnexus:solar_simulator_controller",
            "crystalnexus:multiblock_item_output", "crystalnexus:hyper_machine_frame");
        assertContains("solar_engine_controller_recipe.json", "crystalnexus:solar_engine_controller",
            "crystalnexus:machine_energy_output", "crystalnexus:machine_fluid_input", "crystalnexus:obsidrax");
    }

    @Test
    void tieredMachineRecipesFollowTheirMaterialProgression() throws IOException {
        assertContains("crystal_machine_frame_recipe.json", "crystalnexus:machine_frame");
        assertContains("chlorophyte_machine_frame_recipe.json", "crystalnexus:machine_frame");
        assertContains("invertium_machine_frame_recipe.json", "crystalnexus:machine_frame");
        assertContains("azurine_machine_frame_recipe.json", "crystalnexus:machine_frame");
        assertContains("carbon_machine_frame_recipe.json", "crystalnexus:machine_frame");
        assertContains("ferrosteel_machine_frame_recipe.json", "crystalnexus:machine_frame");
        assertContains("obsidrax_machine_frame_recipe.json", "crystalnexus:machine_frame");
        assertContains("hyper_machine_frame_recipe.json", "crystalnexus:machine_frame");

        assertContains("crystal_crusher_recipe.json", "crystalnexus:crystal_machine_frame");
        assertContains("chlorophyte_crusher_recipe.json", "crystalnexus:crystal_crusher",
            "crystalnexus:chlorophyte_machine_frame");
        assertContains("invertium_crusher_recipe.json", "crystalnexus:chlorophyte_crusher",
            "crystalnexus:azurine_machine_frame");
        assertContains("hyper_crusher_recipe.json", "crystalnexus:invertium_crusher",
            "crystalnexus:hyper_machine_frame");

        assertContains("dust_separator_recipe.json", "crystalnexus:crystal_machine_frame");
        assertContains("chlorophyte_dust_separator_recipe.json", "crystalnexus:dust_separator",
            "crystalnexus:chlorophyte_machine_frame");
        assertContains("invertium_dust_separator_recipe.json", "crystalnexus:chlorophyte_dust_separator",
            "crystalnexus:azurine_machine_frame");
        assertContains("hyper_dust_separator_recipe.json", "crystalnexus:invertium_dust_separator",
            "crystalnexus:hyper_machine_frame");

        assertContains("refinery_recipe.json", "crystalnexus:crystal_machine_frame");
        assertContains("chlorophyte_refinery_recipe.json", "crystalnexus:refinery",
            "crystalnexus:chlorophyte_machine_frame");
        assertContains("invertium_refinery_recipe.json", "crystalnexus:chlorophyte_refinery",
            "crystalnexus:azurine_machine_frame");
        assertContains("hyper_refinery_recipe.json", "crystalnexus:invertium_refinery",
            "crystalnexus:hyper_machine_frame");

        assertContains("iron_smelter_recipe.json", "crystalnexus:machine_frame");
        assertContains("crystal_smelter_recipe.json", "crystalnexus:crystal_machine_frame",
            "crystalnexus:iron_smelter");
        assertContains("chlorophyte_smelter_recipe.json", "crystalnexus:chlorophyte_machine_frame",
            "crystalnexus:crystal_smelter");
        assertContains("invertium_smelter_recipe.json", "crystalnexus:invertium_machine_frame",
            "crystalnexus:chlorophyte_smelter");

        assertContains("crafting_factory_recipe.json", "crystalnexus:machine_frame");
        assertContains("crystal_crafting_factory_recipe.json", "crystalnexus:ancient_crystal",
            "crystalnexus:crafting_factory", "crystalnexus:crystal_machine_frame");
        assertContains("azurine_crafting_factory_recipe.json", "c:plates/azurine",
            "crystalnexus:crystal_crafting_factory", "crystalnexus:azurine_machine_frame");
		assertContains("azurine_extractinator_recipe.json", "c:plates/azurine",
			"crystalnexus:extractinator", "crystalnexus:azurine_machine_frame");
		assertFalse(Files.exists(RECIPES.resolve("refining_wolframite.json")));
		assertFalse(compact(RECIPES.resolve("extractinator_cobbled_deepslate.json")).contains("wolframite"));

        assertContains("circuit_press_recipe.json", "crystalnexus:chlorophyte_machine_frame");
        assertContains("ferrosteel_circuit_press_recipe.json",
            "crystalnexus:ferrosteel_machine_frame", "crystalnexus:circuit_press");
    }

    @Test
    void lateGameProcessingRecipesDeclareTheirTierGates() throws IOException {
        for (String recipe : List.of("crushing_blutonium.json", "dust_sep_blutonium.json",
            "nitrogen_from_atmosphere_refining.json"))
            assertContains(recipe, "\"minimum_machine_tier\":4");

        String blutoniumProfile = compact(Path.of(
            "src/main/resources/data/crystalnexus/crystalnexus/material_processing/blutonium.json"));
        assertTrue(blutoniumProfile.contains("\"primary_material\":\"c:blutonium\""));
        assertTrue(blutoniumProfile.contains("\"minimum_machine_tier\":5"));

        for (String recipe : List.of("arc_netherite_alloying.json", "arc_energized_silicon.json",
            "arc_recycle_carbon_fiber_rod.json", "arc_recycle_obsidrax_rod.json",
            "arc_recycle_obsidrax_sheet.json"))
            assertContains(recipe, "\"minimum_arc_furnace_tier\":2");

        assertFalse(compact(RECIPES.resolve("arc_carbon_composite.json"))
            .contains("\"minimum_arc_furnace_tier\""));
        assertFalse(compact(RECIPES.resolve("ferrosteel_alloying.json"))
            .contains("\"minimum_arc_furnace_tier\""));
    }

    @Test
    void physicalMachinesUseTheirSeparatedLogicalTiers() throws IOException {
        String blocks = Files.readString(Path.of(
            "src/main/java/net/crystalnexus/init/CrystalnexusModBlocks.java"));
        assertTrue(blocks.contains("INVERTIUM_CRUSHER = REGISTRY.register(\"invertium_crusher\", () -> new CrystalCrusherBlock(MachineTier.TITANIUM))"));
        assertTrue(blocks.contains("INVERTIUM_DUST_SEPARATOR = REGISTRY.register(\"invertium_dust_separator\", () -> new DustSeparatorBlock(MachineTier.TITANIUM))"));
        assertTrue(blocks.contains("INVERTIUM_REFINERY = REGISTRY.register(\"invertium_refinery\", () -> new RefineryBlock(MachineTier.TITANIUM))"));
        assertTrue(blocks.contains("HYPER_CRUSHER = REGISTRY.register(\"hyper_crusher\", () -> new CrystalCrusherBlock(MachineTier.HYPER))"));
        assertTrue(blocks.contains("HYPER_DUST_SEPARATOR = REGISTRY.register(\"hyper_dust_separator\", () -> new DustSeparatorBlock(MachineTier.HYPER))"));
        assertTrue(blocks.contains("HYPER_REFINERY = REGISTRY.register(\"hyper_refinery\", () -> new RefineryBlock(MachineTier.HYPER))"));

        String smelter = Files.readString(Path.of(
            "src/main/java/net/crystalnexus/block/InvertiumSmelterBlock.java"));
        assertTrue(smelter.contains("return MachineTier.INVERTIUM"));
    }

	@Test
	void balanceFixesStayOnCentralizedCounts() throws IOException {
		String oreProcessor = Files.readString(Path.of(
			"src/main/java/net/crystalnexus/procedures/OreProcessorOnTickUpdateProcedure.java"));
		assertTrue(oreProcessor.contains("CrushingRecipeSupport.findResult"));
		assertTrue(oreProcessor.contains("MaterialProcessingCatalog.NUGGETS_PER_DUST"));
		assertFalse(oreProcessor.contains("outputAmount = 4"));
		assertFalse(oreProcessor.contains("outputAmount2 = 14"));

		String materialCatalog = Files.readString(Path.of(
			"src/main/java/net/crystalnexus/processing/MaterialProcessingCatalog.java"));
		assertTrue(materialCatalog.contains("return material.dust(namespace, count);"));
		assertEquals(2, MaterialProcessingCatalog.Profile.defaults("iron").crusherMultiplier());
		assertEquals(3, MaterialProcessingCatalog.Profile.defaults("iron").advancedMultiplier());
		assertEquals(MaterialProcessingCatalog.SLURRY_AMOUNT, MaterialProcessingCatalog.REFINING_SLURRY_AMOUNT);
		assertEquals(9, MaterialProcessingCatalog.NUGGETS_PER_DUST);

		String ultimaSmelter = Files.readString(Path.of(
			"src/main/java/net/crystalnexus/procedures/UltimaSmelterOnTickUpdateProcedure.java"));
		assertTrue(ultimaSmelter.contains("int[] INPUT_SLOTS = {0, 3, 5, 6}"));
		assertTrue(ultimaSmelter.contains("if (results[lane].isEmpty())"));

		String overfuel = compact(RECIPES.resolve("fluid_chemical_reaction_overfuel.json"));
		assertTrue(overfuel.contains("\"item_input_2_count\":3"));
		assertFalse(overfuel.contains("\"coal_block\",\"count\""));
	}

	@Test
	void azurineExtractinatorKeepsItsTieredEnergyAndDropBonus() throws IOException {
		String procedure = Files.readString(Path.of(
			"src/main/java/net/crystalnexus/procedures/ExtractinatorOnTickUpdateProcedure.java"));
		assertTrue(procedure.contains("MachineTier.from(world.getBlockState(pos)).energyCost"));
		assertTrue(procedure.contains("MachineTier.TITANIUM ? 2 : 1"));
		assertFalse(procedure.contains("WOLFRAMITE"));
	}

    private static void assertContains(String recipe, String... values) throws IOException {
        String json = compact(RECIPES.resolve(recipe));
        for (String value : values) assertTrue(json.contains(value), recipe + " must contain " + value);
    }

    private static String compact(Path path) throws IOException {
        return Files.readString(path).replaceAll("\\s", "");
    }
}
