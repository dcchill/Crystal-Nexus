package net.crystalnexus.jei_recipes;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.crystalnexus.init.CrystalnexusModBlocks;
import net.crystalnexus.processing.IndustrialPlantKind;
import net.crystalnexus.recipe.IndustrialProcessRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.EnumMap;
import java.util.Map;

public final class IndustrialProcessRecipeCategory implements IRecipeCategory<IndustrialProcessRecipe> {
    private static final Map<IndustrialPlantKind, RecipeType<IndustrialProcessRecipe>> TYPES = new EnumMap<>(IndustrialPlantKind.class);
    static {
        for (IndustrialPlantKind kind : IndustrialPlantKind.values())
            TYPES.put(kind, new RecipeType<>(ResourceLocation.fromNamespaceAndPath("crystalnexus",
                "industrial_" + kind.getSerializedName()), IndustrialProcessRecipe.class));
    }

    private final IndustrialPlantKind kind;
    private final IDrawable icon;
    private final IDrawable background;

    public IndustrialProcessRecipeCategory(IGuiHelper helper, IndustrialPlantKind kind) {
        this.kind = kind;
        icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(block(kind)));
        background = helper.createBlankDrawable(176, kind == IndustrialPlantKind.CENTRIFUGE ? 126 : 102);
    }

    public static RecipeType<IndustrialProcessRecipe> type(IndustrialPlantKind kind) { return TYPES.get(kind); }
    public static Block block(IndustrialPlantKind kind) {
        return switch (kind) {
            case DISTILLATION -> CrystalnexusModBlocks.DISTILLATION_TOWER.get();
            case BOILER -> CrystalnexusModBlocks.INDUSTRIAL_BOILER.get();
            case HEAT_EXCHANGER -> CrystalnexusModBlocks.HEAT_EXCHANGER.get();
            case TURBINE -> CrystalnexusModBlocks.INDUSTRIAL_TURBINE.get();
            case CENTRIFUGE -> CrystalnexusModBlocks.INDUSTRIAL_CENTRIFUGE.get();
        };
    }

    @Override public RecipeType<IndustrialProcessRecipe> getRecipeType() { return type(kind); }
    @Override public Component getTitle() { return block(kind).getName(); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return background.getWidth(); }
    @Override public int getHeight() { return background.getHeight(); }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, IndustrialProcessRecipe recipe, IFocusGroup focuses) {
        for (int i = 0; i < recipe.inputs().size(); i++) {
            var flow = recipe.inputs().get(i);
            builder.addSlot(RecipeIngredientRole.INPUT, 16 + i * 26, 24)
                .setFluidRenderer(flow.amount(), false, 18, 36)
                .addIngredient(NeoForgeTypes.FLUID_STACK, flow.stack());
        }
        for (int i = 0; i < recipe.outputs().size(); i++) {
            var flow = recipe.outputs().get(i);
            builder.addSlot(RecipeIngredientRole.OUTPUT, 91 + i * 26, 24)
                .setFluidRenderer(flow.amount(), false, 18, 36)
                .addIngredient(NeoForgeTypes.FLUID_STACK, flow.stack());
        }
        for (int i = 0; i < recipe.itemOutputs().size(); i++)
            builder.addSlot(RecipeIngredientRole.OUTPUT, 91 + i * 26, 64)
                .addItemStack(recipe.itemOutputs().get(i));
    }

    @Override public void draw(IndustrialProcessRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, "Inputs", 16, 8, 0xff404040, false);
        graphics.drawString(font, "Outputs", 91, 8, 0xff404040, false);
        graphics.drawString(font, "→", 71, 37, 0xff404040, false);
        String rate = kind == IndustrialPlantKind.TURBINE ? recipe.energyGenerated() + " FE per rotor per tick"
            : recipe.duration() + " ticks · " + recipe.energyCost() + " FE";
        graphics.drawString(font, rate, 8, kind == IndustrialPlantKind.CENTRIFUGE ? 91 : 70, 0xff404040, false);
        if (kind == IndustrialPlantKind.DISTILLATION)
            graphics.drawString(font, "3 × 3 × 5 tower, three trays", 8, 84, 0xff404040, false);
        if (kind == IndustrialPlantKind.TURBINE)
            graphics.drawString(font, "1–8 rotors, scaled in parallel", 8, 84, 0xff404040, false);
    }
}
