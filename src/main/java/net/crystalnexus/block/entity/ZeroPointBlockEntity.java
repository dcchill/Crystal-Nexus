package net.crystalnexus.block.entity;

import net.crystalnexus.block.ZeroPointBlock;
import net.crystalnexus.config.CrystalnexusConfig;
import net.crystalnexus.energy.GeneratorEnergyStorage;
import net.crystalnexus.energy.TickTransferBudget;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.multiblock.MultiblockPortTarget;
import net.crystalnexus.multiblock.ZeroPointLayout;
import net.crystalnexus.procedures.ZeroPointMultiblockCheckProcedure;
import net.crystalnexus.util.MachineSync;
import net.crystalnexus.world.inventory.ZeroPointMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

import javax.annotation.Nullable;

public class ZeroPointBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer, MultiblockPortTarget {
    public static final long STARTUP_COST = 4_000_000_000L;
    public static final int SYNC_TICKS = 200;
    private static final int CHARGE_STAGE = 2_000_000_000;
    private static final BlockPos[] INPUTS = {new BlockPos(0, 24, 0), new BlockPos(0, -24, 0)};
    private static final BlockPos[] OUTPUTS = {new BlockPos(24, 0, 0), new BlockPos(-24, 0, 0), new BlockPos(0, 0, 24), new BlockPos(0, 0, -24)};

    public final MachineSync machineSync = new MachineSync(this);
    private NonNullList<ItemStack> stacks = NonNullList.withSize(1, ItemStack.EMPTY);
    private boolean commissioned;
    private boolean legacy;
    private boolean formed;
    private int matchingBlocks;
    private long startupEnergy;
    private int synchronization;
    private long validatedTick = Long.MIN_VALUE;
    private final TickTransferBudget generation = new TickTransferBudget();

    public ZeroPointBlockEntity(BlockPos position, BlockState state) {
        super(CrystalnexusModBlockEntities.ZERO_POINT.get(), position, state);
    }

    public boolean isCommissioned() { return commissioned; }
    public boolean isLegacy() { return legacy; }
    public boolean isFormed() { return formed; }
    public int matchingBlocks() { return matchingBlocks; }
    public long startupEnergy() { return startupEnergy; }
    public int synchronization() { return synchronization; }
    public int outputLimit() { return CrystalnexusConfig.MACHINES.ZERO_POINT_MULTIBLOCK.maxContainmentOutput(); }

    public String status() {
        if (legacy) return getBlockState().getValue(ZeroPointBlock.BLOCKSTATE) == 2 ? "Legacy Zero Point online" : "Legacy containment incomplete";
        if (!formed) return "Containment incomplete";
        if (commissioned) return "Zero Point online";
        if (!isFreshStar(getItem(0))) return "Insert a fresh Zero Star";
        if (startupEnergy < STARTUP_COST) return "Charging containment";
        return "Synchronizing containment rings";
    }

    public static boolean isFreshStar(ItemStack stack) {
        return stack.is(CrystalnexusModItems.ZERO_STAR.get()) && stack.getDamageValue() == 0;
    }

