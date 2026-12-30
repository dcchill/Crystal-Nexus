package net.crystalnexus.block.entity;

import net.crystalnexus.block.PipeStraightBlock;
import net.crystalnexus.block.IndustrialFluidPumpBlock;
import net.crystalnexus.block.TemporalExploiterBlock;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.energy.TickTransferBudget;
import net.crystalnexus.fluid.logistics.PipeRating;
import net.crystalnexus.fluid.logistics.FluidFlowMeter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PipeStraightBlockEntity extends BlockEntity {
    public static final int MAX_TRANSFER = PipeRating.CRYSTAL.capacity();
    public static final int COPPER_MAX_TRANSFER = PipeRating.COPPER.capacity();
    public static final int TRANSFER_TICKS_PER_PIPE = 1;
    private static final int DISPLAY_TICKS = TRANSFER_TICKS_PER_PIPE + 2;

    private final TickTransferBudget transferBudget = new TickTransferBudget();
    private final FluidFlowMeter flowMeter = new FluidFlowMeter();
    private int inputSides;
    private int outputSides;
    private int automaticInputSides;
    private int automaticOutputSides;
    private FluidStack displayFluid = FluidStack.EMPTY;
    private int displayTicks;
    private FluidStack legacyFluid = FluidStack.EMPTY;
    private PendingTransfer pendingTransfer;
    private List<BlockPos> latchedPath = List.of();
    private BlockPos latchedSourcePos;
    private Direction latchedSourceSide;
    private FluidStack latchedFluid = FluidStack.EMPTY;
    private int latchedGraceTicks;

    public PipeStraightBlockEntity(BlockPos pos, BlockState state) {
        super(CrystalnexusModBlockEntities.PIPE_STRAIGHT.get(), pos, state);
    }

    public IFluidHandler getFluidHandler(@Nullable Direction side) {
        return new NetworkFluidHandler(side);
    }

    public FluidStack getDisplayFluid() {
        return displayFluid;
    }

    private PipeRating rating() { return ((PipeStraightBlock) getBlockState().getBlock()).rating(); }
    private int maxTransfer() { return rating().capacity(); }

    public int flowLastSecond() { return level == null ? 0 : flowMeter.lastSecond(level.getGameTime()); }

    public String flowStatus() {
        return String.format(java.util.Locale.ROOT, "%,d mB/s · %,d mB/t · %s · %,d mB in transit",
            flowLastSecond(), maxTransfer(), rating().sealed() ? "Sealed" : "Low pressure", bufferedFluid().getAmount());
    }

    public FluidStack bufferedFluid() {
        FluidStack buffered = legacyFluid.copy();
        if (pendingTransfer != null && pendingTransfer.sourcePos == null) {
            if (buffered.isEmpty()) return pendingTransfer.fluid.copy();
            buffered.grow(pendingTransfer.fluid.getAmount());
        }
        return buffered;
    }

    /** Only fluid already removed from an external source belongs to this pipe. */
    public void savePortableState(CompoundTag tag, HolderLookup.Provider registries) {
        if (inputSides != 0) tag.putInt("configuredInputSides", inputSides);
        if (outputSides != 0) tag.putInt("configuredOutputSides", outputSides);
        FluidStack buffered = bufferedFluid();
        if (!buffered.isEmpty()) {
            tag.put("legacyFluid", buffered.save(registries));
            tag.putInt("automaticInputSides", automaticInputSides);
            tag.putInt("automaticOutputSides", automaticOutputSides);
        }
    }

    public boolean isInputSide(Direction direction) {
        return (inputSides & 1 << direction.ordinal()) != 0;
    }

    public boolean isOutputSide(Direction direction) {
        return (outputSides & 1 << direction.ordinal()) != 0;
    }

    public int cycleSideMode(Direction direction) {
        int side = 1 << direction.ordinal();
        int mode;
        if ((inputSides & side) != 0) {
            inputSides &= ~side;
            outputSides |= side;
            mode = 2;
        } else if ((outputSides & side) != 0) {
            outputSides &= ~side;
            mode = 0;
        } else {
            inputSides |= side;
            mode = 1;
        }
        automaticInputSides &= ~side;
        automaticOutputSides &= ~side;
        sync();
        return mode;
    }

    public void serverTick() {
        if (level == null || level.isClientSide) return;
        maintainLatchedPath();
        tickDisplay();
        if (pendingTransfer != null) {
            advanceTransfer();
            return;
        }
        if (!legacyFluid.isEmpty()) {
            moveLegacyFluid();
            return;
        }
        for (Direction direction : Direction.values()) {
            if (!connected(direction)) {
                automaticInputSides &= ~(1 << direction.ordinal());
                automaticOutputSides &= ~(1 << direction.ordinal());
                continue;
            }
            if (!canPull(direction)) continue;
            BlockPos endpointPos = worldPosition.relative(direction);
            if (!level.hasChunkAt(endpointPos) || level.getBlockEntity(endpointPos) instanceof PipeStraightBlockEntity) continue;
            IFluidHandler source = handlerAt(endpointPos, direction.getOpposite());
            if (source == null) continue;

            FluidStack offered = source.drain(maxTransfer(), IFluidHandler.FluidAction.SIMULATE);
            if (offered.isEmpty()) continue;
            if (beginTransfer(endpointPos, direction, offered)) return;
        }
    }

    private boolean beginTransfer(BlockPos sourcePos, Direction sourceSide, FluidStack offered) {
        for (Endpoint endpoint : endpoints(sourceSide, offered, false)) {
            if (endpoint.pos.equals(sourcePos) || !endpoint.pipe.canPush(endpoint.side)) continue;
            FluidStack candidate = offered.copy();
            candidate.setAmount(Math.min(Math.min(offered.getAmount(), maxTransfer()), endpoint.limit));
            int accepted = Math.min(candidate.getAmount(), endpoint.handler.fill(candidate, IFluidHandler.FluidAction.SIMULATE));
            if (accepted <= 0) continue;
            candidate.setAmount(accepted);
            pendingTransfer = new PendingTransfer(sourcePos, sourceSide, endpoint.pos, endpoint.side,
                candidate, endpoint.path, 0);
            show(candidate);
            return true;
        }
        return false;
    }

    private void advanceTransfer() {
        PendingTransfer transfer = pendingTransfer;
        if (!pathConnected(transfer.path) || !pathCompatible(transfer) || !validEndpoint(transfer)) {
            recoverTransfer(transfer);
            return;
        }
        int progress = transfer.progress + 1;
        int visiblePipes = Math.min(transfer.path.size(), 1 + progress / TRANSFER_TICKS_PER_PIPE);
        showPath(transfer.path.subList(0, visiblePipes), transfer.fluid);
        if (progress < transfer.path.size() * TRANSFER_TICKS_PER_PIPE) {
            pendingTransfer = transfer.withProgress(progress);
            return;
        }

        PipeStraightBlockEntity destinationPipe = (PipeStraightBlockEntity) level.getBlockEntity(transfer.path.getLast());
        IFluidHandler destination = destinationPipe.handlerAt(transfer.destinationPos, transfer.destinationSide.getOpposite());
        int limit = pathAllowance(transfer.path);
        if (destination == null) {
            recoverTransfer(transfer);
            return;
        }
        if (limit == 0) return;
        FluidStack offered = transfer.fluid.copyWithAmount(Math.min(limit, transfer.fluid.getAmount()));
        IFluidHandler source = null;
        if (transfer.sourcePos != null) {
            source = handlerAt(transfer.sourcePos, transfer.sourceSide.getOpposite());
            offered = source == null ? FluidStack.EMPTY : source.drain(offered, IFluidHandler.FluidAction.SIMULATE);
        }
        int accepted = offered.isEmpty() ? 0 : Math.min(offered.getAmount(), destination.fill(offered, IFluidHandler.FluidAction.SIMULATE));
        if (accepted <= 0) {
            recoverTransfer(transfer);
            return;
        }
        FluidStack moved = offered.copyWithAmount(accepted);
        if (source != null) moved = source.drain(moved, IFluidHandler.FluidAction.EXECUTE);
        if (moved.isEmpty()) {
            recoverTransfer(transfer);
            return;
        }
        spendPath(transfer.path, moved.getAmount());
        int inserted = Math.clamp(destination.fill(moved, IFluidHandler.FluidAction.EXECUTE), 0, moved.getAmount());
        completePath(transfer.path, moved.getAmount(), inserted);
        int remainder = source == null ? transfer.fluid.getAmount() - inserted : moved.getAmount() - inserted;
        if (remainder > 0) recoverFluid(transfer.fluid.copyWithAmount(remainder));
        if (inserted > 0) {
            if (transfer.sourceSide != null && !isInputSide(transfer.sourceSide)) setAutomaticInput(transfer.sourceSide);
            destinationPipe.setAutomaticOutput(transfer.destinationSide);
            latchPath(transfer, moved.copyWithAmount(inserted));
        }
        pendingTransfer = null;
        setChanged();
    }

    private boolean validEndpoint(PendingTransfer transfer) {
        PipeStraightBlockEntity destination = (PipeStraightBlockEntity) level.getBlockEntity(transfer.path.getLast());
        if (!destination.connected(transfer.destinationSide) || !destination.canPush(transfer.destinationSide)
                || !level.hasChunkAt(transfer.destinationPos)
                || level.getBlockEntity(transfer.destinationPos) instanceof PipeStraightBlockEntity) return false;
        return transfer.sourcePos == null || connected(transfer.sourceSide) && canPull(transfer.sourceSide)
            && level.hasChunkAt(transfer.sourcePos)
            && !(level.getBlockEntity(transfer.sourcePos) instanceof PipeStraightBlockEntity);
    }

    private boolean pathConnected(List<BlockPos> path) {
        PipeStraightBlockEntity previous = null;
        for (BlockPos pos : path) {
            if (!level.hasChunkAt(pos) || !(level.getBlockEntity(pos) instanceof PipeStraightBlockEntity pipe)) return false;
            if (previous != null) {
                Direction direction = Direction.fromDelta(pos.getX() - previous.worldPosition.getX(),
                    pos.getY() - previous.worldPosition.getY(), pos.getZ() - previous.worldPosition.getZ());
                if (direction == null || !previous.connected(direction) || !pipe.connected(direction.getOpposite())) return false;
            }
            previous = pipe;
        }
        return true;
    }

    private int pathAllowance(List<BlockPos> path) {
        int limit = Integer.MAX_VALUE;
        for (BlockPos pos : path) {
            PipeStraightBlockEntity pipe = (PipeStraightBlockEntity) level.getBlockEntity(pos);
            limit = Math.min(limit, pipe.transferBudget.remaining(level.getGameTime(), pipe.maxTransfer()));
        }
        return limit;
    }

    private boolean pathCompatible(PendingTransfer transfer) {
        for (BlockPos pos : transfer.path) {
            // An old save or a changed datapack can leave incompatible fluid already owned by
            // this pipe. Allow it to be flushed out without admitting more incompatible fluid.
            if (transfer.sourcePos == null && pos.equals(worldPosition)) continue;
            PipeStraightBlockEntity pipe = (PipeStraightBlockEntity) level.getBlockEntity(pos);
            if (!pipe.rating().accepts(transfer.fluid)) return false;
        }
        return true;
    }

    private void spendPath(List<BlockPos> path, int amount) {
        for (BlockPos pos : path) {
            if (level.getBlockEntity(pos) instanceof PipeStraightBlockEntity pipe)
                pipe.transferBudget.spend(level.getGameTime(), amount);
        }
    }

    private void completePath(List<BlockPos> path, int reserved, int delivered) {
        for (BlockPos pos : path) {
            if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof PipeStraightBlockEntity pipe) {
                pipe.transferBudget.refund(level.getGameTime(), reserved - delivered);
                pipe.flowMeter.record(level.getGameTime(), delivered);
            }
        }
    }

    private void recoverFluid(FluidStack fluid) {
        if (legacyFluid.isEmpty()) legacyFluid = fluid.copy();
        else legacyFluid.grow(fluid.getAmount());
        setChanged();
    }

    private void recoverTransfer(PendingTransfer transfer) {
        if (transfer.sourcePos == null) recoverFluid(transfer.fluid);
        pendingTransfer = null;
    }

    private void moveLegacyFluid() {
        for (Endpoint endpoint : endpoints(null, legacyFluid, true)) {
            if (!endpoint.pipe.canPush(endpoint.side)) continue;
            FluidStack candidate = legacyFluid.copyWithAmount(Math.min(legacyFluid.getAmount(), endpoint.limit));
            int accepted = Math.min(candidate.getAmount(), endpoint.handler.fill(candidate, IFluidHandler.FluidAction.SIMULATE));
            if (accepted <= 0) continue;
            pendingTransfer = new PendingTransfer(null, null, endpoint.pos, endpoint.side,
                candidate.copyWithAmount(accepted), endpoint.path, 0);
            legacyFluid.shrink(accepted);
            setChanged();
            return;
        }
    }

    private int fillNetwork(FluidStack resource, IFluidHandler.FluidAction action, @Nullable Direction ingress) {
        if (level == null || level.isClientSide || resource.isEmpty() || !rating().accepts(resource)
                || !legacyFluid.isEmpty() || pendingTransfer != null || ingress != null && !canPull(ingress)) return 0;
        for (Endpoint endpoint : endpoints(ingress, resource, false)) {
            if (!endpoint.pipe.canPush(endpoint.side)) continue;
            FluidStack candidate = resource.copy();
            candidate.setAmount(Math.min(Math.min(resource.getAmount(), maxTransfer()), endpoint.limit));
            int accepted = Math.min(candidate.getAmount(), endpoint.handler.fill(candidate, IFluidHandler.FluidAction.SIMULATE));
            if (accepted <= 0) continue;
            candidate.setAmount(accepted);
            if (action.execute()) {
                pendingTransfer = new PendingTransfer(null, ingress, endpoint.pos, endpoint.side,
                    candidate.copy(), endpoint.path, 0);
                latchedGraceTicks = 2;
                if (ingress != null && !isInputSide(ingress)) setAutomaticInput(ingress);
                show(candidate);
                setChanged();
            }
            return accepted;
        }
        return 0;
    }

    private List<Endpoint> endpoints(@Nullable Direction excludedSide, FluidStack fluid, boolean recovering) {
        List<Endpoint> result = new ArrayList<>();
        if (level == null || !recovering && !rating().accepts(fluid)) return result;
        ArrayDeque<NetworkNode> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(new NetworkNode(worldPosition, maxTransfer(), List.of(worldPosition)));
        visited.add(worldPosition);

        while (!queue.isEmpty()) {
            NetworkNode node = queue.removeFirst();
            if (!level.hasChunkAt(node.pos) || !(level.getBlockEntity(node.pos) instanceof PipeStraightBlockEntity pipe)) continue;
            for (Direction direction : Direction.values()) {
                if (!pipe.connected(direction)) continue;
                BlockPos neighborPos = node.pos.relative(direction);
                if (!level.hasChunkAt(neighborPos)) continue;
                if (level.getBlockEntity(neighborPos) instanceof PipeStraightBlockEntity neighbor) {
                    if (neighbor.connected(direction.getOpposite()) && neighbor.rating().accepts(fluid) && visited.add(neighborPos)) {
                        List<BlockPos> path = new ArrayList<>(node.path);
                        path.add(neighborPos);
                        queue.addLast(new NetworkNode(neighborPos,
                            Math.min(node.limit, neighbor.maxTransfer()), List.copyOf(path)));
                    }
                    continue;
                }
                if (node.pos.equals(worldPosition) && direction == excludedSide) continue;
                IFluidHandler handler = pipe.handlerAt(neighborPos, direction.getOpposite());
                if (handler != null) result.add(new Endpoint(neighborPos, direction, pipe, handler,
                    node.limit, node.path));
            }
        }
        return result;
    }

    private boolean connected(Direction direction) {
        BlockState state = getBlockState();
        if (level == null || !level.hasChunkAt(worldPosition.relative(direction))) return false;
        if (state.hasProperty(PipeStraightBlock.property(direction))
                && state.getValue(PipeStraightBlock.property(direction))) return true;
        // The game can replace a pipe with another material before its visual connections update.
        return PipeStraightBlock.canConnect(level, worldPosition.relative(direction), direction);
    }

    private boolean canPull(Direction direction) {
        int side = 1 << direction.ordinal();
        return (inputSides & side) != 0
            || (outputSides & side) == 0 && (automaticOutputSides & side) == 0;
    }

    private boolean canPush(Direction direction) {
        int side = 1 << direction.ordinal();
        return (outputSides & side) != 0
            || (inputSides & side) == 0 && (automaticInputSides & side) == 0;
    }

    private void setAutomaticInput(Direction direction) {
        int side = 1 << direction.ordinal();
        if ((automaticInputSides & side) != 0 && (automaticOutputSides & side) == 0) return;
        automaticInputSides |= side;
        automaticOutputSides &= ~side;
        sync();
    }

    private void setAutomaticOutput(Direction direction) {
        int side = 1 << direction.ordinal();
        if ((inputSides & side) != 0 || (outputSides & side) != 0) return;
        if ((automaticOutputSides & side) != 0 && (automaticInputSides & side) == 0) return;
        automaticOutputSides |= side;
        automaticInputSides &= ~side;
        sync();
    }

    private void show(FluidStack fluid) {
        boolean changed = !FluidStack.isSameFluidSameComponents(displayFluid, fluid);
        displayFluid = fluid.copyWithAmount(1);
        if (displayTicks >= 0) displayTicks = DISPLAY_TICKS;
        if (changed) syncDisplay();
    }

    private void showPath(List<BlockPos> path, FluidStack fluid) {
        for (BlockPos pos : path) {
            if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof PipeStraightBlockEntity pipe) pipe.show(fluid);
        }
    }

    private void latchPath(PendingTransfer transfer, FluidStack fluid) {
        releaseLatchedPath();
        latchedPath = transfer.path;
        latchedSourcePos = transfer.sourcePos;
        latchedSourceSide = transfer.sourceSide;
        latchedFluid = fluid.copyWithAmount(1);
        latchedGraceTicks = 2;
        showPathPersistent(latchedPath, latchedFluid);
    }

    private void maintainLatchedPath() {
        if (latchedPath.isEmpty()) return;
        if (!pathConnected(latchedPath)) { releaseLatchedPath(); return; }
        if (latchedSourcePos == null) {
            if (pendingTransfer == null && latchedGraceTicks-- <= 0) {
                releaseLatchedPath();
                return;
            }
        } else {
            IFluidHandler source = handlerAt(latchedSourcePos, latchedSourceSide.getOpposite());
            FluidStack available = source == null ? FluidStack.EMPTY
                : source.drain(1, IFluidHandler.FluidAction.SIMULATE);
            if (available.isEmpty() || !FluidStack.isSameFluidSameComponents(available, latchedFluid)) {
                releaseLatchedPath();
                return;
            }
        }
        showPathPersistent(latchedPath, latchedFluid);
    }

    private void showPathPersistent(List<BlockPos> path, FluidStack fluid) {
        for (BlockPos pos : path) {
            if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof PipeStraightBlockEntity pipe) {
                pipe.show(fluid);
                pipe.displayTicks = -1;
            }
        }
    }

    private void releaseLatchedPath() {
        for (BlockPos pos : latchedPath) {
            if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof PipeStraightBlockEntity pipe && pipe.displayTicks < 0) {
                pipe.displayTicks = DISPLAY_TICKS;
            }
        }
        latchedPath = List.of();
        latchedSourcePos = null;
        latchedSourceSide = null;
        latchedFluid = FluidStack.EMPTY;
        latchedGraceTicks = 0;
    }

    private void tickDisplay() {
        if (displayFluid.isEmpty()) return;
        if (displayTicks < 0) return;
        if (displayTicks > 0) displayTicks--;
        if (displayTicks > 0) return;
        displayFluid = FluidStack.EMPTY;
        syncDisplay();
    }

    private IFluidHandler handlerAt(BlockPos pos, Direction preferredSide) {
        if (!level.hasChunkAt(pos)) return null;
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, preferredSide);
        var block = level.getBlockState(pos).getBlock();
        if (block instanceof IndustrialFluidPumpBlock || block instanceof TemporalExploiterBlock) return handler;
        if (handler != null) return handler;
        handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, null);
        if (handler != null) return handler;
        for (Direction side : Direction.values()) {
            handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side);
            if (handler != null) return handler;
        }
        return null;
    }

    private void sync() {
        setChanged();
        syncDisplay();
    }

    private void syncDisplay() {
        if (level != null) {
            BlockState state = level.getBlockState(worldPosition);
            level.sendBlockUpdated(worldPosition, state, state, 2);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        inputSides = tag.getInt("configuredInputSides");
        outputSides = tag.getInt("configuredOutputSides");
        automaticInputSides = tag.contains("automaticInputSides")
            ? tag.getInt("automaticInputSides") : tag.getInt("inputSides");
        automaticOutputSides = tag.contains("automaticOutputSides")
            ? tag.getInt("automaticOutputSides") : tag.getInt("outputSides");
        if (tag.get("displayFluid") instanceof CompoundTag fluidTag) {
            displayFluid = FluidStack.parseOptional(registries, fluidTag);
            displayTicks = tag.getInt("displayTicks");
        } else {
            displayFluid = FluidStack.EMPTY;
            displayTicks = 0;
        }
        pendingTransfer = null;
        legacyFluid = FluidStack.EMPTY;
        if (tag.get("legacyFluid") instanceof CompoundTag fluidTag) {
            legacyFluid = FluidStack.parseOptional(registries, fluidTag);
        } else if (tag.get("fluidTank") instanceof CompoundTag tankTag) {
            FluidTank oldTank = new FluidTank(15_000);
            oldTank.readFromNBT(registries, tankTag);
            legacyFluid = oldTank.getFluid().copy();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        savePortableState(tag, registries);
        tag.putInt("automaticInputSides", automaticInputSides);
        tag.putInt("automaticOutputSides", automaticOutputSides);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithFullMetadata(registries);
        if (!displayFluid.isEmpty()) {
            tag.put("displayFluid", displayFluid.save(registries));
            tag.putInt("displayTicks", displayTicks);
        }
        return tag;
    }

    private record NetworkNode(BlockPos pos, int limit, List<BlockPos> path) {}

    private record Endpoint(BlockPos pos, Direction side, PipeStraightBlockEntity pipe,
                            IFluidHandler handler, int limit, List<BlockPos> path) {}

    private record PendingTransfer(BlockPos sourcePos, Direction sourceSide, BlockPos destinationPos,
                                   Direction destinationSide, FluidStack fluid, List<BlockPos> path,
                                   int progress) {
        private PendingTransfer withProgress(int progress) {
            return new PendingTransfer(sourcePos, sourceSide, destinationPos, destinationSide,
                fluid, path, progress);
        }

    }

    private final class NetworkFluidHandler implements IFluidHandler {
        private final Direction side;

        private NetworkFluidHandler(@Nullable Direction side) {
            this.side = side;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return maxTransfer();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return rating().accepts(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return fillNetwork(resource, action, side);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
