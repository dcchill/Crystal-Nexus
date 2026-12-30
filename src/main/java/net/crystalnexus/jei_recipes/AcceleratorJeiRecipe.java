package net.crystalnexus.jei_recipes;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import java.util.Optional;
import com.mojang.serialization.DataResult;
import java.util.List;

public class AcceleratorJeiRecipe implements CrystalNexusRecipe {
	private final ItemStack output;
	private final List<ItemStack> additionalOutputs;
	private final NonNullList<Ingredient> recipeItems;
    private final BeamProfile beam;
    public static final int TANK_CAPACITY = 16_000;

    /** Base duration is reduced by magnet count. Fluid quantities are per completed batch. */
    public record BeamProfile(String mode, int baseTicks, int energyPerTick, int minMagnets,
                              boolean ringRequired, int coolant, Optional<FluidStack> reagent) {
        public static final BeamProfile DEFAULT = new BeamProfile("transformation", 875, 5120, 1, false, 0, Optional.empty());
        private static final Codec<FluidStack> FLUID_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.FLUID.byNameCodec().fieldOf("fluid").forGetter(FluidStack::getFluid),
            Codec.intRange(1, TANK_CAPACITY).fieldOf("amount").forGetter(FluidStack::getAmount)
        ).apply(instance, FluidStack::new));
        private static final Codec<BeamProfile> CODEC = RecordCodecBuilder.<BeamProfile>create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("mode", "transformation").forGetter(BeamProfile::mode),
            Codec.intRange(25, 12000).optionalFieldOf("base_ticks", 875).forGetter(BeamProfile::baseTicks),
            Codec.intRange(1, 1_000_000).optionalFieldOf("energy_per_tick", 5120).forGetter(BeamProfile::energyPerTick),
            Codec.intRange(1, 256).optionalFieldOf("min_magnets", 1).forGetter(BeamProfile::minMagnets),
            Codec.BOOL.optionalFieldOf("ring_required", false).forGetter(BeamProfile::ringRequired),
            Codec.intRange(0, TANK_CAPACITY).optionalFieldOf("coolant", 0).forGetter(BeamProfile::coolant),
            FLUID_CODEC.optionalFieldOf("reagent").forGetter(BeamProfile::reagent)
        ).apply(instance, BeamProfile::new)).flatXmap(profile ->
            !List.of("transformation", "separation", "synthesis", "irradiation").contains(profile.mode())
                || profile.reagent().stream().anyMatch(stack -> stack.isEmpty() || stack.is(Fluids.WATER))
                ? DataResult.error(() -> "Invalid accelerator beam profile") : DataResult.success(profile), DataResult::success);

        public int duration(int magnets) {
            return Math.max(25, (int) Math.ceil(baseTicks / (1.0 + Math.max(0, magnets - 1) * 0.25)));
        }
    }

    public BeamProfile beam() { return beam; }

	public AcceleratorJeiRecipe(ItemStack output, NonNullList<Ingredient> recipeItems) {
		this(output, List.of(), recipeItems);
	}

	public AcceleratorJeiRecipe(ItemStack output, List<ItemStack> additionalOutputs, NonNullList<Ingredient> recipeItems) {
        this(output, additionalOutputs, recipeItems, BeamProfile.DEFAULT);
    }

    public AcceleratorJeiRecipe(ItemStack output, List<ItemStack> additionalOutputs, NonNullList<Ingredient> recipeItems, BeamProfile beam) {
        this.output = output.copy();
        this.additionalOutputs = additionalOutputs.stream().map(ItemStack::copy).toList();
        this.recipeItems = recipeItems;
        this.beam = beam;
	}

	public List<ItemStack> getOutputs() {
		return additionalOutputs.isEmpty() ? List.of(output.copy()) : concatOutputs();
	}

	private List<ItemStack> concatOutputs() {
		List<ItemStack> outputs = new java.util.ArrayList<>();
		outputs.add(output.copy());
		additionalOutputs.forEach(stack -> outputs.add(stack.copy()));
		return outputs;
	}

	@Override
	public boolean matches(RecipeInput pContainer, Level pLevel) {
		return CrystalNexusRecipe.super.matches(pContainer, pLevel);
	}

	@Override
	public NonNullList<Ingredient> getIngredients() {
		return recipeItems;
	}

	@Override
	public ItemStack assemble(RecipeInput input, HolderLookup.Provider holder) {
		return output;
	}

	@Override
	public boolean canCraftInDimensions(int pWidth, int pHeight) {
		return true;
	}

	@Override
	public ItemStack getResultItem(HolderLookup.Provider provider) {
		return output.copy();
	}

	@Override
	public RecipeType<?> getType() {
		return Type.INSTANCE;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return Serializer.INSTANCE;
	}

	public static class Type implements RecipeType<AcceleratorJeiRecipe> {
		private Type() {
		}

		public static final RecipeType<AcceleratorJeiRecipe> INSTANCE = new Type();
	}

	public static class Serializer implements RecipeSerializer<AcceleratorJeiRecipe> {
		public static final Serializer INSTANCE = new Serializer();
		private static final MapCodec<AcceleratorJeiRecipe> CODEC = RecordCodecBuilder
                .<AcceleratorJeiRecipe>mapCodec(builder -> builder.group(ItemStack.STRICT_CODEC.fieldOf("output").forGetter(recipe -> recipe.output), ItemStack.STRICT_CODEC.listOf().optionalFieldOf("additional_outputs", List.of()).forGetter(recipe -> recipe.additionalOutputs), Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").flatXmap(ingredients -> {
					Ingredient[] aingredient = ingredients.toArray(Ingredient[]::new);
					if (aingredient.length == 0 || aingredient.length > 4) {
						return DataResult.error(() -> "Accelerator recipes require one to four ingredients");
					} else {
						return DataResult.success(NonNullList.of(Ingredient.EMPTY, aingredient));
					}
				}, DataResult::success).forGetter(recipe -> recipe.recipeItems),
                    BeamProfile.CODEC.optionalFieldOf("beam", BeamProfile.DEFAULT).forGetter(AcceleratorJeiRecipe::beam))
                    .apply(builder, AcceleratorJeiRecipe::new)).flatXmap(recipe -> recipe.getOutputs().size() <= 4
                        && recipe.getOutputs().stream().allMatch(stack -> !stack.isEmpty() && stack.getCount() <= stack.getMaxStackSize())
                        ? DataResult.success(recipe) : DataResult.error(() -> "Accelerator recipes support up to four legal item outputs"), DataResult::success);
		public static final StreamCodec<RegistryFriendlyByteBuf, AcceleratorJeiRecipe> STREAM_CODEC = StreamCodec.of(Serializer::toNetwork, Serializer::fromNetwork);

		@Override
		public MapCodec<AcceleratorJeiRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, AcceleratorJeiRecipe> streamCodec() {
			return STREAM_CODEC;
		}

		private static AcceleratorJeiRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
            int count = buf.readVarInt();
            if (count < 1 || count > 4) throw new IllegalArgumentException("Invalid accelerator input count");
            NonNullList<Ingredient> inputs = NonNullList.withSize(count, Ingredient.EMPTY);
			inputs.replaceAll(ingredients -> Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
			ItemStack output = ItemStack.STREAM_CODEC.decode(buf);
			List<ItemStack> additional = new java.util.ArrayList<>();
            int extra = buf.readVarInt();
            if (extra < 0 || extra > 3) throw new IllegalArgumentException("Invalid accelerator output count");
            for (int i = 0; i < extra; i++) additional.add(ItemStack.STREAM_CODEC.decode(buf));
            BeamProfile beam = new BeamProfile(buf.readUtf(32), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readBoolean(), buf.readVarInt(), buf.readBoolean() ? Optional.of(FluidStack.STREAM_CODEC.decode(buf)) : Optional.empty());
            return new AcceleratorJeiRecipe(output, additional, inputs, beam);
		}

		private static void toNetwork(RegistryFriendlyByteBuf buf, AcceleratorJeiRecipe recipe) {
			buf.writeVarInt(recipe.getIngredients().size());
            for (Ingredient ingredient : recipe.getIngredients())
                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
			ItemStack.STREAM_CODEC.encode(buf, recipe.getResultItem(null));
			buf.writeVarInt(recipe.additionalOutputs.size());
            for (ItemStack output : recipe.additionalOutputs) ItemStack.STREAM_CODEC.encode(buf, output);
            BeamProfile beam = recipe.beam;
            buf.writeUtf(beam.mode(), 32);
            buf.writeVarInt(beam.baseTicks());
            buf.writeVarInt(beam.energyPerTick());
            buf.writeVarInt(beam.minMagnets());
            buf.writeBoolean(beam.ringRequired());
            buf.writeVarInt(beam.coolant());
            buf.writeBoolean(beam.reagent().isPresent());
            beam.reagent().ifPresent(stack -> FluidStack.STREAM_CODEC.encode(buf, stack));
		}
	}
}
