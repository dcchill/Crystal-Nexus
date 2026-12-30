package net.crystalnexus.init;

import net.crystalnexus.item.ResourceCometItem;
import net.crystalnexus.item.DemonCoreItem;
import net.crystalnexus.item.GeneratedSingularityItem;
import net.crystalnexus.jei_recipes.CometForgeJeiRecipe;
import net.crystalnexus.jei_recipes.CometForgeJeiRecipeCategory;
import net.crystalnexus.jei_recipes.HeavenshatterJeiRecipeCategory;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;

import net.crystalnexus.jei_recipes.SingularityCompressionRecipeCategory;
import net.crystalnexus.jei_recipes.SingularityCompressionRecipe;
import net.crystalnexus.jei_recipes.ArcFurnaceRecipeCategory;
import net.crystalnexus.jei_recipes.ArcFurnaceRecipe;
import net.crystalnexus.jei_recipes.MultiblockStructureRecipeCategory;
import net.crystalnexus.jei_recipes.MultiblockStructureRecipe;
import net.crystalnexus.jei_recipes.CelestialGearForgeJeiRecipeCategory;
import net.crystalnexus.jei_recipes.CelestialGearForgeEnchantingCategory;
import net.crystalnexus.recipe.CelestialGearForgeRecipe;
import net.crystalnexus.jei_recipes.ReactorMultiblockGuideRecipeCategory;
import net.crystalnexus.jei_recipes.ReactorMultiblockGuideRecipe;
import net.crystalnexus.jei_recipes.ReactionMultiblockGuideRecipeCategory;
import net.crystalnexus.jei_recipes.ReactionMultiblockGuideRecipe;
import net.crystalnexus.jei_recipes.ReactionJEIRecipeCategory;
import net.crystalnexus.jei_recipes.ReactionJEIRecipe;
import net.crystalnexus.jei_recipes.PurificationRecipeCategory;
import net.crystalnexus.jei_recipes.PurificationRecipe;
import net.crystalnexus.jei_recipes.PistonGeneratorJEIRecipeCategory;
import net.crystalnexus.jei_recipes.PistonGeneratorJEIRecipe;
import net.crystalnexus.jei_recipes.OreCrushingJeiRecipeCategory;
import net.crystalnexus.jei_recipes.OreCrushingJeiRecipe;
import net.crystalnexus.jei_recipes.GeneSplicingRecipeCategory;
import net.crystalnexus.jei_recipes.GeneSplicingRecipe;
import net.crystalnexus.jei_recipes.HemolyzerJeiRecipeCategory;
import net.crystalnexus.jei_recipes.HemolyzerRecipe;
import net.crystalnexus.jei_recipes.PartsAssemblingRecipe;
import net.crystalnexus.jei_recipes.PartsAssemblingRecipeCategory;
import net.crystalnexus.jei_recipes.MatterTransmutationRecipeCategory;
import net.crystalnexus.jei_recipes.MatterTransmutationRecipe;
import net.crystalnexus.jei_recipes.InverterJeiRecipeCategory;
import net.crystalnexus.jei_recipes.InverterJeiRecipe;
import net.crystalnexus.jei_recipes.ExtractinatorJEIRecipeCategory;
import net.crystalnexus.jei_recipes.ExtractinatorJEIRecipe;
import net.crystalnexus.jei_recipes.EnergyExtractionRecipeCategory;
import net.crystalnexus.jei_recipes.EnergyExtractionRecipe;
import net.crystalnexus.jei_recipes.DustSeperationRecipeCategory;
import net.crystalnexus.jei_recipes.DustSeperationRecipe;
import net.crystalnexus.jei_recipes.CircuitPressingRecipeCategory;
import net.crystalnexus.jei_recipes.ProcessingLineRecipeCategory;
import net.crystalnexus.recipe.ProcessingLineRecipe;
import net.crystalnexus.jei_recipes.CircuitPressingRecipe;
import net.crystalnexus.jei_recipes.TitaniumCarbideCircuitPressRecipeCategory;
import net.crystalnexus.jei_recipes.TitaniumCarbideCircuitPressRecipe;
import net.crystalnexus.jei_recipes.ChemicalReactionRecipeCategory;
import net.crystalnexus.jei_recipes.ChemicalReactionRecipe;
import net.crystalnexus.jei_recipes.FluidChemicalReactionRecipe;
import net.crystalnexus.jei_recipes.FluidChemicalReactionRecipeCategory;
import net.crystalnexus.jei_recipes.CryogenicFlashFreezerRecipeCategory;
import net.crystalnexus.jei_recipes.RefiningRecipe;
import net.crystalnexus.jei_recipes.RefiningRecipeCategory;
import net.crystalnexus.jei_recipes.BiomaticSimulationRecipeCategory;
import net.crystalnexus.jei_recipes.BiomaticSimulationRecipe;
import net.crystalnexus.jei_recipes.BiomaticCompostingRecipeCategory;
import net.crystalnexus.jei_recipes.BiomaticCompostingRecipe;
import net.crystalnexus.jei_recipes.BeamReactionRecipeRecipeCategory;
import net.crystalnexus.jei_recipes.BeamReactionRecipeRecipe;
import net.crystalnexus.jei_recipes.AcceleratorJeiRecipeCategory;
import net.crystalnexus.jei_recipes.AcceleratorJeiRecipe;
import net.crystalnexus.jei_recipes.GravitationalArrayRecipeCategory;
import net.crystalnexus.recipe.GravitationalArrayRecipe;
import net.crystalnexus.jei_recipes.SolarSimulatorJeiRecipe;
import net.crystalnexus.jei_recipes.SolarSimulatorJeiRecipeCategory;
import net.crystalnexus.jei_recipes.NeutronFluxChamberJeiRecipe;
import net.crystalnexus.jei_recipes.NeutronFluxChamberJeiRecipeCategory;
import net.crystalnexus.block.entity.NeutronFluxChamberHatchBlockEntity;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.crystalnexus.util.CrushingRecipeSupport;
import net.crystalnexus.util.ArcFurnaceRecipeSupport;
import net.crystalnexus.processing.MaterialProcessingCatalog;
import net.crystalnexus.jei.CrystalnexusJeiRuntimePlugin;
import net.crystalnexus.client.gui.MultiblockStructurePreview;

