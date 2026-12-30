package net.crystalnexus.block.entity;

import net.crystalnexus.block.IndustrialPlantBlock;
import net.crystalnexus.energy.GeneratorEnergyStorage;
import net.crystalnexus.energy.ProcessEnergyStorage;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.multiblock.IndustrialPlantStructure;
import net.crystalnexus.multiblock.MultiblockPortTarget;
import net.crystalnexus.processing.IndustrialPlantKind;
import net.crystalnexus.recipe.IndustrialProcessRecipe;
import net.crystalnexus.util.DirectionalFluidHandler;
import net.crystalnexus.util.MachineSync;
import net.crystalnexus.world.inventory.IndustrialPlantMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import javax.annotation.Nullable;
import java.util.List;

public final class IndustrialPlantBlockEntity extends BlockEntity implements MenuProvider, MultiblockPortTarget {
    public static final int TANK_CAPACITY = IndustrialProcessRecipe.MAX_FLUID_AMOUNT;
    public static final int ENERGY_CAPACITY = 4_000_000;
    private static final int VALIDATION_INTERVAL = 20;

    private final IndustrialPlantKind kind;
    private final MachineSync sync = new MachineSync(this);
    private final FluidTank[] inputs;
    private final FluidTank[] outputs;
    private final ItemStackHandler products;
    private final IFluidHandler combined;
    private final IFluidHandler inputView;
    private final IFluidHandler[] outputViews;
    private final ProcessEnergyStorage energyInput = new ProcessEnergyStorage(ENERGY_CAPACITY,
        131_072, 0, sync::dataChanged);
    private final GeneratorEnergyStorage energyOutput = new GeneratorEnergyStorage(ENERGY_CAPACITY,
        131_072, sync::dataChanged);
    private IndustrialPlantStructure.Layout layout = IndustrialPlantStructure.Layout.invalid("Incomplete structure");
    private boolean formed;
    private int sections;
    private int validationDelay;
    private int progress;
    private int duration = 1;
    private int lastOutput;
    private String status = "Incomplete structure";
    @Nullable private ResourceLocation activeRecipe;

    public IndustrialPlantBlockEntity(BlockPos pos, BlockState state) {
        super(CrystalnexusModBlockEntities.INDUSTRIAL_PLANT.get(), pos, state);
        kind = ((IndustrialPlantBlock) state.getBlock()).kind();
        inputs = new FluidTank[kind.inputs()];
        outputs = new FluidTank[kind.outputs()];
        products = new ItemStackHandler(kind.itemOutputs()) {
            @Override public boolean isItemValid(int slot, ItemStack stack) { return false; }
            @Override protected void onContentsChanged(int slot) { sync.changed(); }
        };
        for (int i = 0; i < inputs.length; i++) {
            int slot = i;
            inputs[i] = tank(stack -> acceptsInput(slot, stack));
        }
        for (int i = 0; i < outputs.length; i++) outputs[i] = tank(stack -> true);
        combined = new PlantFluidHandler();
        inputView = DirectionalFluidHandler.input(combined);
        outputViews = new IFluidHandler[outputs.length];
        for (int i = 0; i < outputs.length; i++) outputViews[i] = DirectionalFluidHandler.output(outputs[i]);
        if (!kind.multiblock()) {
            layout = IndustrialPlantStructure.Layout.singleBlock();
            formed = true;
            sections = 1;
            status = "Ready";
        }
    }

    private FluidTank tank(java.util.function.Predicate<FluidStack> validator) {
        return new FluidTank(TANK_CAPACITY, validator) {
            @Override protected void onContentsChanged() { sync.dataChanged(); }
        };
    }

    private List<RecipeHolder<IndustrialProcessRecipe>> recipes() {
        if (level == null) return List.of();
        return level.getRecipeManager().getAllRecipesFor(IndustrialProcessRecipe.Type.INSTANCE).stream()
            .filter(holder -> holder.value().plant() == kind)
            .sorted(java.util.Comparator.comparing(holder -> holder.id().toString())).toList();
    }

    private boolean acceptsInput(int slot, FluidStack stack) {
        if (level == null) return !stack.isEmpty(); // Saved tanks load before a level is assigned.
        return recipes().stream().anyMatch(holder -> holder.value().inputs().get(slot).matches(stack));
    }

