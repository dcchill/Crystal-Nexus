package net.crystalnexus.block.entity;

import java.util.Locale;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.init.CrystalnexusModFluids;
import net.crystalnexus.item.LinkCardData;
import net.crystalnexus.reactor.ReactorBalance;
import net.crystalnexus.util.DirectionalFluidHandler;
import net.crystalnexus.util.MachineSync;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** Independent, latched protection and passive reserve coolant delivery through a real reactor port. */
public final class ReactorSafetyControllerBlockEntity extends BlockEntity {
    public static final int CAPACITY = 32_000;
    public static final int EMERGENCY_RATE = 1_000;
    public static final int TEST_VOLUME = 4_000;
    private static final int[] TRIP_TEMPERATURES = {850, 950, 1050};
    private final MachineSync sync = new MachineSync(this);
    private final FluidTank reserve = new FluidTank(CAPACITY, stack ->
        stack.is(Fluids.WATER) || stack.is(CrystalnexusModFluids.NITROGEN.get())) {
        @Override protected void onContentsChanged() { sync.changed(); }
    };
    private final IFluidHandler input = DirectionalFluidHandler.input(reserve);
    private @Nullable BlockPos target;
    private boolean tripped, available;
    private int thresholdIndex = 1, shortageTicks, testVolume;
    private String reason = "";
    private long lastTransferTick = Long.MIN_VALUE;

    public ReactorSafetyControllerBlockEntity(BlockPos pos, BlockState state) {
        super(CrystalnexusModBlockEntities.REACTOR_SAFETY_CONTROLLER.get(), pos, state);
    }
    public IFluidHandler fluid() { return input; }
    public boolean tripped() { return tripped; }
    public boolean alarm() { return tripped || target != null && !available; }
    public int threshold() { return TRIP_TEMPERATURES[thresholdIndex]; }
    public int reserveSignal() { return reserve.isEmpty() ? 0 : 1 + 14 * reserve.getFluidAmount() / CAPACITY; }
    public int deliveredTestVolume() { return testVolume; }

    public String status() {
        return String.format(Locale.ROOT, "%s · trip %d° · reserve %,d mB · test %,d/%,d mB",
            tripped ? "SCRAM: " + reason : target == null ? "Unlinked" : available ? "Armed" : "Reactor unavailable",
            threshold(), reserve.getFluidAmount(), testVolume, TEST_VOLUME);
    }

    public String link(Player player, LinkCardData.Destination link, boolean remove) {
        if (!(level instanceof ServerLevel server) || link == null) return "Link a card to the Reactor Computer";
        if (tripped) return "Reset the latched safety controller before changing its link";
        if (remove) {
            if (target == null || !target.equals(link.pos())) return "Reactor is not linked";
            target = null;
            available = false;
        } else {
            if (!server.dimension().location().toString().equals(link.dimension()) || !link.pos().closerThan(worldPosition, 65)
                    || !server.hasChunkAt(link.pos()) || !server.mayInteract(player, link.pos())
                    || !(server.getBlockEntity(link.pos()) instanceof ReactorComputerBlockEntity))
                return "Select a loaded Reactor Computer within 64 blocks";
            target = link.pos().immutable();
            available = true;
        }
        shortageTicks = 0;
        testVolume = 0;
        sync.changed();
        signalChanged();
        return remove ? "Reactor unlinked" : "Safety controller linked to " + target.toShortString();
    }

    @Nullable private ReactorComputerBlockEntity reactor() {
        return target != null && level != null && level.hasChunkAt(target)
            && level.getBlockEntity(target) instanceof ReactorComputerBlockEntity computer ? computer : null;
    }

    public String adjustOrReset() {
        if (!tripped) {
            thresholdIndex = (thresholdIndex + 1) % TRIP_TEMPERATURES.length;
            sync.changed();
            return status();
        }
        ReactorComputerBlockEntity reactor = reactor();
        if (reactor == null || !reactor.isScrammed() || reactor.getPersistentData().getDouble("heat") > ReactorBalance.RESET_TEMPERATURE
                || stopSignal()) return "Reset requires a cold SCRAM reactor and a clear stop signal";
        tripped = false;
        shortageTicks = 0;
        reason = "";
        sync.changed();
        signalChanged();
        return "Safety latch reset; reactor remains in SCRAM";
    }

    public boolean claimSafetyReport() {
        ReactorComputerBlockEntity reactor = reactor();
        if (reactor == null || !reactor.isScrammed() || reactor.getPersistentData().getDouble("heat") > ReactorBalance.RESET_TEMPERATURE
                || testVolume < TEST_VOLUME) return false;
        testVolume = 0;
        sync.changed();
        return true;
    }

