package net.crystalnexus.jei_recipes;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;

import net.crystalnexus.config.CrystalnexusConfig;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;

import java.util.ArrayList;
import java.util.List;

public class MatterTransmutationRecipe implements CrystalNexusRecipe {
	private static final ResourceLocation ZERO_POINT_ID = ResourceLocation.fromNamespaceAndPath("crystalnexus", "zero_point");
	private static final ResourceLocation ZERO_POINT_CORE_ID = ResourceLocation.fromNamespaceAndPath("crystalnexus", "zero_point_core");

	private final ItemStack output;
	private final NonNullList<Ingredient> ingredients;
	private final List<Integer> integers;
    private final int energyCost;
    private final int duration;
    public static final int SLOTS = 8;
    public static final int MAX_ENERGY = 1_000_000_000;

    public int energyCost() { return Math.max(energyCost, CrystalnexusConfig.MACHINES.MATTER_TRANSMUTATION_PROCESS.energyPerCraft()); }
    public int duration() { return duration == 0 ? CrystalnexusConfig.MACHINES.MATTER_TRANSMUTATION_PROCESS.ticksPerCraft() : duration; }

    public boolean emptySlot(int index) {
        Ingredient ingredient = ingredients.get(index);
        ItemStack[] choices = ingredient.getItems();
        return ingredient.isEmpty() || choices.length > 0 && java.util.Arrays.stream(choices).allMatch(ItemStack::isEmpty);
    }

	

	public MatterTransmutationRecipe(ItemStack output,
	                                 NonNullList<Ingredient> ingredients,
	                                 List<Integer> integers) {
        this(output, ingredients, integers, 0, 0);
    }

    public MatterTransmutationRecipe(ItemStack output, NonNullList<Ingredient> ingredients, List<Integer> integers,
                                     int energyCost, int duration) {
        this.output = output.copy();
        this.ingredients = ingredients;
        this.energyCost = energyCost;
        this.duration = duration;

		
		int size = ingredients.size();
		List<Integer> normalized = new ArrayList<>(size);
		for (int i = 0; i < size; i++) {
			int v = (integers != null && i < integers.size())
				? Math.max(1, integers.get(i))
				: 1;
			normalized.add(v);
		}
		this.integers = normalized;
	}


	@Override
	public int getInputCount(int index) {
		if (index < 0 || index >= integers.size()) return 1;
        return emptySlot(index) ? 0 : Math.max(1, integers.get(index));
	}

	public List<Integer> integers() {
		return integers;
	}

	public boolean isEnabledByConfig() {
		ResourceLocation outputId = BuiltInRegistries.ITEM.getKey(output.getItem());
		if (ZERO_POINT_ID.equals(outputId)) {
			return CrystalnexusConfig.RECIPES.enableZeroPointBlockRecipe();
		}
		if (ZERO_POINT_CORE_ID.equals(outputId)) {
			return CrystalnexusConfig.RECIPES.enableZeroPointCoreRecipe();
		}
		return true;
	}

	@Override
	public NonNullList<Ingredient> getIngredients() {
		return ingredients;
	}


	@Override
	public boolean matches(RecipeInput input, Level level) {
		return CrystalNexusRecipe.super.matches(input, level);
	}

	@Override
	public ItemStack assemble(RecipeInput input, HolderLookup.Provider provider) {
		return output.copy();
	}

	@Override
	public boolean canCraftInDimensions(int w, int h) {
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


	public static class Type implements RecipeType<MatterTransmutationRecipe> {
		public static final Type INSTANCE = new Type();
	}


	public static class Serializer implements RecipeSerializer<MatterTransmutationRecipe> {

		public static final Serializer INSTANCE = new Serializer();

		private static final MapCodec<MatterTransmutationRecipe> CODEC =
			RecordCodecBuilder.<MatterTransmutationRecipe>mapCodec(builder -> builder.group(

				ItemStack.STRICT_CODEC.fieldOf("output")
					.forGetter(r -> r.output),

				Ingredient.CODEC.listOf().fieldOf("ingredients")
					.flatXmap(list -> {
						if (list.size() != SLOTS)
                            return DataResult.error(() -> "Transmutation requires exactly eight ring positions");
						return DataResult.success(
							NonNullList.of(Ingredient.EMPTY,
								list.toArray(Ingredient[]::new))
						);
					}, DataResult::success)
					.forGetter(r -> r.ingredients),

				Codec.intRange(0, 64).listOf()
					.optionalFieldOf("integers", List.of())
                    .forGetter(r -> r.integers),
                Codec.intRange(0, MAX_ENERGY).optionalFieldOf("energy_cost", 0).forGetter(r -> r.energyCost),
                Codec.intRange(0, 12000).optionalFieldOf("duration", 0).forGetter(r -> r.duration)
            ).apply(builder, MatterTransmutationRecipe::new)).flatXmap(recipe ->
                recipe.output.getCount() <= recipe.output.getMaxStackSize()
                    ? DataResult.success(recipe) : DataResult.error(() -> "Transmutation output exceeds stack size"), DataResult::success);

		public static final StreamCodec<RegistryFriendlyByteBuf, MatterTransmutationRecipe>
			STREAM_CODEC = StreamCodec.of(Serializer::toNetwork, Serializer::fromNetwork);

		@Override
		public MapCodec<MatterTransmutationRecipe> codec() {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, MatterTransmutationRecipe> streamCodec() {
			return STREAM_CODEC;
		}

		private static MatterTransmutationRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
            int size = buf.readVarInt();
            if (size != SLOTS) throw new IllegalArgumentException("Invalid transmutation ring size");

			NonNullList<Ingredient> inputs =
				NonNullList.withSize(size, Ingredient.EMPTY);
			for (int i = 0; i < size; i++) {
				inputs.set(i, Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
			}

			List<Integer> ints = new ArrayList<>(size);
			for (int i = 0; i < size; i++) {
				ints.add(Math.max(1, buf.readVarInt()));
			}

			ItemStack output = ItemStack.STREAM_CODEC.decode(buf);
            return new MatterTransmutationRecipe(output, inputs, ints, buf.readVarInt(), buf.readVarInt());
		}

		private static void toNetwork(RegistryFriendlyByteBuf buf, MatterTransmutationRecipe recipe) {
			buf.writeVarInt(recipe.ingredients.size());

			for (Ingredient ing : recipe.ingredients) {
				ItemStack[] items = ing.getItems();
				if (ing.isEmpty() || items.length == 0 || items[0].getItem() == Items.AIR) {
					Ingredient.CONTENTS_STREAM_CODEC.encode(buf, Ingredient.EMPTY);
				} else {
					Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ing);
				}
			}

			for (int i = 0; i < recipe.ingredients.size(); i++) {
				buf.writeVarInt(recipe.getInputCount(i));
			}

            ItemStack.STREAM_CODEC.encode(buf, recipe.output);
            buf.writeVarInt(recipe.energyCost);
            buf.writeVarInt(recipe.duration);
		}
	}
}
