package net.crystalnexus.block.entity;

import java.util.Locale;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.radiation.RadiationScan;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class RadiationMonitorBlockEntity extends BlockEntity {
    private static final int[] THRESHOLDS = {6, 20, 50};
    private int thresholdIndex;
    private long lastSample = Long.MIN_VALUE;
    private double reading;

    public RadiationMonitorBlockEntity(BlockPos pos, BlockState state) {
        super(CrystalnexusModBlockEntities.RADIATION_MONITOR.get(), pos, state);
    }
    public int threshold() { return THRESHOLDS[thresholdIndex]; }
    public double reading() { return reading; }
    public boolean alarm() { return reading >= threshold(); }
    public int analogSignal() { return Math.clamp((int) Math.floor(reading / 5), 0, 15); }
    public String status() {
        return String.format(Locale.ROOT, "Radiation %.1f · alarm ≥ %d · %s", reading, threshold(), alarm() ? "ALARM" : "Normal");
    }
    public void cycleThreshold() {
        boolean before = alarm();
        thresholdIndex = (thresholdIndex + 1) % THRESHOLDS.length;
        setChanged();
        notifySignal(before, analogSignal());
    }

    public void serverTick() {
        if (!(level instanceof ServerLevel server)) return;
        long now = server.getGameTime();
        if (lastSample != Long.MIN_VALUE && now - lastSample < 20) return;
        lastSample = now;
        boolean before = alarm();
        int analog = analogSignal();
        reading = RadiationScan.sample(server, worldPosition).total();
        notifySignal(before, analog);
    }

    private void notifySignal(boolean oldAlarm, int oldAnalog) {
        if (level == null || level.isClientSide()) return;
        if (oldAlarm != alarm()) level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        if (oldAnalog != analogSignal()) level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        thresholdIndex = Math.clamp(tag.getInt("alarmThreshold"), 0, THRESHOLDS.length - 1);
        reading = Math.max(0, tag.getDouble("alarmReading"));
        lastSample = Long.MIN_VALUE;
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("alarmThreshold", thresholdIndex);
        tag.putDouble("alarmReading", reading);
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveWithFullMetadata(registries); }
}