    public IndustrialPlantKind kind() { return kind; }
    public FluidTank inputTank(int index) { return inputs[index]; }
    public FluidTank outputTank(int index) { return outputs[index]; }
    public ProcessEnergyStorage processEnergy() { return energyInput; }
    public GeneratorEnergyStorage generatedEnergy() { return energyOutput; }
    public boolean isFormed() { return formed; }
    public int sections() { return sections; }
    public int progress() { return progress; }
    public int duration() { return duration; }
    public int lastOutput() { return lastOutput; }
    public ItemStackHandler products() { return products; }
    public String status() { return status; }

    public Direction facing() { return getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING); }

    @Nullable public IFluidHandler fluidHandler(@Nullable Direction side) {
        if (kind.multiblock()) return null; // Multiblocks use their validated hatches.
        if (side == null) return combined;
        if (side == facing().getCounterClockWise()) return outputViews[0];
        if (side == facing().getClockWise() && outputs.length > 1) return outputViews[1];
        return inputView;
    }

    @Nullable public IEnergyStorage energyHandler() {
        return kind == IndustrialPlantKind.HEAT_EXCHANGER || kind == IndustrialPlantKind.CENTRIFUGE ? energyInput : null;
    }

    public boolean validateStructureNow() {
        if (!(level instanceof ServerLevel server)) return false;
        var next = IndustrialPlantStructure.validate(server, worldPosition, facing(), kind);
        validationDelay = VALIDATION_INTERVAL;
        if (!layout.equals(next)) {
            unbind(layout);
            layout = next;
            formed = layout.formed();
            sections = layout.sections();
            sync.changed();
        }
        // Rebind an identical replacement hatch or a hatch recreated after chunk loading.
        bind(layout);
        if (!layout.formed()) {
            formed = false;
            sections = 0;
            resetRecipe();
            updateStatus(layout.status(), 0, false);
        } else if (!formed) {
            formed = true;
            sections = layout.sections();
            sync.changed();
        }
        return layout.formed();
    }

    private void bind(IndustrialPlantStructure.Layout structure) {
        if (level == null || !structure.formed()) return;
        structure.fluidInputs().forEach(pos -> {
            if (level.getBlockEntity(pos) instanceof MachineFluidInputBlockEntity port) port.bindController(worldPosition);
        });
        structure.fluidOutputs().keySet().forEach(pos -> {
            if (level.getBlockEntity(pos) instanceof MultiblockFluidOutputBlockEntity port) port.bindController(worldPosition);
        });
        structure.energyInputs().forEach(pos -> {
            if (level.getBlockEntity(pos) instanceof MachineEnergyInputBlockEntity port) port.bindController(worldPosition);
        });
        structure.energyOutputs().forEach(pos -> {
            if (level.getBlockEntity(pos) instanceof MachineEnergyOutputBlockEntity port) port.bindController(worldPosition);
        });
    }

    private void unbind(IndustrialPlantStructure.Layout structure) {
        if (level == null) return;
        structure.fluidInputs().forEach(pos -> {
            if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof MachineFluidInputBlockEntity port) port.unbindController(worldPosition);
        });
        structure.fluidOutputs().keySet().forEach(pos -> {
            if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof MultiblockFluidOutputBlockEntity port) port.unbindController(worldPosition);
        });
        structure.energyInputs().forEach(pos -> {
            if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof MachineEnergyInputBlockEntity port) port.unbindController(worldPosition);
        });
        structure.energyOutputs().forEach(pos -> {
            if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof MachineEnergyOutputBlockEntity port) port.unbindController(worldPosition);
        });
    }

    public void serverTick() {
        if (!(level instanceof ServerLevel server)) return;
        sync.tick();
        if (validationDelay-- <= 0) validateStructureNow();
        if (!layout.formed()) return;

        // Recheck the actual structure before committing work. A broken rotor or cap
        // cannot generate power until the next scheduled shape refresh.
        if (kind == IndustrialPlantKind.TURBINE && !validateStructureNow()) return;
        for (BlockPos pos : layout.energyOutputs()) {
            if (server.getBlockEntity(pos) instanceof MachineEnergyOutputBlockEntity output) output.pushEnergy();
        }

        if (net.crystalnexus.util.MachineMaintenance.due(this)) {
            updateStatus("Maintenance required", 0, false);
            return;
        }
        var holder = recipes().stream().filter(candidate -> hasInputs(candidate.value())).findFirst().orElse(null);
        if (holder == null) {
            resetRecipe();
            updateStatus("Waiting for inputs", 0, false);
            return;
        }
        IndustrialProcessRecipe recipe = holder.value();
        if (!holder.id().equals(activeRecipe) || duration != recipe.duration()) {
            activeRecipe = holder.id();
            progress = 0;
            duration = recipe.duration();
            sync.dataChanged();
        }
        int batches = affordableBatches(recipe);
        if (batches <= 0) {
            String blocked = energyInput.getEnergyStored() < recipe.energyCost() ? "Insufficient FE"
                : energyOutput.getMaxEnergyStored() - energyOutput.getEnergyStored() < recipe.energyGenerated()
                    ? "Energy buffer full" : !itemsFit(recipe) ? "Item output full" : "Fluid output full";
            updateStatus(blocked, 0, false);
            return;
        }
        if (++progress < duration) {
            sync.dataChanged();
            updateStatus("Processing", 0, true);
            return;
        }
        if (kind == IndustrialPlantKind.DISTILLATION && !validateStructureNow()) return;
        if (!energyInput.consume(recipe.energyCost() * batches)) return;
        for (int i = 0; i < inputs.length; i++) inputs[i].drain(recipe.inputs().get(i).amount() * batches, IFluidHandler.FluidAction.EXECUTE);
        for (int i = 0; i < outputs.length; i++) {
            FluidStack product = recipe.outputs().get(i).stack();
            product.setAmount(product.getAmount() * batches);
            outputs[i].fill(product, IFluidHandler.FluidAction.EXECUTE);
        }
        for (int i = 0; i < recipe.itemOutputs().size(); i++) {
            ItemStack product = recipe.itemOutputs().get(i);
            products.setStackInSlot(i, product.copyWithCount(products.getStackInSlot(i).getCount() + product.getCount() * batches));
        }
        int generated = energyOutput.generateEnergy(recipe.energyGenerated() * batches, false);
        net.crystalnexus.util.MachineMaintenance.recordWork(this, Math.max((long) recipe.energyCost() * batches, 4096L * duration * batches));
        progress = 0;
        sync.dataChanged();
        updateStatus(kind == IndustrialPlantKind.TURBINE ? "Generating" : "Processing", generated, true);
    }

    private boolean hasInputs(IndustrialProcessRecipe recipe) {
        for (int i = 0; i < inputs.length; i++) {
            var required = recipe.inputs().get(i);
            if (!required.matches(inputs[i].getFluid()) || inputs[i].getFluidAmount() < required.amount()) return false;
        }
        return true;
    }

    private boolean itemsFit(IndustrialProcessRecipe recipe) {
        for (int i = 0; i < recipe.itemOutputs().size(); i++) {
            ItemStack result = recipe.itemOutputs().get(i);
            ItemStack current = products.getStackInSlot(i);
            if ((!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, result))
                    || current.getCount() + result.getCount() > Math.min(result.getMaxStackSize(), products.getSlotLimit(i)))
                return false;
        }
        return true;
    }

    private int affordableBatches(IndustrialProcessRecipe recipe) {
        if (!itemsFit(recipe)) return 0;
        int batches = kind == IndustrialPlantKind.TURBINE ? layout.sections() : 1;
        for (int i = 0; i < inputs.length; i++)
            batches = Math.min(batches, inputs[i].getFluidAmount() / recipe.inputs().get(i).amount());
        for (int i = 0; i < outputs.length; i++) {
            FluidStack product = recipe.outputs().get(i).stack();
            product.setAmount(product.getAmount() * batches);
            int accepted = outputs[i].fill(product, IFluidHandler.FluidAction.SIMULATE);
            batches = Math.min(batches, accepted / recipe.outputs().get(i).amount());
        }
        if (recipe.energyCost() > 0) batches = Math.min(batches, energyInput.getEnergyStored() / recipe.energyCost());
        if (recipe.energyGenerated() > 0) batches = Math.min(batches,
            (energyOutput.getMaxEnergyStored() - energyOutput.getEnergyStored()) / recipe.energyGenerated());
        return batches;
    }

    private void resetRecipe() {
        if (progress != 0 || activeRecipe != null) {
            progress = 0;
            activeRecipe = null;
            duration = 1;
            sync.dataChanged();
        }
    }

    private void updateStatus(String message, int output, boolean running) {
        if (!status.equals(message) || lastOutput != output) {
            status = message;
            lastOutput = output;
            sync.dataChanged();
        }
        if (level != null && getBlockState().getValue(BlockStateProperties.LIT) != running)
            level.setBlock(worldPosition, getBlockState().setValue(BlockStateProperties.LIT, running), 2);
    }

    @Override public boolean acceptsMultiblockPort(BlockPos pos) { return layout.accepts(pos); }
    @Override public IFluidHandler multiblockFluidInput() { return inputView; }
    @Override @Nullable public IFluidHandler multiblockFluidOutput(BlockPos pos) {
        Integer tank = layout.fluidOutputs().get(pos);
        return tank == null ? null : outputViews[tank];
    }
    @Override @Nullable public IEnergyStorage multiblockEnergyInput() {
        return kind == IndustrialPlantKind.DISTILLATION ? energyInput : null;
    }
    @Override @Nullable public IEnergyStorage multiblockEnergyOutput() {
        return kind == IndustrialPlantKind.TURBINE ? energyOutput : null;
    }

    public void onControllerRemoved() {
        unbind(layout);
        layout = IndustrialPlantStructure.Layout.invalid("Removed");
        formed = false;
    }

    @Override public void setRemoved() {
        if (level != null && !level.isClientSide) onControllerRemoved();
        super.setRemoved();
    }

    @Override public Component getDisplayName() { return Component.translatable(getBlockState().getBlock().getDescriptionId()); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new IndustrialPlantMenu(id, inventory, this);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        for (int i = 0; i < inputs.length; i++) inputs[i].readFromNBT(registries, tag.getCompound("input" + i));
        for (int i = 0; i < outputs.length; i++) outputs[i].readFromNBT(registries, tag.getCompound("output" + i));
        if (kind.itemOutputs() > 0 && tag.contains("products")) products.deserializeNBT(registries, tag.getCompound("products"));
        if (tag.get("energyInput") instanceof IntTag value) energyInput.deserializeNBT(registries, value);
        if (tag.get("energyOutput") instanceof IntTag value) energyOutput.deserializeNBT(registries, value);
        progress = tag.getInt("progress");
        duration = Math.max(1, tag.getInt("duration"));
        activeRecipe = ResourceLocation.tryParse(tag.getString("recipe"));
        formed = tag.getBoolean("formed");
        sections = tag.getInt("sections");
        lastOutput = tag.getInt("lastOutput");
        status = tag.contains("status") ? tag.getString("status") : "Incomplete structure";
        validationDelay = 0;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        for (int i = 0; i < inputs.length; i++) tag.put("input" + i, inputs[i].writeToNBT(registries, new CompoundTag()));
        for (int i = 0; i < outputs.length; i++) tag.put("output" + i, outputs[i].writeToNBT(registries, new CompoundTag()));
        if (kind.itemOutputs() > 0) tag.put("products", products.serializeNBT(registries));
        tag.put("energyInput", energyInput.serializeNBT(registries));
        tag.put("energyOutput", energyOutput.serializeNBT(registries));
        tag.putInt("progress", progress);
        tag.putInt("duration", duration);
        if (activeRecipe != null) tag.putString("recipe", activeRecipe.toString());
        tag.putBoolean("formed", formed);
        tag.putInt("sections", sections);
        tag.putInt("lastOutput", lastOutput);
        tag.putString("status", status);
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveWithFullMetadata(registries); }

    private final class PlantFluidHandler implements IFluidHandler {
        @Override public int getTanks() { return inputs.length + outputs.length; }

        @Override public FluidStack getFluidInTank(int index) {
            if (index < 0 || index >= getTanks()) return FluidStack.EMPTY;
            return (index < inputs.length ? inputs[index] : outputs[index - inputs.length]).getFluid().copy();
        }

        @Override public int getTankCapacity(int index) {
            return index >= 0 && index < getTanks() ? TANK_CAPACITY : 0;
        }

        @Override public boolean isFluidValid(int index, FluidStack stack) {
            return index >= 0 && index < inputs.length && inputs[index].isFluidValid(stack);
        }

        @Override public int fill(FluidStack resource, FluidAction action) {
            for (FluidTank input : inputs) {
                if (!input.isEmpty() && FluidStack.isSameFluidSameComponents(input.getFluid(), resource))
                    return input.fill(resource, action);
            }
            for (FluidTank input : inputs) {
                if (input.isEmpty() && input.isFluidValid(resource)) return input.fill(resource, action);
            }
            return 0;
        }

        @Override public FluidStack drain(FluidStack resource, FluidAction action) {
            for (FluidTank output : outputs) {
                FluidStack drained = output.drain(resource, action);
                if (!drained.isEmpty()) return drained;
            }
            return FluidStack.EMPTY;
        }

        @Override public FluidStack drain(int amount, FluidAction action) {
            for (FluidTank output : outputs) {
                FluidStack drained = output.drain(amount, action);
                if (!drained.isEmpty()) return drained;
            }
            return FluidStack.EMPTY;
        }
    }
}