    public void serverTick() {
        sync.tick();
        if (!(level instanceof ServerLevel server) || target == null) return;
        boolean oldAlarm = alarm();
        ReactorComputerBlockEntity reactor = reactor();
        available = reactor != null && reactor.getCachedLayout().valid && reactor.getPersistentData().getBoolean("canOpenInventory");
        if (reactor == null) {
            if (oldAlarm != alarm()) signalChanged();
            return;
        }
        var data = reactor.getPersistentData();
        double temperature = data.getDouble("heat");
        String reactorStatus = data.getString("reactorStatus");
        boolean shortage = available && !reactor.isScrammed() && (reactorStatus.equals("Coolant Limited") || reactorStatus.equals("Cooling Capacity Limited"));
        shortageTicks = shortage ? Math.min(40, shortageTicks + 1) : 0;
        if (!tripped) {
            if (stopSignal()) trip("External stop");
            else if (temperature >= threshold()) trip("Overtemperature");
            else if (!available && (temperature > ReactorBalance.RESET_TEMPERATURE || data.getDouble("lastFEt") > 0)) trip("Containment unavailable");
            else if (shortageTicks >= 40) trip("Cooling shortage");
            else if (reactor.isScrammed() && temperature > ReactorBalance.RESET_TEMPERATURE) trip("Reactor trip");
        }
        if (tripped) {
            if (!reactor.isScrammed()) reactor.scram();
            if (available && (temperature > ReactorBalance.AMBIENT_TEMPERATURE || data.getDouble("decayHeat") > 0))
                deliverReserve(server, reactor);
        }
        if (oldAlarm != alarm()) signalChanged();
    }

    private void trip(String cause) {
        tripped = true;
        reason = cause;
        sync.changed();
    }

    private boolean stopSignal() {
        return level != null && level.getSignal(worldPosition.below(), Direction.DOWN) > 0;
    }

    private void deliverReserve(ServerLevel server, ReactorComputerBlockEntity reactor) {
        if (reserve.isEmpty() || lastTransferTick == server.getGameTime()) return;
        for (Direction side : Direction.values()) {
            BlockPos pos = worldPosition.relative(side);
            if (!server.hasChunkAt(pos) || !(server.getBlockEntity(pos) instanceof MachineFluidInputBlockEntity port)
                    || !port.isBoundTo(reactor.getBlockPos())) continue;
            FluidStack offered = reserve.getFluid().copyWithAmount(Math.min(EMERGENCY_RATE, reserve.getFluidAmount()));
            int accepted = port.getFluidInput().fill(offered, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) continue;
            int moved = port.getFluidInput().fill(offered.copyWithAmount(accepted), IFluidHandler.FluidAction.EXECUTE);
            if (moved <= 0) continue;
            reserve.drain(moved, IFluidHandler.FluidAction.EXECUTE);
            lastTransferTick = server.getGameTime();
            testVolume = Math.min(TEST_VOLUME, testVolume + moved);
            sync.changed();
            break;
        }
    }

    private void signalChanged() {
        if (level != null && !level.isClientSide()) {
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
            sync.changed();
        }
    }

    public void savePortableState(CompoundTag tag, HolderLookup.Provider registries) {
        if (!reserve.isEmpty()) tag.put("emergencyCoolant", reserve.getFluid().save(registries));
        tag.putInt("safetyThreshold", thresholdIndex);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        savePortableState(tag, registries);
        if (target != null) tag.putLong("reactorLink", target.asLong());
        tag.putBoolean("safetyTripped", tripped);
        tag.putString("safetyReason", reason);
        tag.putInt("shortageTicks", shortageTicks);
        tag.putInt("safetyTestVolume", testVolume);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        reserve.setFluid(FluidStack.parseOptional(registries, tag.getCompound("emergencyCoolant")));
        thresholdIndex = tag.contains("safetyThreshold") ? Math.clamp(tag.getInt("safetyThreshold"), 0, TRIP_TEMPERATURES.length - 1) : 1;
        target = tag.contains("reactorLink") ? BlockPos.of(tag.getLong("reactorLink")) : null;
        if (target != null && !target.closerThan(worldPosition, 65)) target = null;
        tripped = tag.getBoolean("safetyTripped");
        reason = tag.getString("safetyReason");
        shortageTicks = Math.clamp(tag.getInt("shortageTicks"), 0, 40);
        testVolume = Math.clamp(tag.getInt("safetyTestVolume"), 0, TEST_VOLUME);
        available = false;
        lastTransferTick = Long.MIN_VALUE;
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveWithFullMetadata(registries); }
}