import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.IModPlugin;

import java.util.Objects;
import java.util.List;

@JeiPlugin
public class CrystalnexusModJeiPlugin implements IModPlugin {
    public static final mezz.jei.api.recipe.RecipeType<HeavenshatterJeiRecipeCategory.Guide> Heavenshatter_Type =
        new mezz.jei.api.recipe.RecipeType<>(HeavenshatterJeiRecipeCategory.UID, HeavenshatterJeiRecipeCategory.Guide.class);
    public static final mezz.jei.api.recipe.RecipeType<CometForgeJeiRecipe> CometForge_Type =
        new mezz.jei.api.recipe.RecipeType<>(CometForgeJeiRecipeCategory.UID, CometForgeJeiRecipe.class);
    public static final mezz.jei.api.recipe.RecipeType<ProcessingLineRecipe> ProcessingLine_Type =
        new mezz.jei.api.recipe.RecipeType<>(ResourceLocation.parse("crystalnexus:processing_line"), ProcessingLineRecipe.class);

    @Override public void registerExtraIngredients(mezz.jei.api.registration.IExtraIngredientRegistration registration) {
        registration.addExtraItemStacks(ResourceCometItem.materials().stream().map(ResourceCometItem::create).toList());
        registration.addExtraItemStacks(generatedSingularityMaterials().stream().map(GeneratedSingularityItem::create).toList());
    }
    @Override public void registerItemSubtypes(mezz.jei.api.registration.ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(CrystalnexusModItems.RESOURCE_COMET.get(),
            new mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter<ItemStack>() {
                @Override public Object getSubtypeData(ItemStack stack, mezz.jei.api.ingredients.subtypes.UidContext context) {
                    return stack.get(CrystalnexusModDataComponents.MATERIAL.get());
                }
                @Override public String getLegacyStringSubtypeInfo(ItemStack stack, mezz.jei.api.ingredients.subtypes.UidContext context) {
                    return Objects.toString(getSubtypeData(stack, context), "");
                }
            });
        registration.registerSubtypeInterpreter(CrystalnexusModItems.GENERATED_SINGULARITY.get(),
            new mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter<ItemStack>() {
                @Override public Object getSubtypeData(ItemStack stack, mezz.jei.api.ingredients.subtypes.UidContext context) {
                    return stack.get(CrystalnexusModDataComponents.MATERIAL.get());
                }
                @Override public String getLegacyStringSubtypeInfo(ItemStack stack, mezz.jei.api.ingredients.subtypes.UidContext context) {
                    return Objects.toString(getSubtypeData(stack, context), "");
                }
            });
    }

