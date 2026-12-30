package net.crystalnexus.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.crystalnexus.jei_recipes.CrystalNexusRecipe;
import net.crystalnexus.processing.IndustrialPlantKind;
import net.crystalnexus.util.FluidIngredientHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.crystalnexus.init.CrystalnexusModDataComponents;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import java.util.Optional;

/** Fluid quantities are per operation, or per rotor per tick for a turbine. */
public record IndustrialProcessRecipe(IndustrialPlantKind plant, List<Flow> inputs, List<Flow> outputs,
                                      int duration, int energyCost, int energyGenerated, List<ItemStack> itemOutputs) implements CrystalNexusRecipe {
    public static final int MAX_FLUID_AMOUNT = 16_000;

    public record Flow(Fluid fluid, int amount, Optional<ResourceLocation> material) {
        public Flow(Fluid fluid, int amount) { this(fluid, amount, Optional.empty()); }
        private static final Codec<Flow> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.FLUID.byNameCodec().fieldOf("fluid").forGetter(Flow::fluid),
            Codec.intRange(1, MAX_FLUID_AMOUNT).fieldOf("amount").forGetter(Flow::amount),
            ResourceLocation.CODEC.optionalFieldOf("material").forGetter(Flow::material)
        ).apply(instance, Flow::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, Flow> STREAM_CODEC = StreamCodec.of(
            (buf, flow) -> {
                buf.writeResourceLocation(BuiltInRegistries.FLUID.getKey(flow.fluid));
                buf.writeVarInt(flow.amount);
                buf.writeBoolean(flow.material.isPresent());
                flow.material.ifPresent(buf::writeResourceLocation);
            }, buf -> new Flow(BuiltInRegistries.FLUID.get(buf.readResourceLocation()), buf.readVarInt(),
                buf.readBoolean() ? Optional.of(buf.readResourceLocation()) : Optional.empty()));
        public FluidStack stack() {
            FluidStack stack = new FluidStack(fluid, amount);
            material.ifPresent(id -> stack.set(CrystalnexusModDataComponents.MATERIAL.get(), id));
            return stack;
        }
        public boolean matches(FluidStack stack) {
            return !stack.isEmpty() && FluidIngredientHelper.matches(stack, fluid)
                && (material.isEmpty() || material.equals(Optional.ofNullable(stack.get(CrystalnexusModDataComponents.MATERIAL.get()))));
        }
    }

    public IndustrialProcessRecipe {
        inputs = List.copyOf(inputs);
        outputs = List.copyOf(outputs);
        itemOutputs = itemOutputs.stream().map(ItemStack::copy).toList();
    }

    public IndustrialProcessRecipe(IndustrialPlantKind plant, List<Flow> inputs, List<Flow> outputs,
                                   int duration, int energyCost, int energyGenerated) {
        this(plant, inputs, outputs, duration, energyCost, energyGenerated, List.of());
    }

    private static DataResult<IndustrialProcessRecipe> validate(IndustrialProcessRecipe r) {
        boolean turbine = r.plant == IndustrialPlantKind.TURBINE;
        if (r.inputs.size() != r.plant.inputs() || r.outputs.size() != r.plant.outputs()
            || r.inputs.stream().anyMatch(flow -> flow.fluid == Fluids.EMPTY)
            || r.outputs.stream().anyMatch(flow -> flow.fluid == Fluids.EMPTY)
            || r.itemOutputs.size() > r.plant.itemOutputs()
            || r.itemOutputs.stream().anyMatch(stack -> stack.isEmpty() || stack.getCount() > stack.getMaxStackSize())
            || (r.plant == IndustrialPlantKind.CENTRIFUGE && (r.itemOutputs.isEmpty() || r.energyCost <= 0))
            || (turbine ? r.duration != 1 || r.energyCost != 0 || r.energyGenerated <= 0
                : r.energyGenerated != 0)) {
            return DataResult.error(() -> "Invalid industrial process inputs, outputs, or energy configuration for " + r.plant);
        }
        return DataResult.success(r);
    }

    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return itemOutputs.isEmpty() ? ItemStack.EMPTY : itemOutputs.getFirst().copy(); }
    @Override public ItemStack assemble(net.minecraft.world.item.crafting.RecipeInput input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }
    @Override public boolean canCraftInDimensions(int width, int height) { return false; }
    @Override public RecipeType<?> getType() { return Type.INSTANCE; }
    @Override public RecipeSerializer<?> getSerializer() { return Serializer.INSTANCE; }

    public static final class Type implements RecipeType<IndustrialProcessRecipe> {
        public static final Type INSTANCE = new Type();
        private Type() {}
    }

    public static final class Serializer implements RecipeSerializer<IndustrialProcessRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        private static final MapCodec<IndustrialProcessRecipe> CODEC = RecordCodecBuilder.<IndustrialProcessRecipe>mapCodec(instance -> instance.group(
            StringRepresentable.fromEnum(IndustrialPlantKind::values).fieldOf("plant").forGetter(IndustrialProcessRecipe::plant),
            Flow.CODEC.listOf().fieldOf("inputs").forGetter(IndustrialProcessRecipe::inputs),
            Flow.CODEC.listOf().fieldOf("outputs").forGetter(IndustrialProcessRecipe::outputs),
            Codec.intRange(1, 12000).fieldOf("duration").forGetter(IndustrialProcessRecipe::duration),
            Codec.intRange(0, 10_000_000).optionalFieldOf("energy_cost", 0).forGetter(IndustrialProcessRecipe::energyCost),
            Codec.intRange(0, 1_000_000).optionalFieldOf("energy_generated", 0).forGetter(IndustrialProcessRecipe::energyGenerated),
            ItemStack.STRICT_CODEC.listOf().optionalFieldOf("item_outputs", List.of()).forGetter(IndustrialProcessRecipe::itemOutputs)
        ).apply(instance, IndustrialProcessRecipe::new)).flatXmap(IndustrialProcessRecipe::validate, DataResult::success);
        private static final StreamCodec<RegistryFriendlyByteBuf, IndustrialProcessRecipe> STREAM_CODEC = StreamCodec.of(
            (buf, recipe) -> {
                buf.writeEnum(recipe.plant);
                recipe.inputs.forEach(flow -> Flow.STREAM_CODEC.encode(buf, flow));
                recipe.outputs.forEach(flow -> Flow.STREAM_CODEC.encode(buf, flow));
                buf.writeVarInt(recipe.duration);
                buf.writeVarInt(recipe.energyCost);
                buf.writeVarInt(recipe.energyGenerated);
                buf.writeVarInt(recipe.itemOutputs.size());
                recipe.itemOutputs.forEach(stack -> ItemStack.STREAM_CODEC.encode(buf, stack));
            }, buf -> {
                IndustrialPlantKind plant = buf.readEnum(IndustrialPlantKind.class);
                List<Flow> inputs = java.util.stream.IntStream.range(0, plant.inputs())
                    .mapToObj(i -> Flow.STREAM_CODEC.decode(buf)).toList();
                List<Flow> outputs = java.util.stream.IntStream.range(0, plant.outputs())
                    .mapToObj(i -> Flow.STREAM_CODEC.decode(buf)).toList();
                int duration = buf.readVarInt(), cost = buf.readVarInt(), generated = buf.readVarInt();
                int count = buf.readVarInt();
                if (count < 0 || count > plant.itemOutputs()) throw new IllegalArgumentException("Invalid industrial item output count");
                List<ItemStack> items = java.util.stream.IntStream.range(0, count)
                    .mapToObj(i -> ItemStack.STREAM_CODEC.decode(buf)).toList();
                return validate(new IndustrialProcessRecipe(plant, inputs, outputs, duration, cost, generated, items)).getOrThrow();
            });
        @Override public MapCodec<IndustrialProcessRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, IndustrialProcessRecipe> streamCodec() { return STREAM_CODEC; }
    }
}
