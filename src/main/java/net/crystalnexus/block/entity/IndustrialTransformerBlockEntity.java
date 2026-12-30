package net.crystalnexus.block.entity;

import net.crystalnexus.block.IndustrialTransformerBlock;
import net.crystalnexus.energy.TickTransferBudget;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.util.MachineSync;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Locale;

/** A directional, lossless FE buffer isolating differently rated cable networks. */
public final class IndustrialTransformerBlockEntity extends BlockEntity {
    private final IndustrialTransformerBlock.Rating rating;
    private final MachineSync sync = new MachineSync(this);
    private final TickTransferBudget inputBudget = new TickTransferBudget(), outputBudget = new TickTransferBudget();
    private final EnumMap<Direction, IEnergyStorage> faces = new EnumMap<>(Direction.class);
    private final IEnergyStorage monitor = new Face(null);
    private int stored;
    private boolean stepUp;

    public IndustrialTransformerBlockEntity(BlockPos pos, BlockState state) {
        super(CrystalnexusModBlockEntities.INDUSTRIAL_TRANSFORMER.get(), pos, state);
        rating = ((IndustrialTransformerBlock) state.getBlock()).rating();
        for (Direction face : Direction.values()) faces.put(face, new Face(face));
    }
    public int inputRate() { return stepUp ? rating.low : rating.high; }
    public int outputRate() { return stepUp ? rating.high : rating.low; }
    public int storedEnergy() { return stored; }
    public boolean stepUp() { return stepUp; }
    public void toggleMode() { stepUp = !stepUp; sync.changed(); sync.flushPending(); }
    public String status() { return String.format(Locale.ROOT, "%s · %,d in / %,d out FE/t · %,d / %,d FE", stepUp ? "Step up" : "Step down", inputRate(), outputRate(), stored, rating.capacity); }
    private Direction facing() { return getBlockState().getValue(IndustrialTransformerBlock.FACING); }
    public IEnergyStorage energy(@Nullable Direction face) { return face == null ? monitor : faces.get(face); }

    public void serverTick() {
        sync.tick();
        if (!(level instanceof ServerLevel server)) return;
        Direction front = facing();
        BlockPos rearPos = worldPosition.relative(front.getOpposite());
        if (server.hasChunkAt(rearPos)) {
            var source = server.getCapability(Capabilities.EnergyStorage.BLOCK, rearPos, front);
            if (source != null && source.canExtract()) {
                IEnergyStorage input = energy(front.getOpposite());
                int wanted = input.receiveEnergy(source.extractEnergy(inputRate(), true), true);
                if (wanted > 0) input.receiveEnergy(source.extractEnergy(wanted, false), false);
            }
        }
        BlockPos outputPos = worldPosition.relative(front);
        if (server.hasChunkAt(outputPos)) {
            var target = server.getCapability(Capabilities.EnergyStorage.BLOCK, outputPos, front.getOpposite());
            if (target != null && target.canReceive()) {
                IEnergyStorage output = energy(front);
                int offered = output.extractEnergy(outputRate(), true);
                int accepted = target.receiveEnergy(offered, true);
                if (accepted > 0) {
                    int removed = output.extractEnergy(Math.min(offered, accepted), false);
                    int delivered = target.receiveEnergy(removed, false);
                    int refund = removed - Math.clamp(delivered, 0, removed);
                    if (refund > 0) {
                        stored += refund;
                        outputBudget.refund(server.getGameTime(), refund);
                        sync.dataChanged();
                    }
                }
            }
        }
    }

    private final class Face implements IEnergyStorage {
        private final Direction side;
        private Face(@Nullable Direction side) { this.side = side; }
        @Override public boolean canReceive() { return side != null && side == facing().getOpposite(); }
        @Override public boolean canExtract() { return side != null && side == facing(); }
        @Override public int getEnergyStored() { return stored; }
        @Override public int getMaxEnergyStored() { return rating.capacity; }
        @Override public int receiveEnergy(int amount, boolean simulate) {
            if (!canReceive() || level == null || level.isClientSide()) return 0;
            long now = level.getGameTime();
            int moved = Math.min(Math.max(0, amount), Math.min(rating.capacity - stored, inputBudget.remaining(now, inputRate())));
            if (!simulate && moved > 0) { stored += moved; inputBudget.spend(now, moved); sync.dataChanged(); }
            return moved;
        }
        @Override public int extractEnergy(int amount, boolean simulate) {
            if (!canExtract() || level == null || level.isClientSide()) return 0;
            long now = level.getGameTime();
            int moved = Math.min(Math.max(0, amount), Math.min(stored, outputBudget.remaining(now, outputRate())));
            if (!simulate && moved > 0) { stored -= moved; outputBudget.spend(now, moved); sync.dataChanged(); }
            return moved;
        }
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("transformerEnergy", stored);
        tag.putBoolean("transformerStepUp", stepUp);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        stored = Math.clamp(tag.getInt("transformerEnergy"), 0, rating.capacity);
        stepUp = tag.getBoolean("transformerStepUp");
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveWithFullMetadata(registries); }
}
