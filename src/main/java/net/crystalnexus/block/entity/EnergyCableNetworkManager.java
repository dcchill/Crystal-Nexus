package net.crystalnexus.block.entity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Level-scoped topology cache for all energy cable tiers. Cable block entities only
 * register lifecycle changes; connected components and external endpoints are
 * rebuilt after topology changes and each component is serviced once per tick.
 */
public final class EnergyCableNetworkManager {
    private static final Map<ServerLevel, LevelNetworks> LEVELS = new WeakHashMap<>();

    private EnergyCableNetworkManager() {}

    public static void register(EnergyCableMk2BlockEntity cable) {
        if (cable.getLevel() instanceof ServerLevel level) state(level).register(cable.getBlockPos());
    }

    public static void unregister(EnergyCableMk2BlockEntity cable) {
        if (cable.getLevel() instanceof ServerLevel level) state(level).unregister(cable.getBlockPos());
    }

    public static void invalidate(ServerLevel level, BlockPos pos) {
        state(level).invalidate(pos);
    }

    public static void tick(ServerLevel level) {
        LevelNetworks networks = LEVELS.get(level);
        if (networks != null) networks.tick();
    }

    public static void unload(ServerLevel level) {
        LEVELS.remove(level);
    }

    public static int receive(EnergyCableMk2BlockEntity cable, int amount, boolean simulate,
                              @Nullable Direction ingress) {
        if (!(cable.getLevel() instanceof ServerLevel level) || amount <= 0
                || ingress != null && !cable.canPullFrom(ingress)) return 0;
        LevelNetworks networks = state(level);
        networks.register(cable.getBlockPos());
        return networks.receive(cable.getBlockPos(), amount, simulate, ingress);
    }

    private static LevelNetworks state(ServerLevel level) {
        return LEVELS.computeIfAbsent(level, LevelNetworks::new);
    }

    private static final class LevelNetworks {
        private final ServerLevel level;
        private final Set<BlockPos> registered = new HashSet<>();
        private final Map<BlockPos, Network> byCable = new HashMap<>();
        private final List<Network> networks = new ArrayList<>();
        private final Map<BlockPos, Integer> rebuiltUsage = new HashMap<>();
        private long rebuiltUsageTick = Long.MIN_VALUE;
        private boolean dirty = true;

        private LevelNetworks(ServerLevel level) { this.level = level; }

        private void register(BlockPos pos) {
            if (registered.add(pos.immutable())) dirty = true;
        }

        private void unregister(BlockPos pos) {
            if (registered.remove(pos)) dirty = true;
        }

        private void invalidate(BlockPos pos) {
            // Endpoint capability or adjacency changes can affect the component
            // even when the cable set itself did not change.
            dirty = true;
        }

