package net.crystalnexus.extraction;

import java.util.Locale;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.util.MachineSync;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** Independent fresh and used mud tanks; a completed wet cycle moves fluid exactly once. */
public final class DrillingFluidCircuit {
    public static final int CAPACITY = 8_000;
    public static final int SAMPLES_REQUIRED = 16;
    private final MachineSync sync;
    private final FluidTank fresh;
    private final FluidTank spent;
    private int wetSamples;

    public DrillingFluidCircuit(MachineSync sync) {
        this.sync = sync;
        fresh = new FluidTank(CAPACITY, stack -> stack.is(CrystalnexusModFluids.DRILLING_MUD.get())) {
            @Override protected void onContentsChanged() { sync.changed(); }
        };
        spent = new FluidTank(CAPACITY, stack -> stack.is(CrystalnexusModFluids.SPENT_DRILLING_MUD.get())
                || stack.is(CrystalnexusModFluids.RADIOACTIVE_SLURRY.get())) {
            @Override protected void onContentsChanged() { sync.changed(); }
        };
    }

    public FluidTank fresh() { return fresh; }
    public FluidTank spent() { return spent; }
    public int wetSamples() { return wetSamples; }
    private FluidStack returnFluid(int amount, boolean radioactive) {
        return new FluidStack(radioactive ? CrystalnexusModFluids.RADIOACTIVE_SLURRY.get()
            : CrystalnexusModFluids.SPENT_DRILLING_MUD.get(), amount);
    }
    public boolean ready(int amount, boolean radioactive) {
        return amount > 0 && fresh.getFluidAmount() >= amount
            && spent.fill(returnFluid(amount, radioactive), IFluidHandler.FluidAction.SIMULATE) == amount;
    }

    public void recordCycle(int amount, boolean radioactive) {
        if (!ready(amount, radioactive)) return;
        fresh.drain(amount, IFluidHandler.FluidAction.EXECUTE);
        spent.fill(returnFluid(amount, radioactive), IFluidHandler.FluidAction.EXECUTE);
        wetSamples = Math.min(SAMPLES_REQUIRED, wetSamples + 1);
        sync.changed();
    }

    public boolean claim() {
        if (wetSamples < SAMPLES_REQUIRED) return false;
        wetSamples = 0;
        sync.changed();
        return true;
    }

    public String status() {
        return String.format(Locale.ROOT, "Mud %,d in / %,d return mB · survey %d/%d",
            fresh.getFluidAmount(), spent.getFluidAmount(), wetSamples, SAMPLES_REQUIRED);
    }

    public ItemInteractionResult usePaper(ItemStack stack, Level level, Player player) {
        if (!stack.is(Items.PAPER)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide()) {
            if (claim()) {
                stack.consume(1, player);
                ItemStack report = new ItemStack(CrystalnexusModItems.GEOTECHNICAL_RESEARCH_REPORT.get());
                if (!player.addItem(report)) player.drop(report, false);
                player.displayClientMessage(Component.literal("Geotechnical research report recorded"), true);
            } else player.displayClientMessage(Component.literal(status()), true);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    public IFluidHandler handler(@Nullable FluidTank product, @Nullable Direction side) {
        return new IFluidHandler() {
            private FluidTank tank(int index) {
                if (product != null) {
                    if (index == 0) return product;
                    index--;
                }
                return index == 0 ? fresh : index == 1 ? spent : null;
            }
            @Override public int getTanks() { return product == null ? 2 : 3; }
            @Override public FluidStack getFluidInTank(int index) {
                FluidTank tank = tank(index);
                return tank == null ? FluidStack.EMPTY : tank.getFluid().copy();
            }
            @Override public int getTankCapacity(int index) { FluidTank tank = tank(index); return tank == null ? 0 : tank.getCapacity(); }
            @Override public boolean isFluidValid(int index, FluidStack stack) { return tank(index) == fresh && fresh.isFluidValid(stack); }
            @Override public int fill(FluidStack stack, FluidAction action) { return fresh.fill(stack, action); }
            @Override public FluidStack drain(FluidStack stack, FluidAction action) {
                if (FluidStack.isSameFluidSameComponents(stack, spent.getFluid())) return spent.drain(stack, action);
                return product == null ? FluidStack.EMPTY : product.drain(stack, action);
            }
            @Override public FluidStack drain(int amount, FluidAction action) {
                // The top connection prioritizes mud return. Existing product outlets work on every face.
                if (side == Direction.UP && !spent.isEmpty()) return spent.drain(amount, action);
                if (product != null && !product.isEmpty()) return product.drain(amount, action);
                return spent.drain(amount, action);
            }
        };
    }

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        if (!fresh.isEmpty()) tag.put("drillingMud", fresh.getFluid().save(registries));
        if (!spent.isEmpty()) tag.put("spentDrillingMud", spent.getFluid().save(registries));
        if (wetSamples > 0) tag.putInt("wetDrillingSamples", wetSamples);
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        fresh.setFluid(FluidStack.parseOptional(registries, tag.getCompound("drillingMud")));
        spent.setFluid(FluidStack.parseOptional(registries, tag.getCompound("spentDrillingMud")));
        wetSamples = Math.clamp(tag.getInt("wetDrillingSamples"), 0, SAMPLES_REQUIRED);
    }
}
