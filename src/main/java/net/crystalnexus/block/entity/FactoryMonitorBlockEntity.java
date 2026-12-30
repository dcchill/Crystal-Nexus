package net.crystalnexus.block.entity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.crystalnexus.factory.FactoryTelemetry;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.item.LinkCardData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FactoryMonitorBlockEntity extends BlockEntity {
    public static final int MAX_LINKS = 16;
    private final Map<BlockPos, String> targets = new LinkedHashMap<>();
    private List<FactoryTelemetry.Reading> readings = List.of();
    private int faults;
    private long lastSample = Long.MIN_VALUE;

    public FactoryMonitorBlockEntity(BlockPos pos, BlockState state) {
        super(CrystalnexusModBlockEntities.FACTORY_MONITOR.get(), pos, state);
    }
    public List<FactoryTelemetry.Reading> readings() { return readings; }
    public boolean alarm() { return faults > 0; }
    public int faultSignal() { return Math.min(15, faults); }

    public String status() {
        long warnings = readings.stream().filter(entry -> entry.severity() == FactoryTelemetry.Severity.WARNING).count();
        return "Factory monitor · " + targets.size() + "/" + MAX_LINKS + " machines · " + faults + " blocked · " + warnings + " warnings";
    }

    public String link(Player player, LinkCardData.Destination link, boolean remove) {
        if (!(level instanceof ServerLevel server) || link == null) return "Link a card to a machine first";
        BlockPos pos = link.pos();
        if (!server.dimension().location().toString().equals(link.dimension()) || !pos.closerThan(worldPosition, 129))
            return "Select a loaded machine within 128 blocks in this dimension";
        if (remove) {
            if (targets.remove(pos) == null) return "Machine was not linked";
        } else {
            if (targets.size() >= MAX_LINKS && !targets.containsKey(pos)) return "Monitor has sixteen links";
            if (pos.equals(worldPosition) || !server.hasChunkAt(pos) || server.getBlockEntity(pos) == null || !server.mayInteract(player, pos))
                return "Machine is unavailable";
            if (server.getBlockEntity(pos) instanceof FactoryMonitorBlockEntity) return "Link a production machine instead";
            targets.put(pos.immutable(), BuiltInRegistries.BLOCK.getKey(server.getBlockState(pos).getBlock()).toString());
        }
        setChanged();
        refresh();
        return (remove ? "Removed " : "Linked ") + pos.toShortString();
    }

    public void serverTick() {
        if (!(level instanceof ServerLevel server)) return;
        if (lastSample == Long.MIN_VALUE || server.getGameTime() - lastSample >= 20) refresh();
    }

    public void refresh() {
        if (!(level instanceof ServerLevel server)) return;
        int previous = faults;
        lastSample = server.getGameTime();
        List<FactoryTelemetry.Reading> next = new ArrayList<>();
        for (var entry : targets.entrySet()) {
            BlockPos pos = entry.getKey();
            if (server.hasChunkAt(pos) && !BuiltInRegistries.BLOCK.getKey(server.getBlockState(pos).getBlock()).toString().equals(entry.getValue()))
                next.add(new FactoryTelemetry.Reading(pos, entry.getValue(), FactoryTelemetry.Severity.UNAVAILABLE, "Linked block replaced"));
            else next.add(FactoryTelemetry.sample(server, pos));
        }
        readings = List.copyOf(next);
        faults = (int) readings.stream().filter(FactoryTelemetry.Reading::fault).count();
        if (previous != faults) {
            setChanged();
            server.updateNeighborsAt(worldPosition, getBlockState().getBlock());
            server.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag links = new ListTag();
        targets.forEach((pos, block) -> {
            CompoundTag item = new CompoundTag();
            item.putLong("pos", pos.asLong());
            item.putString("block", block);
            links.add(item);
        });
        tag.put("factoryLinks", links);
        tag.putInt("factoryFaults", faults);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        targets.clear();
        for (Tag item : tag.getList("factoryLinks", Tag.TAG_COMPOUND)) {
            if (targets.size() >= MAX_LINKS) break;
            CompoundTag link = (CompoundTag) item;
            BlockPos pos = BlockPos.of(link.getLong("pos"));
            if (pos.closerThan(worldPosition, 129)) targets.put(pos, link.getString("block"));
        }
        faults = Math.clamp(tag.getInt("factoryFaults"), 0, targets.size());
        lastSample = Long.MIN_VALUE;
        readings = List.of();
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveWithFullMetadata(registries); }
}