        private void ensureTopology() {
            if (!dirty) return;
            dirty = false;
            long tick = level.getGameTime();
            if (rebuiltUsageTick != tick) {
                rebuiltUsageTick = tick;
                rebuiltUsage.clear();
            }
            Map<BlockPos, Network> previousNetworks = new HashMap<>(byCable);
            previousNetworks.forEach((pos, network) -> {
                if (network.budgetTick == tick && network.transferred > 0)
                    rebuiltUsage.merge(pos, network.transferred, Math::max);
            });
            byCable.clear();
            networks.clear();

            registered.removeIf(pos -> level.hasChunkAt(pos)
                    && !(level.getBlockEntity(pos) instanceof EnergyCableMk2BlockEntity));
            Set<BlockPos> remaining = new HashSet<>(registered);
            while (!remaining.isEmpty()) {
                BlockPos start = remaining.iterator().next();
                if (!level.hasChunkAt(start)
                        || !(level.getBlockEntity(start) instanceof EnergyCableMk2BlockEntity)) {
                    remaining.remove(start);
                    continue;
                }
                Set<BlockPos> component = new HashSet<>();
                Set<BlockPos> visited = new HashSet<>();
                ArrayDeque<BlockPos> queue = new ArrayDeque<>();
                queue.add(start);
                visited.add(start);
                remaining.remove(start);
                while (!queue.isEmpty()) {
                    BlockPos pos = queue.removeFirst();
                    component.add(pos);
                    for (Direction direction : Direction.values()) {
                        BlockPos next = pos.relative(direction);
                        if (!visited.contains(next) && level.hasChunkAt(next)
                                && level.getBlockEntity(next) instanceof EnergyCableMk2BlockEntity) {
                            visited.add(next.immutable());
                            remaining.remove(next);
                            queue.addLast(next);
                        }
                    }
                }

                List<Endpoint> endpoints = new ArrayList<>();
                for (BlockPos cablePos : component) {
                    for (Direction direction : Direction.values()) {
                        BlockPos neighbor = cablePos.relative(direction);
                        if (component.contains(neighbor) || !level.hasChunkAt(neighbor)) continue;
                        if (level.getBlockEntity(neighbor) instanceof EnergyCableMk2BlockEntity) continue;
                        endpoints.add(new Endpoint(cablePos, neighbor.immutable(), direction));
                    }
                }
                int componentLimit = component.stream().map(this::cable).filter(java.util.Objects::nonNull)
                    .mapToInt(EnergyCableMk2BlockEntity::maxTransfer).min().orElse(0);
                endpoints.sort(java.util.Comparator
                    .comparingLong((Endpoint endpoint) -> endpoint.externalPos.asLong())
                    .thenComparingInt(endpoint -> endpoint.cableSide.ordinal())
                    .thenComparingLong(endpoint -> endpoint.cablePos.asLong()));
                Network network = new Network(List.copyOf(component), List.copyOf(endpoints), componentLimit);
                // Splitting, merging, or invalidating a grid cannot replenish a cable's
                // current-tick budget. Carry forward the largest overlapping usage.
                Network previousCursor = null;
                for (BlockPos cablePos : component) {
                    Network previous = previousNetworks.get(cablePos);
                    if (previousCursor == null && previous != null) previousCursor = previous;
                    network.transferred = Math.max(network.transferred, rebuiltUsage.getOrDefault(cablePos, 0));
                }
                if (previousCursor != null) {
                    network.sourceCursor = previousCursor.sourceCursor;
                    network.sinkCursor = previousCursor.sinkCursor;
                }
                network.budgetTick = tick;
                networks.add(network);
                component.forEach(pos -> byCable.put(pos, network));
            }
        }

        private void tick() {
            ensureTopology();
            for (Network network : networks) {
                flushLegacy(network);
                pullSources(network);
            }
        }

        private void flushLegacy(Network network) {
            for (BlockPos pos : network.cables) {
                if (network.remaining(level.getGameTime()) == 0) break;
                if (!(level.getBlockEntity(pos) instanceof EnergyCableMk2BlockEntity cable)) continue;
                int stored = cable.legacyEnergy();
                if (stored <= 0) continue;
                int moved = route(network, pos, pos, stored, false, null);
                if (moved > 0) cable.consumeLegacyEnergy(moved);
            }
        }

        private void pullSources(Network network) {
            int count = network.endpoints.size();
            if (count == 0) return;
            int start = Math.floorMod(network.sourceCursor++, count);
            for (int offset = 0; offset < count; offset++) {
                if (network.remaining(level.getGameTime()) == 0) break;
                Endpoint source = network.endpoints.get((start + offset) % count);
                EnergyCableMk2BlockEntity cable = cable(source.cablePos);
                if (cable == null || !cable.canPullFrom(source.cableSide)) continue;
                IEnergyStorage storage = energyAt(source.externalPos, source.externalSide());
                if (storage == null || !storage.canExtract()) continue;
                int offered = storage.extractEnergy(cable.maxTransfer(), true);
                if (offered <= 0) continue;
                route(network, source.cablePos, source.externalPos, offered, false, source);
            }
        }

        private int receive(BlockPos cablePos, int amount, boolean simulate, @Nullable Direction ingress) {
            ensureTopology();
            Network network = byCable.get(cablePos);
            if (network == null) return 0;
            BlockPos externalSource = ingress == null ? null : cablePos.relative(ingress);
            int moved = route(network, cablePos, externalSource, amount, simulate, null);
            if (moved > 0 && !simulate && ingress != null) {
                EnergyCableMk2BlockEntity cable = cable(cablePos);
                if (cable != null) cable.markAutomaticInput(ingress);
            }
            return moved;
        }