    public boolean offerStar(ItemStack stack) {
        if (level == null || level.isClientSide() || legacy || commissioned || !isFreshStar(stack) || !getItem(0).isEmpty()) return false;
        setItem(0, stack.split(1));
        machineSync.changed();
        return true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ZeroPointBlockEntity machine) {
        if (level.isClientSide()) return;
        machine.machineSync.tick();
        ZeroPointMultiblockCheckProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ());
    }

    public void tickContainment() {
        if (!(level instanceof ServerLevel server) || legacy) return;
        validateContainment();
        if (formed && !commissioned && isFreshStar(getItem(0)) && startupEnergy == STARTUP_COST) {
            if (++synchronization >= SYNC_TICKS) {
                getItem(0).shrink(1);
                commissioned = true;
            }
            machineSync.dataChanged();
        }
        boolean active = formed && commissioned;
        ZeroPointMultiblockCheckProcedure.setControllerBlockstate(server, worldPosition, getBlockState(), active ? 2 : 1);
        if (!formed) return;
        if (active) {
            for (BlockPos offset : OUTPUTS) {
                if (server.getBlockEntity(worldPosition.offset(offset)) instanceof MachineEnergyOutputBlockEntity output) output.pushEnergy();
            }
            if (server.getGameTime() % CrystalnexusConfig.MACHINES.ZERO_POINT_MULTIBLOCK.soundCycleTicks() == 0)
                server.playSound(null, worldPosition, net.crystalnexus.init.CrystalnexusModSounds.ZERO_POINT_ACTIVE.get(), SoundSource.NEUTRAL, 1, 1);
        }
    }

    private void validateContainment() {
        if (level == null || level.isClientSide() || validatedTick == level.getGameTime()) return;
        validatedTick = level.getGameTime();
        int matches = 0;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (ZeroPointLayout.Entry entry : ZeroPointLayout.blocks()) {
            pos.setWithOffset(worldPosition, entry.offset());
            if (level.hasChunkAt(pos) && level.getBlockState(pos).is(entry.state().getBlock())) matches++;
        }
        boolean complete = matches == ZeroPointLayout.blocks().size();
        // Check every terminal before binding any of them. Two facilities cannot claim the same port.
        for (BlockPos offset : INPUTS) {
            BlockPos port = worldPosition.offset(offset);
            if (!level.hasChunkAt(port) || !(level.getBlockEntity(port) instanceof MachineEnergyInputBlockEntity input)
                    || !portAvailable(input.controllerPos())) complete = false;
        }
        for (BlockPos offset : OUTPUTS) {
            BlockPos port = worldPosition.offset(offset);
            if (!level.hasChunkAt(port) || !(level.getBlockEntity(port) instanceof MachineEnergyOutputBlockEntity output)
                    || !portAvailable(output.controllerPos())) complete = false;
        }
        for (BlockPos offset : INPUTS) {
            BlockPos port = worldPosition.offset(offset);
            if (level.hasChunkAt(port) && level.getBlockEntity(port) instanceof MachineEnergyInputBlockEntity input) {
                if (complete) input.bindController(worldPosition);
                else input.unbindController(worldPosition);
            }
        }
        for (BlockPos offset : OUTPUTS) {
            BlockPos port = worldPosition.offset(offset);
            if (level.hasChunkAt(port) && level.getBlockEntity(port) instanceof MachineEnergyOutputBlockEntity output) {
                if (complete) output.bindController(worldPosition);
                else output.unbindController(worldPosition);
            }
        }
        if (formed != complete || matchingBlocks != matches) {
            matchingBlocks = matches;
            formed = complete;
            machineSync.changed();
        }
    }

    private boolean portAvailable(@Nullable BlockPos owner) {
        return owner == null || owner.equals(worldPosition)
            || level.hasChunkAt(owner) && !(level.getBlockEntity(owner) instanceof MultiblockPortTarget);
    }

    @Override public boolean acceptsMultiblockPort(BlockPos pos) {
        if (level == null || legacy) return false;
        if (!level.isClientSide()) validateContainment();
        if (!formed) return false;
        BlockPos offset = pos.subtract(worldPosition);
        for (BlockPos input : INPUTS) if (input.equals(offset)) return true;
        for (BlockPos output : OUTPUTS) if (output.equals(offset)) return true;
        return false;
    }

    public void onControllerRemoved() {
        if (level == null || level.isClientSide() || legacy) return;
        formed = false;
        for (BlockPos offset : INPUTS) {
            BlockPos pos = worldPosition.offset(offset);
            if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof MachineEnergyInputBlockEntity input) input.unbindController(worldPosition);
        }
        for (BlockPos offset : OUTPUTS) {
            BlockPos pos = worldPosition.offset(offset);
            if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof MachineEnergyOutputBlockEntity output) output.unbindController(worldPosition);
        }
    }

    private boolean acceptingCharge() {
        if (level == null || legacy || commissioned) return false;
        if (!level.isClientSide()) validateContainment();
        return formed && isFreshStar(getItem(0)) && startupEnergy < STARTUP_COST;
    }

    private final IEnergyStorage chargePort = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) {
            if (!acceptingCharge() || level.isClientSide()) return 0;
            int accepted = Math.min(Math.max(0, amount), CHARGE_STAGE - getEnergyStored());
            if (!simulate && accepted > 0) {
                startupEnergy += accepted;
                machineSync.dataChanged();
            }
            return accepted;
        }
        @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
        // FE capabilities use int quantities. Present one two-billion-FE installment at a time.
        @Override public int getEnergyStored() {
            return startupEnergy >= STARTUP_COST ? CHARGE_STAGE : (int) (startupEnergy % CHARGE_STAGE);
        }
        @Override public int getMaxEnergyStored() { return CHARGE_STAGE; }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return acceptingCharge(); }
    };

    private int availableOutput() {
        if (level == null || legacy || !commissioned) return 0;
        if (!level.isClientSide()) validateContainment();
        return formed ? generation.remaining(level.getGameTime(), outputLimit()) : 0;
    }

    private final IEnergyStorage outputPort = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) { return 0; }
        @Override public int extractEnergy(int amount, boolean simulate) {
            if (level == null || level.isClientSide()) return 0;
            int extracted = Math.min(Math.max(0, amount), availableOutput());
            if (!simulate && extracted > 0) generation.spend(level.getGameTime(), extracted);
            return extracted;
        }
        @Override public int getEnergyStored() { return availableOutput(); }
        @Override public int getMaxEnergyStored() { return outputLimit(); }
        @Override public boolean canExtract() { return availableOutput() > 0; }
        @Override public boolean canReceive() { return false; }
    };

    @Override public IEnergyStorage multiblockEnergyInput() { return chargePort; }
    @Override public IEnergyStorage multiblockEnergyOutput() { return outputPort; }

    @Override public void loadAdditional(CompoundTag compound, HolderLookup.Provider lookupProvider) {
        super.loadAdditional(compound, lookupProvider);
        if (!tryLoadLootTable(compound)) stacks = NonNullList.withSize(1, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(compound, stacks, lookupProvider);
        if (compound.get("energyStorage") instanceof IntTag tag) energyStorage.deserializeNBT(lookupProvider, tag);
        commissioned = compound.contains("commissioned") ? compound.getBoolean("commissioned")
            : getBlockState().getValue(ZeroPointBlock.BLOCKSTATE) == 2 && getPersistentData().contains("progress");
        legacy = commissioned && (!compound.contains("layoutVersion") || compound.getInt("layoutVersion") == 1);
        formed = compound.getBoolean("formed");
        matchingBlocks = compound.getInt("matchingBlocks");
        startupEnergy = Math.clamp(compound.getLong("startupEnergy"), 0L, STARTUP_COST);
        synchronization = Math.clamp(compound.getInt("synchronization"), 0, SYNC_TICKS);
        validatedTick = Long.MIN_VALUE;
    }

    @Override public void saveAdditional(CompoundTag compound, HolderLookup.Provider lookupProvider) {
        super.saveAdditional(compound, lookupProvider);
        if (!trySaveLootTable(compound)) ContainerHelper.saveAllItems(compound, stacks, lookupProvider);
        compound.put("energyStorage", energyStorage.serializeNBT(lookupProvider));
        compound.putBoolean("commissioned", commissioned);
        compound.putInt("layoutVersion", legacy ? 1 : 2);
        compound.putBoolean("formed", formed);
        compound.putInt("matchingBlocks", matchingBlocks);
        compound.putLong("startupEnergy", startupEnergy);
        compound.putInt("synchronization", synchronization);
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookupProvider) { return saveWithFullMetadata(lookupProvider); }
    @Override public int getContainerSize() { return stacks.size(); }
    @Override public boolean isEmpty() { return getItem(0).isEmpty(); }
    @Override public Component getDefaultName() { return Component.literal("Zero Point"); }
    @Override public Component getDisplayName() { return getDefaultName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory) { return new ZeroPointMenu(id, inventory, this); }
    @Override protected NonNullList<ItemStack> getItems() { return stacks; }
    @Override protected void setItems(NonNullList<ItemStack> items) { stacks = items; }
    @Override public boolean canPlaceItem(int index, ItemStack stack) { return index == 0 && !legacy && !commissioned && isFreshStar(stack); }
    @Override public int[] getSlotsForFace(Direction side) { return new int[]{0}; }
    @Override public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) { return canPlaceItem(index, stack); }
    @Override public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) { return true; }

    private final GeneratorEnergyStorage energyStorage = new GeneratorEnergyStorage(CrystalnexusConfig.MACHINES.ZERO_POINT.capacity(), CrystalnexusConfig.MACHINES.ZERO_POINT.maxExtract(), machineSync::changed);
    public GeneratorEnergyStorage getEnergyStorage() { return energyStorage; }
}