	public static mezz.jei.api.recipe.RecipeType<PurificationRecipe> Purification_Type = new mezz.jei.api.recipe.RecipeType<>(PurificationRecipeCategory.UID, PurificationRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<ExtractinatorJEIRecipe> ExtractinatorJEI_Type = new mezz.jei.api.recipe.RecipeType<>(ExtractinatorJEIRecipeCategory.UID, ExtractinatorJEIRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<BeamReactionRecipeRecipe> BeamReactionRecipe_Type = new mezz.jei.api.recipe.RecipeType<>(BeamReactionRecipeRecipeCategory.UID, BeamReactionRecipeRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<OreCrushingJeiRecipe> OreCrushingJei_Type = new mezz.jei.api.recipe.RecipeType<>(OreCrushingJeiRecipeCategory.UID, OreCrushingJeiRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<GeneSplicingRecipe> GeneSplicing_Type = new mezz.jei.api.recipe.RecipeType<>(GeneSplicingRecipeCategory.UID, GeneSplicingRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<HemolyzerRecipe> Hemolyzer_Type = new mezz.jei.api.recipe.RecipeType<>(HemolyzerJeiRecipeCategory.UID, HemolyzerRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<PartsAssemblingRecipe> PlatePressing_Type = new mezz.jei.api.recipe.RecipeType<>(ResourceLocation.parse("crystalnexus:plate_pressing"), PartsAssemblingRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<PartsAssemblingRecipe> AzurineLathing_Type = new mezz.jei.api.recipe.RecipeType<>(ResourceLocation.parse("crystalnexus:azurine_lathing"), PartsAssemblingRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<PartsAssemblingRecipe> PartsAssembling_Type = new mezz.jei.api.recipe.RecipeType<>(PartsAssemblingRecipeCategory.UID, PartsAssemblingRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<DustSeperationRecipe> DustSeperation_Type = new mezz.jei.api.recipe.RecipeType<>(DustSeperationRecipeCategory.UID, DustSeperationRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<MultiblockStructureRecipe> MultiblockStructure_Type = new mezz.jei.api.recipe.RecipeType<>(MultiblockStructureRecipeCategory.UID, MultiblockStructureRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<CelestialGearForgeRecipe> CelestialGearForge_Type = new mezz.jei.api.recipe.RecipeType<>(CelestialGearForgeJeiRecipeCategory.UID, CelestialGearForgeRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<CelestialGearForgeEnchantingCategory.Example> CelestialGearForgeEnchanting_Type = new mezz.jei.api.recipe.RecipeType<>(CelestialGearForgeEnchantingCategory.UID, CelestialGearForgeEnchantingCategory.Example.class);
	public static final mezz.jei.api.recipe.RecipeType<ReactorMultiblockGuideRecipe> ReactorMultiblockGuide_Type = new mezz.jei.api.recipe.RecipeType<>(ReactorMultiblockGuideRecipeCategory.UID, ReactorMultiblockGuideRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<CircuitPressingRecipe> CircuitPressing_Type = new mezz.jei.api.recipe.RecipeType<>(CircuitPressingRecipeCategory.UID, CircuitPressingRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<TitaniumCarbideCircuitPressRecipe> TitaniumCarbideCircuitPress_Type = new mezz.jei.api.recipe.RecipeType<>(TitaniumCarbideCircuitPressRecipeCategory.UID, TitaniumCarbideCircuitPressRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<InverterJeiRecipe> InverterJei_Type = new mezz.jei.api.recipe.RecipeType<>(InverterJeiRecipeCategory.UID, InverterJeiRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<ReactionJEIRecipe> ReactionJEI_Type = new mezz.jei.api.recipe.RecipeType<>(ReactionJEIRecipeCategory.UID, ReactionJEIRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<EnergyExtractionRecipe> EnergyExtraction_Type = new mezz.jei.api.recipe.RecipeType<>(EnergyExtractionRecipeCategory.UID, EnergyExtractionRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<ReactionMultiblockGuideRecipe> ReactionMultiblockGuide_Type = new mezz.jei.api.recipe.RecipeType<>(ReactionMultiblockGuideRecipeCategory.UID, ReactionMultiblockGuideRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<MatterTransmutationRecipe> MatterTransmutation_Type = new mezz.jei.api.recipe.RecipeType<>(MatterTransmutationRecipeCategory.UID, MatterTransmutationRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<SingularityCompressionRecipe> SingularityCompression_Type = new mezz.jei.api.recipe.RecipeType<>(SingularityCompressionRecipeCategory.UID, SingularityCompressionRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<ArcFurnaceRecipe> ArcFurnace_Type = new mezz.jei.api.recipe.RecipeType<>(ArcFurnaceRecipeCategory.UID, ArcFurnaceRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<ChemicalReactionRecipe> ChemicalReaction_Type = new mezz.jei.api.recipe.RecipeType<>(ChemicalReactionRecipeCategory.UID, ChemicalReactionRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<FluidChemicalReactionRecipe> FluidChemicalReaction_Type = new mezz.jei.api.recipe.RecipeType<>(FluidChemicalReactionRecipeCategory.UID, FluidChemicalReactionRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<FluidChemicalReactionRecipe> OreWashing_Type = new mezz.jei.api.recipe.RecipeType<>(FluidChemicalReactionRecipeCategory.WASHING_UID, FluidChemicalReactionRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<FluidChemicalReactionRecipe> CryogenicFlashFreezer_Type = new mezz.jei.api.recipe.RecipeType<>(CryogenicFlashFreezerRecipeCategory.UID, FluidChemicalReactionRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<RefiningRecipe> Refining_Type = new mezz.jei.api.recipe.RecipeType<>(RefiningRecipeCategory.UID, RefiningRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<BiomaticCompostingRecipe> BiomaticComposting_Type = new mezz.jei.api.recipe.RecipeType<>(BiomaticCompostingRecipeCategory.UID, BiomaticCompostingRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<BiomaticSimulationRecipe> BiomaticSimulation_Type = new mezz.jei.api.recipe.RecipeType<>(BiomaticSimulationRecipeCategory.UID, BiomaticSimulationRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<PistonGeneratorJEIRecipe> PistonGeneratorJEI_Type = new mezz.jei.api.recipe.RecipeType<>(PistonGeneratorJEIRecipeCategory.UID, PistonGeneratorJEIRecipe.class);
	public static mezz.jei.api.recipe.RecipeType<AcceleratorJeiRecipe> AcceleratorJei_Type = new mezz.jei.api.recipe.RecipeType<>(AcceleratorJeiRecipeCategory.UID, AcceleratorJeiRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<GravitationalArrayRecipe> GravitationalArray_Type = new mezz.jei.api.recipe.RecipeType<>(GravitationalArrayRecipeCategory.UID, GravitationalArrayRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<SolarSimulatorJeiRecipe> SolarSimulator_Type = new mezz.jei.api.recipe.RecipeType<>(SolarSimulatorJeiRecipeCategory.UID, SolarSimulatorJeiRecipe.class);
	public static final mezz.jei.api.recipe.RecipeType<NeutronFluxChamberJeiRecipe> NeutronFluxChamber_Type = new mezz.jei.api.recipe.RecipeType<>(NeutronFluxChamberJeiRecipeCategory.UID, NeutronFluxChamberJeiRecipe.class);

	@Override
	public ResourceLocation getPluginUid() {
		return ResourceLocation.parse("crystalnexus:jei_plugin");
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		registration.addRecipeCategories(new PurificationRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new ExtractinatorJEIRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new BeamReactionRecipeRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new OreCrushingJeiRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new GeneSplicingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new HemolyzerJeiRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new PartsAssemblingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new PartsAssemblingRecipeCategory(registration.getJeiHelpers().getGuiHelper(), PartsAssemblingRecipeCategory.Kind.PRESS));
        registration.addRecipeCategories(new PartsAssemblingRecipeCategory(registration.getJeiHelpers().getGuiHelper(), PartsAssemblingRecipeCategory.Kind.LATHE));
		registration.addRecipeCategories(new DustSeperationRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new MultiblockStructureRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new CelestialGearForgeJeiRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new CelestialGearForgeEnchantingCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new CircuitPressingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new ProcessingLineRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new TitaniumCarbideCircuitPressRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new InverterJeiRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new ReactionJEIRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new EnergyExtractionRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new MatterTransmutationRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new SingularityCompressionRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new ArcFurnaceRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new ChemicalReactionRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new FluidChemicalReactionRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new FluidChemicalReactionRecipeCategory(registration.getJeiHelpers().getGuiHelper(), true));
		registration.addRecipeCategories(new CryogenicFlashFreezerRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		for (var kind : net.crystalnexus.processing.IndustrialPlantKind.values())
			registration.addRecipeCategories(new net.crystalnexus.jei_recipes.IndustrialProcessRecipeCategory(registration.getJeiHelpers().getGuiHelper(), kind));
		registration.addRecipeCategories(new RefiningRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new BiomaticCompostingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new BiomaticSimulationRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new PistonGeneratorJEIRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new AcceleratorJeiRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new GravitationalArrayRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new CometForgeJeiRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new HeavenshatterJeiRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new SolarSimulatorJeiRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new NeutronFluxChamberJeiRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
		registration.addRecipeCategories(new ReactorMultiblockGuideRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		registration.addRecipes(Heavenshatter_Type, List.of(HeavenshatterJeiRecipeCategory.Guide.INSTANCE));
		RecipeManager recipeManager = Objects.requireNonNull(Minecraft.getInstance().level).getRecipeManager();
		registration.addRecipes(CelestialGearForgeEnchanting_Type, CelestialGearForgeEnchantingCategory.examples(Minecraft.getInstance().level.registryAccess()));
		List<PurificationRecipe> PurificationRecipes = recipes(recipeManager, PurificationRecipe.class);
		registration.addRecipes(Purification_Type, PurificationRecipes);
		List<ExtractinatorJEIRecipe> ExtractinatorJEIRecipes = recipes(recipeManager, ExtractinatorJEIRecipe.class);
		registration.addRecipes(ExtractinatorJEI_Type, ExtractinatorJEIRecipes);
		List<BeamReactionRecipeRecipe> BeamReactionRecipeRecipes = recipes(recipeManager, BeamReactionRecipeRecipe.class);
		registration.addRecipes(BeamReactionRecipe_Type, BeamReactionRecipeRecipes);
		registration.addRecipes(OreCrushingJei_Type, CrushingRecipeSupport.jeiRecipes(Minecraft.getInstance().level));
		List<OreCrushingJeiRecipe> generatedCrushing = CrushingRecipeSupport.generatedJeiRecipes(Minecraft.getInstance().level);
		registration.addRecipes(OreCrushingJei_Type, generatedCrushing);
		registration.addRecipes(GeneSplicing_Type, recipes(recipeManager, GeneSplicingRecipe.class));
		registration.addRecipes(Hemolyzer_Type, recipeManager.getAllRecipesFor(HemolyzerRecipe.Type.INSTANCE).stream().map(RecipeHolder::value).toList());
		registration.addRecipes(PartsAssembling_Type, recipeManager.getAllRecipesFor(PartsAssemblingRecipe.Type.INSTANCE).stream()
            .filter(holder -> !net.crystalnexus.processing.PartsAssemblingDefaults.isLatheOnly(holder.id())
                && !net.crystalnexus.processing.PartsAssemblingDefaults.isPressOnly(holder.id()))
            .map(holder -> holder.value()).toList());
        registration.addRecipes(PlatePressing_Type, recipeManager.getAllRecipesFor(PartsAssemblingRecipe.Type.INSTANCE).stream()
            .filter(holder -> net.crystalnexus.processing.PartsAssemblingDefaults.isPressOnly(holder.id()))
            .map(holder -> holder.value()).toList());
        registration.addRecipes(AzurineLathing_Type, recipes(recipeManager, PartsAssemblingRecipe.class).stream()
            .filter(net.crystalnexus.processing.PartsAssemblingDefaults::isLatheRecipe)
            .filter(recipe -> java.util.Arrays.stream(recipe.ingredient().getItems())
                .anyMatch(stack -> !net.crystalnexus.processing.PartsAssemblingDefaults.associatedDust(stack).isEmpty())).toList());
		List<DustSeperationRecipe> DustSeperationRecipes = recipes(recipeManager, DustSeperationRecipe.class);
		registration.addRecipes(DustSeperation_Type, DustSeperationRecipes);
		List<DustSeperationRecipe> generatedSeparation = MaterialProcessingCatalog.generatedSeparatorRecipes(Minecraft.getInstance().level);
		registration.addRecipes(DustSeperation_Type, generatedSeparation);
		registration.addRecipes(MultiblockStructure_Type, multiblockStructures());
		registration.addRecipes(CelestialGearForge_Type, recipeManager.getAllRecipesFor(CelestialGearForgeRecipe.Type.INSTANCE).stream().map(RecipeHolder::value).toList());
		List<CircuitPressingRecipe> CircuitPressingRecipes = recipes(recipeManager, CircuitPressingRecipe.class);
		registration.addRecipes(CircuitPressing_Type, CircuitPressingRecipes);
		registration.addRecipes(ProcessingLine_Type, recipeManager.getAllRecipesFor(ProcessingLineRecipe.Type.INSTANCE).stream().map(RecipeHolder::value).toList());
		registration.addRecipes(TitaniumCarbideCircuitPress_Type, recipeManager
			.getAllRecipesFor(TitaniumCarbideCircuitPressRecipe.Type.INSTANCE).stream().map(RecipeHolder::value).toList());
		List<InverterJeiRecipe> InverterJeiRecipes = recipes(recipeManager, InverterJeiRecipe.class);
		registration.addRecipes(InverterJei_Type, InverterJeiRecipes);
		List<ReactionJEIRecipe> ReactionJEIRecipes = recipes(recipeManager, ReactionJEIRecipe.class);
		registration.addRecipes(ReactionJEI_Type, ReactionJEIRecipes);
		List<EnergyExtractionRecipe> EnergyExtractionRecipes = recipes(recipeManager, EnergyExtractionRecipe.class);
		registration.addRecipes(EnergyExtraction_Type, EnergyExtractionRecipes);
		List<MatterTransmutationRecipe> MatterTransmutationRecipes = recipes(recipeManager, MatterTransmutationRecipe.class);
		registration.addRecipes(MatterTransmutation_Type, MatterTransmutationRecipes);
		List<SingularityCompressionRecipe> SingularityCompressionRecipes = recipes(recipeManager, SingularityCompressionRecipe.class);
		registration.addRecipes(SingularityCompression_Type, SingularityCompressionRecipes);
		registration.addRecipes(SingularityCompression_Type, generatedSingularityMaterials().stream().map(material ->
			new SingularityCompressionRecipe(GeneratedSingularityItem.create(material),
				net.minecraft.core.NonNullList.of(net.minecraft.world.item.crafting.Ingredient.EMPTY,
					net.minecraft.world.item.crafting.Ingredient.of(material.getItem())),
				List.of(GeneratedSingularityItem.COST / SingularityCompressionRecipe.materialValue(material)), List.of())).toList());
		registration.addRecipes(ArcFurnace_Type, recipes(recipeManager, ArcFurnaceRecipe.class));
		registration.addRecipes(ArcFurnace_Type, ArcFurnaceRecipeSupport.externalRecipes(Minecraft.getInstance().level));
		List<ChemicalReactionRecipe> ChemicalReactionRecipes = recipes(recipeManager, ChemicalReactionRecipe.class);
		registration.addRecipes(ChemicalReaction_Type, ChemicalReactionRecipes);
		List<FluidChemicalReactionRecipe> FluidChemicalReactionRecipes = freezerRecipes(recipeManager, false);
		registration.addRecipes(FluidChemicalReaction_Type, FluidChemicalReactionRecipes);
		registration.addRecipes(OreWashing_Type, recipeManager.getRecipes().stream()
			.filter(holder -> holder.id().getPath().startsWith("ore_washing_") && holder.value() instanceof FluidChemicalReactionRecipe)
			.map(holder -> (FluidChemicalReactionRecipe) holder.value()).toList());
		registration.addRecipes(CryogenicFlashFreezer_Type, freezerRecipes(recipeManager, true));
		List<FluidChemicalReactionRecipe> generatedFluid = MaterialProcessingCatalog.generatedFluidRecipes(Minecraft.getInstance().level);
		registration.addRecipes(FluidChemicalReaction_Type, generatedFluid);
		for (var kind : net.crystalnexus.processing.IndustrialPlantKind.values()) {
			var plantRecipes = recipes(recipeManager, net.crystalnexus.recipe.IndustrialProcessRecipe.class).stream()
				.filter(recipe -> recipe.plant() == kind).toList();
			registration.addRecipes(net.crystalnexus.jei_recipes.IndustrialProcessRecipeCategory.type(kind), plantRecipes);
		}
		List<RefiningRecipe> RefiningRecipes = recipes(recipeManager, RefiningRecipe.class);
		registration.addRecipes(Refining_Type, RefiningRecipes);
		List<RefiningRecipe> generatedRefining = MaterialProcessingCatalog.generatedRefiningRecipes(Minecraft.getInstance().level);
		registration.addRecipes(Refining_Type, generatedRefining);
		CrystalnexusJeiRuntimePlugin.seedMaterialRecipes(generatedCrushing, generatedFluid, generatedRefining, generatedSeparation);
		List<BiomaticCompostingRecipe> BiomaticCompostingRecipes = recipes(recipeManager, BiomaticCompostingRecipe.class);
		registration.addRecipes(BiomaticComposting_Type, BiomaticCompostingRecipes);
		List<BiomaticSimulationRecipe> BiomaticSimulationRecipes = recipes(recipeManager, BiomaticSimulationRecipe.class);
		registration.addRecipes(BiomaticSimulation_Type, BiomaticSimulationRecipes);
		List<PistonGeneratorJEIRecipe> PistonGeneratorJEIRecipes = recipes(recipeManager, PistonGeneratorJEIRecipe.class);
		registration.addRecipes(PistonGeneratorJEI_Type, PistonGeneratorJEIRecipes);
		List<AcceleratorJeiRecipe> AcceleratorJeiRecipes = recipes(recipeManager, AcceleratorJeiRecipe.class);
		registration.addRecipes(AcceleratorJei_Type, AcceleratorJeiRecipes);
		registration.addRecipes(GravitationalArray_Type, recipes(recipeManager, GravitationalArrayRecipe.class));
		registration.addRecipes(SolarSimulator_Type, solarSimulatorRecipes());
		registration.addRecipes(NeutronFluxChamber_Type, List.of(new NeutronFluxChamberJeiRecipe(
			DemonCoreItem.createClosedStack(),
			new FluidStack(CrystalnexusModFluids.NEUTRON_FLUX.get(), NeutronFluxChamberHatchBlockEntity.FLUX_PER_TICK))));
        var materials = ResourceCometItem.materials();
        registration.addRecipes(CometForge_Type, materials.stream().map(material ->
            new CometForgeJeiRecipe(SingularityCompressionRecipe.resultFor(Minecraft.getInstance().level, material),
                ResourceCometItem.create(material))).toList());
        registration.addRecipes(SolarSimulator_Type, materials.stream().map(material ->
            new SolarSimulatorJeiRecipe(ResourceCometItem.create(material), List.of(material), java.util.Optional.empty())).toList());
        registration.addRecipes(ReactorMultiblockGuide_Type, recipes(recipeManager, ReactorMultiblockGuideRecipe.class));
        registration.addItemStackInfo(new ItemStack(CrystalnexusModItems.COMET_FORGE_CONTROLLER.get()),
            net.minecraft.network.chat.Component.literal("Replace meteorite alloy casing with at least one Energy Input and one Fluid Input. Leave at least one casing block. Supply Temporal Essence. Insert three high-tier singularities and one singularity of the tagged raw material or gem for the comet."));
        registration.addItemStackInfo(new ItemStack(CrystalnexusModItems.HEAVENSHATTER_BEAM_CONTROLLER.get()),
            net.minecraft.network.chat.Component.translatable("jei.crystalnexus.heavenshatter.info"));
	}

	private static <T> List<T> recipes(RecipeManager manager, Class<T> recipeClass) {
		return manager.getRecipes().stream().map(RecipeHolder::value)
				.filter(recipeClass::isInstance).map(recipeClass::cast).toList();
	}

	private static List<ItemStack> generatedSingularityMaterials() {
		var level = Minecraft.getInstance().level;
		var fixed = level == null ? List.<SingularityCompressionRecipe>of()
			: level.getRecipeManager().getAllRecipesFor(SingularityCompressionRecipe.Type.INSTANCE).stream()
				.map(RecipeHolder::value).toList();
		return net.minecraft.core.registries.BuiltInRegistries.ITEM.stream()
			.map(net.minecraft.world.item.Item::getDefaultInstance)
			.filter(stack -> GeneratedSingularityItem.isMaterial(stack) && fixed.stream().noneMatch(recipe ->
				!recipe.getIngredients().isEmpty() && recipe.getIngredients().getFirst().test(stack)))
			.toList();
	}

	private static List<FluidChemicalReactionRecipe> freezerRecipes(RecipeManager manager, boolean freezer) {
		return manager.getRecipes().stream()
			.filter(holder -> {
				String path = holder.id().getPath();
				return freezer ? path.startsWith("cryogenic_flash_freezer_")
					: !path.startsWith("cryogenic_flash_freezer_")
						&& !path.startsWith("ferrosteel_circuit_press_advanced_") && !path.startsWith("ore_washing_");
			})
			.map(RecipeHolder::value).filter(FluidChemicalReactionRecipe.class::isInstance)
			.map(FluidChemicalReactionRecipe.class::cast).toList();
	}

	private static List<SolarSimulatorJeiRecipe> solarSimulatorRecipes() {
		return List.of(
			solarRecipe(CrystalnexusModItems.TERRA.get(), new String[] {"raw_materials/iron", "raw_materials/copper", "gems/coal", "raw_materials/tin", "raw_materials/silver"}),
			solarRecipe(CrystalnexusModItems.CAELUS.get(), new String[] {"raw_materials/gold", "raw_materials/lead", "dusts/redstone", "raw_materials/nickel"}),
			solarRecipe(CrystalnexusModItems.BOREAS.get(), new String[] {"gems/diamond", "gems/quartz", "gems/certus_quartz", "raw_materials/azurine"}),
			solarRecipe(CrystalnexusModItems.METEOR.get(), new String[] {"raw_materials/obsidrax", "raw_materials/uranium", "raw_materials/platinum"}),
			new SolarSimulatorJeiRecipe(new ItemStack(CrystalnexusModItems.NOX.get()), List.of(new ItemStack(CrystalnexusModItems.DARK_MATTER.get()), new ItemStack(Items.AMETHYST_SHARD), new ItemStack(Items.ECHO_SHARD)), java.util.Optional.empty()),
			fluidSolarRecipe(CrystalnexusModItems.TERRA.get(), CrystalnexusModFluids.ATMOSPHERE.get(), 25),
			fluidSolarRecipe(CrystalnexusModItems.CAELUS.get(), CrystalnexusModFluids.NITROGEN.get(), 50),
			fluidSolarRecipe(CrystalnexusModItems.NOX.get(), CrystalnexusModFluids.ARGON.get(), 10));
	}

	private static SolarSimulatorJeiRecipe solarRecipe(Item planet, String[] materialTags) {
		List<ItemStack> outputs = java.util.Arrays.stream(materialTags)
			.flatMap(path -> java.util.Arrays.stream(Ingredient.of(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path))).getItems()))
			.map(ItemStack::copy).toList();
		return new SolarSimulatorJeiRecipe(new ItemStack(planet), outputs, java.util.Optional.empty());
	}

	private static SolarSimulatorJeiRecipe fluidSolarRecipe(Item planet, net.minecraft.world.level.material.Fluid fluid, int amount) {
		return new SolarSimulatorJeiRecipe(new ItemStack(planet), List.of(),
			java.util.Optional.of(new FluidStack(fluid, amount)));
	}

	private static List<MultiblockStructureRecipe> multiblockStructures() {
		var access = Objects.requireNonNull(Minecraft.getInstance().level).registryAccess();
		return List.of(
				multiblockStructure("zero_point_v2", CrystalnexusModBlocks.ZERO_POINT.get().asItem().getDefaultInstance(), access),
				multiblockStructure("gravitational_array_new", CrystalnexusModBlocks.GRAVITATIONAL_ARRAY_CONTROLLER.get().asItem().getDefaultInstance(), access),
				multiblockStructure("reaction", CrystalnexusModBlocks.REACTION_CHAMBER_COMPUTER.get().asItem().getDefaultInstance(), access),
				multiblockStructure("mega_chem_reactor", CrystalnexusModBlocks.MEGA_CHEMICAL_REACTION_CHAMBER.get().asItem().getDefaultInstance(), access),
				multiblockStructure("reactor", CrystalnexusModBlocks.REACTOR_COMPUTER.get().asItem().getDefaultInstance(), access),
				multiblockStructure("comet_forge", CrystalnexusModBlocks.COMET_FORGE_CONTROLLER.get().asItem().getDefaultInstance(), access),
				multiblockStructure("heavenshatter_beam", CrystalnexusModBlocks.HEAVENSHATTER_BEAM_CONTROLLER.get().asItem().getDefaultInstance(), access),
				multiblockStructure("solar_sim", CrystalnexusModBlocks.SOLAR_SIMULATOR_CONTROLLER.get().asItem().getDefaultInstance(), access),
				multiblockStructure("ultima_smelter", CrystalnexusModBlocks.ULTIMA_SMELTER.get().asItem().getDefaultInstance(), access),
				multiblockStructure("plasma_gen", CrystalnexusModBlocks.PLASMA_GENERATOR_CONTROLLER.get().asItem().getDefaultInstance(), access),
				multiblockStructure("diesel_generator", CrystalnexusModBlocks.DIESEL_GENERATOR_CONTROLLER.get().asItem().getDefaultInstance(), access),
				multiblockStructure("solar_engine", CrystalnexusModBlocks.SOLAR_ENGINE_CONTROLLER.get().asItem().getDefaultInstance(), access),
				multiblockStructure("arc_blast_furnace", CrystalnexusModBlocks.ARC_FURNACE.get().asItem().getDefaultInstance(), access),
				multiblockStructure("azurine_blast_furnace", CrystalnexusModBlocks.AZURINE_BLAST_FURNACE.get().asItem().getDefaultInstance(), access),
				multiblockStructure("celestial_gear_forge", CrystalnexusModBlocks.CELESTIAL_GEAR_FORGE.get().asItem().getDefaultInstance(), access),
				multiblockStructure("cryogenic_flash_freezer", CrystalnexusModBlocks.CRYOGENIC_FLASH_FREEZER_HATCH.get().asItem().getDefaultInstance(), access),
				multiblockStructure("neutron_flux_chamber", CrystalnexusModBlocks.NEUTRON_FLUX_CHAMBER_HATCH.get().asItem().getDefaultInstance(), access));
	}

	private static MultiblockStructureRecipe multiblockStructure(String id, ItemStack icon, net.minecraft.core.RegistryAccess access) {
		MultiblockStructurePreview preview = new MultiblockStructurePreview(id, net.minecraft.world.level.block.Block.byItem(icon.getItem()));
		var ingredients = new java.util.ArrayList<>(preview.getRequiredBlocks(access));
		if (id.equals("heavenshatter_beam")) {
			for (ItemStack stack : ingredients) if (stack.is(CrystalnexusModBlocks.CARBON_BLOCK.get().asItem())) { stack.shrink(1); break; }
			ingredients.add(new ItemStack(CrystalnexusModBlocks.MACHINE_ENERGY_INPUT.get()));
		}
		if (id.equals("celestial_gear_forge")) ingredients.add(new ItemStack(CrystalnexusModBlocks.MACHINE_ENERGY_INPUT.get()));
		if (id.equals("neutron_flux_chamber")) {
			ingredients.add(new ItemStack(CrystalnexusModBlocks.MACHINE_ENERGY_INPUT.get()));
			ingredients.add(new ItemStack(CrystalnexusModBlocks.MULTIBLOCK_FLUID_OUTPUT.get()));
		}
		return new MultiblockStructureRecipe(ResourceLocation.fromNamespaceAndPath("crystalnexus", id), icon.getHoverName(), List.copyOf(ingredients), preview);
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(CrystalnexusModItems.COMET_FORGE_CONTROLLER.get()), CometForge_Type);
        registration.addRecipeCatalyst(new ItemStack(CrystalnexusModItems.COMET_FORGE_CONTROLLER.get()), MultiblockStructure_Type);
        registration.addRecipeCatalyst(new ItemStack(CrystalnexusModItems.HEAVENSHATTER_BEAM_CONTROLLER.get()), MultiblockStructure_Type);
        registration.addRecipeCatalyst(new ItemStack(CrystalnexusModItems.HEAVENSHATTER_BEAM_CONTROLLER.get()), Heavenshatter_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.IRON_SMELTER.get().asItem()), RecipeTypes.SMELTING);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CRYSTAL_SMELTER.get().asItem()), RecipeTypes.SMELTING);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.INVERTIUM_SMELTER.get().asItem()), RecipeTypes.SMELTING);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CHLOROPHYTE_SMELTER.get().asItem()), RecipeTypes.SMELTING);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.ULTIMA_SMELTER.get().asItem()), RecipeTypes.SMELTING);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CRYSTAL_PURIFIER.get().asItem()), Purification_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.EXTRACTINATOR.get().asItem()), ExtractinatorJEI_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.TITANIUM_EXTRACTINATOR.get().asItem()), ExtractinatorJEI_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CRYSTAL_GUIDE.get().asItem()), BeamReactionRecipe_Type);
		registration.addRecipeCatalyst(new ItemStack(Items.END_CRYSTAL), BeamReactionRecipe_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CRYSTAL_CRUSHER.get().asItem()), OreCrushingJei_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CHLOROPHYTE_CRUSHER.get().asItem()), OreCrushingJei_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.INVERTIUM_CRUSHER.get().asItem()), OreCrushingJei_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.HYPER_CRUSHER.get().asItem()), OreCrushingJei_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.MASTICATOR.get().asItem()), GeneSplicing_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.HEMOLYZER.get().asItem()), Hemolyzer_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.PARTS_ASSEMBLER.get().asItem()), PartsAssembling_Type);
        registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.AZURINE_PRESS.get()), PlatePressing_Type);
        registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.FERROSTEEL_PRESS.get()), PlatePressing_Type);
        registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.AZURINE_LATHE.get()), AzurineLathing_Type);
        registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.FERROSTEEL_LATHE.get()), AzurineLathing_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.DUST_SEPARATOR.get().asItem()), DustSeperation_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CHLOROPHYTE_DUST_SEPARATOR.get().asItem()), DustSeperation_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.INVERTIUM_DUST_SEPARATOR.get().asItem()), DustSeperation_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.HYPER_DUST_SEPARATOR.get().asItem()), DustSeperation_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.REACTOR_COMPUTER.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CIRCUIT_PRESS.get().asItem()), CircuitPressing_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.TITANIUM_CARBIDE_CIRCUIT_PRESS.get().asItem()), CircuitPressing_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.TITANIUM_CARBIDE_CIRCUIT_PRESS.get().asItem()), TitaniumCarbideCircuitPress_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.PROCESSING_PRESS_MODULE.get().asItem()), ProcessingLine_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.FLUID_APPLICATOR.get().asItem()), ProcessingLine_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.AUTOMATED_ASSEMBLER.get().asItem()), ProcessingLine_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.PROCESSING_ENGRAVER_MODULE.get().asItem()), ProcessingLine_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.PROCESSING_DRILL_MODULE.get().asItem()), ProcessingLine_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.NANOFABRICATOR.get().asItem()), ProcessingLine_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.PROCESSING_WELDER_MODULE.get().asItem()), ProcessingLine_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.INVERTER.get().asItem()), InverterJei_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.REACTION_CHAMBER_COMPUTER.get().asItem()), ReactionJEI_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.ENERGY_EXTRACTOR.get().asItem()), EnergyExtraction_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.REACTION_CHAMBER_COMPUTER.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.MEGA_CHEMICAL_REACTION_CHAMBER.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.ZERO_POINT.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.GRAVITATIONAL_ARRAY_CONTROLLER.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.SOLAR_SIMULATOR_CONTROLLER.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.SOLAR_SIMULATOR_CONTROLLER.get().asItem()), SolarSimulator_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.ULTIMA_SMELTER.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.PLASMA_GENERATOR_CONTROLLER.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.SOLAR_ENGINE_CONTROLLER.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.ARC_FURNACE.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.AZURINE_BLAST_FURNACE.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CRYOGENIC_FLASH_FREEZER_HATCH.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.NEUTRON_FLUX_CHAMBER_HATCH.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.NEUTRON_FLUX_CHAMBER_HATCH.get().asItem()), NeutronFluxChamber_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.MULTIBLOCK_RESEARCH_STATION.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CELESTIAL_GEAR_FORGE.get().asItem()), CelestialGearForge_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CELESTIAL_GEAR_FORGE.get().asItem()), CelestialGearForgeEnchanting_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CELESTIAL_GEAR_FORGE.get().asItem()), MultiblockStructure_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.MATTER_TRANSMUTATION_TABLE.get().asItem()), MatterTransmutation_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.SINGULARITY_COMPRESSOR.get().asItem()), SingularityCompression_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.ARC_FURNACE.get().asItem()), ArcFurnace_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.AZURINE_BLAST_FURNACE.get().asItem()), ArcFurnace_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CHEMICAL_REACTION_CHAMBER.get().asItem()), ChemicalReaction_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.FLUID_CHEMICAL_REACTION_CHAMBER.get().asItem()), FluidChemicalReaction_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.ORE_WASHER.get().asItem()), OreWashing_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CRYOGENIC_FLASH_FREEZER_HATCH.get().asItem()), CryogenicFlashFreezer_Type);
		for (var kind : net.crystalnexus.processing.IndustrialPlantKind.values())
			registration.addRecipeCatalyst(new ItemStack(net.crystalnexus.jei_recipes.IndustrialProcessRecipeCategory.block(kind)), net.crystalnexus.jei_recipes.IndustrialProcessRecipeCategory.type(kind));
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.REFINERY.get().asItem()), Refining_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.CHLOROPHYTE_REFINERY.get().asItem()), Refining_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.INVERTIUM_REFINERY.get().asItem()), Refining_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.HYPER_REFINERY.get().asItem()), Refining_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.BIOMATIC_COMPOSTER.get().asItem()), BiomaticComposting_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.BIOMATIC_SIMULATOR.get().asItem()), BiomaticSimulation_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.PISTON_GENERATOR.get().asItem()), PistonGeneratorJEI_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.PARTICLE_ACCELERATOR_CONTROLLER.get().asItem()), AcceleratorJei_Type);
		registration.addRecipeCatalyst(new ItemStack(CrystalnexusModBlocks.GRAVITATIONAL_ARRAY_CONTROLLER.get().asItem()), GravitationalArray_Type);
	}

	@Override
	public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
		net.crystalnexus.jei.MachineRecipeTransfers.register(registration);
		if (net.neoforged.fml.ModList.get().isLoaded("ae2"))
			registration.addUniversalRecipeTransferHandler(new net.crystalnexus.integration.ae2.Ae2PatternJeiTransferHandler(registration.getTransferHelper()));
		registration.addUniversalRecipeTransferHandler(new net.crystalnexus.client.DepotCliJeiTransferHandler());
        registration.addUniversalRecipeTransferHandler(new net.crystalnexus.client.AssemblyLineJeiTransferHandler());
		net.crystalnexus.jei.CrystalnexusJeiRuntimePlugin.registerCategoryTransferHandlers(registration);
	}

	@Override
	public void registerGuiHandlers(IGuiHandlerRegistration registration) {
		registration.addGuiScreenHandler(net.crystalnexus.client.gui.AssemblyLineScreen.class, screen ->
			new mezz.jei.api.gui.handlers.IGuiProperties() {
				@Override public Class<? extends net.minecraft.client.gui.screens.Screen> screenClass() { return net.crystalnexus.client.gui.AssemblyLineScreen.class; }
				@Override public int guiLeft() { return screen.getGuiLeft(); }
				@Override public int guiTop() { return screen.getGuiTop(); }
				@Override public int guiXSize() { return screen.editorWidth(); }
				@Override public int guiYSize() { return screen.editorHeight(); }
				@Override public int screenWidth() { return Minecraft.getInstance().getWindow().getGuiScaledWidth(); }
				@Override public int screenHeight() { return Minecraft.getInstance().getWindow().getGuiScaledHeight(); }
			});
		registration.addGhostIngredientHandler(net.crystalnexus.client.gui.DepotCliScreen.class,
				new net.crystalnexus.client.DepotProgramJeiGhostHandler());
		registration.addGhostIngredientHandler(net.crystalnexus.client.gui.DepotCableConnectionScreen.class,
				new net.crystalnexus.client.DepotCableJeiGhostHandler());
		registration.addGhostIngredientHandler(net.crystalnexus.client.gui.AssemblyLineScreen.class,
				new net.crystalnexus.client.AssemblyLineJeiGhostHandler());
	}
}