        private int route(Network network, BlockPos routeOrigin, @Nullable BlockPos sourcePos,
                          int offered, boolean simulate, @Nullable Endpoint source) {
            EnergyCableMk2BlockEntity origin = cable(routeOrigin);
            if (origin == null) return 0;
            int budget = Math.min(offered, Math.min(origin.maxTransfer(), network.remaining(level.getGameTime())));
            IEnergyStorage sourceStorage = source == null ? null : energyAt(source.externalPos, source.externalSide());
            if (source != null && (sourceStorage == null || !sourceStorage.canExtract())) return 0;
            if (sourceStorage != null) budget = Math.min(budget, sourceStorage.extractEnergy(budget, true));
            if (budget <= 0) return 0;

            List<Endpoint> sinks = new ArrayList<>();
            List<IEnergyStorage> targets = new ArrayList<>();
            List<Integer> capacities = new ArrayList<>();
            Set<BlockPos> machines = new HashSet<>();
            for (Endpoint sink : network.endpoints) {
                if (sink.externalPos.equals(sourcePos)) continue;
                if (machines.contains(sink.externalPos)) continue;
                EnergyCableMk2BlockEntity sinkCable = cable(sink.cablePos);
                if (sinkCable == null || !sinkCable.canPushTo(sink.cableSide)) continue;
                IEnergyStorage target = energyAt(sink.externalPos, sink.externalSide());
                if (target == null || !target.canReceive()) continue;
                int accepted = target.receiveEnergy(Math.min(budget, sinkCable.maxTransfer()), true);
                if (accepted <= 0) continue;
                machines.add(sink.externalPos);
                sinks.add(sink);
                targets.add(target);
                capacities.add(accepted);
            }
            int count = sinks.size();
            if (count == 0) return 0;
            int start = Math.floorMod(network.sinkCursor, count);
            int[] shares = new int[count];
            int remaining = budget;
            int active = count;
            while (remaining > 0 && active > 0) {
                int share = Math.max(1, remaining / active);
                for (int offset = 0; offset < count && remaining > 0; offset++) {
                    int index = (start + offset) % count;
                    int capacity = capacities.get(index) - shares[index];
                    if (capacity <= 0) continue;
                    int allocation = Math.min(remaining, Math.min(share, capacity));
                    shares[index] += allocation;
                    remaining -= allocation;
                    if (allocation == capacity) active--;
                }
            }
            if (simulate) return budget - remaining;

            int reserved = budget - remaining;
            network.transferred += reserved;
            int total = 0;
            for (int offset = 0; offset < count; offset++) {
                int index = (start + offset) % count;
                int amount = shares[index];
                if (amount <= 0) continue;
                if (sourceStorage != null) amount = sourceStorage.extractEnergy(amount, false);
                int moved = targets.get(index).receiveEnergy(amount, false);
                if (moved > 0) {
                    Endpoint sink = sinks.get(index);
                    EnergyCableMk2BlockEntity sinkCable = cable(sink.cablePos);
                    if (sinkCable != null) sinkCable.markAutomaticOutput(sink.cableSide);
                    total += moved;
                }
            }
            network.transferred -= reserved - total;
            if (total > 0) {
                network.sinkCursor = (start + 1) % count;
                if (source != null) origin.markAutomaticInput(source.cableSide);
            }
            return total;
        }

        private @Nullable EnergyCableMk2BlockEntity cable(BlockPos pos) {
            return level.getBlockEntity(pos) instanceof EnergyCableMk2BlockEntity cable ? cable : null;
        }

        private @Nullable IEnergyStorage energyAt(BlockPos pos, @Nullable Direction preferredSide) {
            IEnergyStorage storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, preferredSide);
            if (storage != null) return storage;
            storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, null);
            if (storage != null) return storage;
            for (Direction side : Direction.values()) {
                storage = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, side);
                if (storage != null) return storage;
            }
            return null;
        }
    }

    private static final class Network {
        private final List<BlockPos> cables;
        private final List<Endpoint> endpoints;
        private final int transferLimit;
        private int sourceCursor;
        private int sinkCursor;
        private long budgetTick = Long.MIN_VALUE;
        private int transferred;

        private Network(List<BlockPos> cables, List<Endpoint> endpoints, int transferLimit) {
            this.cables = cables;
            this.endpoints = endpoints;
            this.transferLimit = transferLimit;
        }

        private int remaining(long tick) {
            if (budgetTick != tick) {
                budgetTick = tick;
                transferred = 0;
            }
            return Math.max(0, transferLimit - transferred);
        }
    }

    private record Endpoint(BlockPos cablePos, BlockPos externalPos, Direction cableSide) {
        private Direction externalSide() { return cableSide.getOpposite(); }
    }
}
