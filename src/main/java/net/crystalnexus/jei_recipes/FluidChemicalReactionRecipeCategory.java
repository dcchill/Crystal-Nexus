package net.crystalnexus.jei_recipes;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.init.CrystalnexusModJeiPlugin;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;

public class FluidChemicalReactionRecipeCategory implements IRecipeCategory<FluidChemicalReactionRecipe> {
    public static final ResourceLocation UID = ResourceLocation.parse("crystalnexus:fluid_chemical_reaction");
    public static final ResourceLocation WASHING_UID = ResourceLocation.parse("crystalnexus:ore_washing");
    private static final ResourceLocation TEXTURE = ResourceLocation.parse("crystalnexus:textures/screens/fluid_chemical_reaction_chamber_jei.png");
    private final IDrawable background;
    private final IDrawable icon;
    private final boolean washing;

    public FluidChemicalReactionRecipeCategory(IGuiHelper helper) {
        this(helper, false);
    }

    public FluidChemicalReactionRecipeCategory(IGuiHelper helper, boolean washing) {
        this.washing = washing;
        background = helper.createDrawable(TEXTURE, 0, 0, 176, 80);
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
            new ItemStack(washing ? CrystalnexusModBlocks.ORE_WASHER.get() : CrystalnexusModBlocks.FLUID_CHEMICAL_REACTION_CHAMBER.get()));
    }

    @Override public mezz.jei.api.recipe.RecipeType<FluidChemicalReactionRecipe> getRecipeType() {
        return washing ? CrystalnexusModJeiPlugin.OreWashing_Type : CrystalnexusModJeiPlugin.FluidChemicalReaction_Type;
    }
    @Override public Component getTitle() {
        return washing ? Component.translatable("jei.crystalnexus.ore_washing") : Component.literal("Fluid Chemical Reaction");
    }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return background.getWidth(); }
    @Override public int getHeight() { return background.getHeight(); }
    @Override public void draw(FluidChemicalReactionRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        background.draw(graphics);
    }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, FluidChemicalReactionRecipe recipe, IFocusGroup focuses) {
        for (int i = 0; i < 2; i++) {
            int inputIndex = i;
            int x = i == 0 ? 28 : 52;
            recipe.fluidInput(inputIndex).ifPresent(input -> builder.addSlot(RecipeIngredientRole.INPUT, x, 26)
                .setFluidRenderer(input.amount(), false, 16, 34)
                .addIngredient(NeoForgeTypes.FLUID_STACK, input.stack()));
            recipe.itemInput(inputIndex).ifPresent(input -> builder.addSlot(RecipeIngredientRole.INPUT, x, 64)
                .addItemStacks(Arrays.stream(input.getItems())
                    .map(stack -> stack.copyWithCount(recipe.itemInputCount(inputIndex))).toList()));
        }
        recipe.fluidOutput().ifPresent(output -> builder.addSlot(RecipeIngredientRole.OUTPUT, 115, 26)
            .setFluidRenderer(output.amount(), false, 16, 34)
            .addIngredient(NeoForgeTypes.FLUID_STACK, output.stack()));
        recipe.itemOutput().ifPresent(output -> {
            var slot = builder.addSlot(RecipeIngredientRole.OUTPUT, 115, 64).addItemStack(output);
            if (recipe.itemOutputChance() < 1f) {
                slot.addTooltipCallback((view, tooltip) -> tooltip.add(Component.translatable(
                    "jei.crystalnexus.byproduct_chance", Math.round(recipe.itemOutputChance() * 100))));
            }
        });
    }
}
