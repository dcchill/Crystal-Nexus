package net.crystalnexus.block.entity;

import java.util.EnumMap;
import java.util.Locale;
import javax.annotation.Nullable;
import net.crystalnexus.block.IndustrialFluidPumpBlock;
import net.crystalnexus.energy.ProcessEnergyStorage;
import net.crystalnexus.energy.TickTransferBudget;
import net.crystalnexus.fluid.logistics.FluidFlowMeter;
import net.crystalnexus.fluid.logistics.PipeRating;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.util.MachineSync;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public final class IndustrialFluidPumpBlockEntity extends BlockEntity {
    public static final int CAPACITY = 32_000;
    public static final int SAMPLE_TARGET = 16_000;
    private static final int[] RATES = {250, 1_250, 5_000, 10_000};
    private final int maxRate;
    private final MachineSync sync = new MachineSync(this);
    private final TickTransferBudget inputBudget = new TickTransferBudget();
    private final TickTransferBudget outputBudget = new TickTransferBudget();
    private final FluidFlowMeter meter = new FluidFlowMeter();
    private final ProcessEnergyStorage energy = new ProcessEnergyStorage(64_000, 4_096, 0, sync::dataChanged);
    private final FluidTank buffer = new FluidTank(CAPACITY) {
        @Override protected void onContentsChanged() { sync.changed(); }
    };
    private final EnumMap<Direction, IFluidHandler> faces = new EnumMap<>(Direction.class);
    private final IFluidHandler monitor = new Face(null);
    private int rateIndex = 1;
    private int pressureSamples;
    private int chemicalSamples;
    private boolean busy;

    public IndustrialFluidPumpBlockEntity(BlockPos pos, BlockState state) {
        super(CrystalnexusModBlockEntities.INDUSTRIAL_FLUID_PUMP.get(), pos, state);
        maxRate = ((IndustrialFluidPumpBlock) state.getBlock()).maxRate();
        for (Direction side : Direction.values()) faces.put(side, new Face(side));
    }

    public IEnergyStorage energy() { return energy; }
    public IFluidHandler fluid(@Nullable Direction side) { return side == null ? monitor : faces.get(side); }
    private Direction facing() { return getBlockState().getValue(IndustrialFluidPumpBlock.FACING); }
    public int rate() { return RATES[rateIndex]; }
    public void cycleRate() {
        setRate(RATES[(rateIndex + 1) % (maxRate == 10_000 ? RATES.length : RATES.length - 1)]);
    }
    public boolean setRate(int rate) {
        for (int index = 0; index < RATES.length && RATES[index] <= maxRate; index++) {
            if (rate == RATES[index]) {
                rateIndex = index;
                sync.changed();
                sync.flushPending();
                return true;
            }
        }
        return false;
    }
    public int flowLastSecond() { return level == null ? 0 : meter.lastSecond(level.getGameTime()); }
    public boolean enabled() { return level != null && !level.isClientSide() && !level.hasNeighborSignal(worldPosition); }
    public int comparatorSignal() {
        int amount = buffer.getFluidAmount();
        return amount == 0 ? 0 : 1 + 14 * amount / CAPACITY;
    }
    public String status() {
        return String.format(Locale.ROOT, "%s · %,d mB/t · %,d mB/s · %,d / %,d mB · %,d FE",
            !enabled() ? "Redstone stopped" : energy.getEnergyStored() == 0 ? "No power" : "Enabled",
            rate(), flowLastSecond(), buffer.getFluidAmount(), CAPACITY, energy.getEnergyStored());
    }
    public String researchStatus() {
        return String.format(Locale.ROOT, "Hydraulic calibration · pressure %,d/%,d · corrosion %,d/%,d mB%s",
            pressureSamples, SAMPLE_TARGET, chemicalSamples, SAMPLE_TARGET,
            pressureSamples >= SAMPLE_TARGET && chemicalSamples >= SAMPLE_TARGET ? " · use paper to record" : "");
    }
    public boolean claimCalibration() {
        if (pressureSamples < SAMPLE_TARGET || chemicalSamples < SAMPLE_TARGET) return false;
        pressureSamples = 0;
        chemicalSamples = 0;
        sync.changed();
        return true;
    }

    private int inputAllowance() { return inputBudget.remaining(level.getGameTime(), rate()); }
    private int outputAllowance() {
        return Math.min(outputBudget.remaining(level.getGameTime(), rate()), energy.getEnergyStored() * 10);
    }
    private static int cost(int amount) { return Math.ceilDiv(amount, 10); }

    private void recordOutput(FluidStack moved) {
        int amount = moved.getAmount();
        outputBudget.spend(level.getGameTime(), amount);
        energy.consume(cost(amount));
        meter.record(level.getGameTime(), amount);
        if (moved.is(PipeRating.PRESSURIZED)) pressureSamples = Math.min(SAMPLE_TARGET, pressureSamples + amount);
        if (moved.is(PipeRating.CORROSIVE)) chemicalSamples = Math.min(SAMPLE_TARGET, chemicalSamples + amount);
        sync.changed();
    }

    public void serverTick() {
        sync.tick();
        if (!enabled() || busy) return;
        Direction front = facing();
        BlockPos rear = worldPosition.relative(front.getOpposite());
        if (level.hasChunkAt(rear)) {
            IFluidHandler source = level.getCapability(Capabilities.FluidHandler.BLOCK, rear, front);
            if (source != null) {
                FluidStack offered = source.drain(Math.min(inputAllowance(), CAPACITY - buffer.getFluidAmount()), IFluidHandler.FluidAction.SIMULATE);
                int accepted = buffer.fill(offered, IFluidHandler.FluidAction.SIMULATE);
                if (accepted > 0) {
                    FluidStack drained = source.drain(offered.copyWithAmount(accepted), IFluidHandler.FluidAction.EXECUTE);
                    int moved = buffer.fill(drained, IFluidHandler.FluidAction.EXECUTE);
                    inputBudget.spend(level.getGameTime(), moved);
                }
            }
        }
        BlockPos output = worldPosition.relative(front);
        if (!level.hasChunkAt(output)) return;
        IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, output, front.getOpposite());
        if (target == null) return;
        FluidStack offered = buffer.drain(outputAllowance(), IFluidHandler.FluidAction.SIMULATE);
        if (offered.isEmpty()) return;
        busy = true;
        try {
            int accepted = Math.clamp(target.fill(offered, IFluidHandler.FluidAction.SIMULATE), 0, offered.getAmount());
            if (accepted <= 0) return;
            FluidStack removed = buffer.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
            int delivered = Math.clamp(target.fill(removed, IFluidHandler.FluidAction.EXECUTE), 0, removed.getAmount());
            if (delivered < removed.getAmount()) buffer.fill(removed.copyWithAmount(removed.getAmount() - delivered), IFluidHandler.FluidAction.EXECUTE);
            if (delivered > 0) recordOutput(removed.copyWithAmount(delivered));
        } finally {
            busy = false;
        }
    }

    private final class Face implements IFluidHandler {
        private final Direction side;
        private Face(@Nullable Direction side) { this.side = side; }
        private boolean input() { return side != null && side == facing().getOpposite(); }
        private boolean output() { return side != null && side == facing(); }
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int tank) { return buffer.getFluidInTank(tank).copy(); }
        @Override public int getTankCapacity(int tank) { return buffer.getTankCapacity(tank); }
        @Override public boolean isFluidValid(int tank, FluidStack stack) { return input() && buffer.isFluidValid(tank, stack); }
        @Override public int fill(FluidStack stack, FluidAction action) {
            if (!input() || !enabled() || busy || stack.isEmpty()) return 0;
            int moved = buffer.fill(stack.copyWithAmount(Math.min(stack.getAmount(), inputAllowance())), action);
            if (action.execute() && moved > 0) inputBudget.spend(level.getGameTime(), moved);
            return moved;
        }
        @Override public FluidStack drain(FluidStack stack, FluidAction action) {
            if (stack.isEmpty() || !FluidStack.isSameFluidSameComponents(stack, buffer.getFluid())) return FluidStack.EMPTY;
            return drain(stack.getAmount(), action);
        }
        @Override public FluidStack drain(int amount, FluidAction action) {
            if (!output() || !enabled() || busy) return FluidStack.EMPTY;
            FluidStack moved = buffer.drain(Math.min(amount, outputAllowance()), action);
            if (action.execute() && !moved.isEmpty()) recordOutput(moved);
            return moved;
        }
    }

    public void savePortableState(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("pumpFluid", buffer.writeToNBT(registries, new CompoundTag()));
        tag.put("pumpEnergy", energy.serializeNBT(registries));
        tag.putInt("pumpRate", rateIndex);
        tag.putInt("pressureSamples", pressureSamples);
        tag.putInt("chemicalSamples", chemicalSamples);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        savePortableState(tag, registries);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        buffer.readFromNBT(registries, tag.getCompound("pumpFluid"));
        if (tag.get("pumpEnergy") instanceof IntTag value) energy.deserializeNBT(registries, value);
        rateIndex = tag.contains("pumpRate") ? Math.clamp(tag.getInt("pumpRate"), 0, maxRate == 10_000 ? 3 : 2) : 1;
        pressureSamples = Math.clamp(tag.getInt("pressureSamples"), 0, SAMPLE_TARGET);
        chemicalSamples = Math.clamp(tag.getInt("chemicalSamples"), 0, SAMPLE_TARGET);
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveWithFullMetadata(registries); }
}
