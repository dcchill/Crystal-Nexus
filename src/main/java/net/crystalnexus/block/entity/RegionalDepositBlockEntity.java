package net.crystalnexus.block.entity;

import java.util.Locale;
import net.crystalnexus.block.RegionalDepositBlock;
import net.crystalnexus.extraction.DepositKind;
import net.crystalnexus.init.CrystalnexusModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A deposit owns its reserve, so changing the machine above it never resets extraction. */
public final class RegionalDepositBlockEntity extends BlockEntity {
    public enum Grade {
        LEAN("Lean", 1), STANDARD("Standard", 2), RICH("Rich", 3);
        public final String label;
        public final int multiplier;
        Grade(String label, int multiplier) { this.label = label; this.multiplier = multiplier; }
    }

    private final DepositKind kind;
    private int grade = -1;
    private int remaining;

    public RegionalDepositBlockEntity(BlockPos pos, BlockState state) {
        super(CrystalnexusModBlockEntities.REGIONAL_DEPOSIT.get(), pos, state);
        kind = ((RegionalDepositBlock) state.getBlock()).kind();
    }

    /** Adjacent 8x8 chunk sectors share a stable grade for the same geological material. */
    public static Grade regionalGrade(long seed, long dimensionSalt, BlockPos pos, DepositKind kind) {
        long region = ((long) (pos.getX() >> 7) * 341873128712L) ^ ((long) (pos.getZ() >> 7) * 132897987541L);
        int roll = RandomSource.create(seed ^ dimensionSalt ^ region ^ ((long) kind.ordinal() * 0x9E3779B97F4A7C15L)).nextInt(4);
        return roll == 0 ? Grade.LEAN : roll == 3 ? Grade.RICH : Grade.STANDARD;
    }

    public void initialize() {
        if (grade >= 0 || !(level instanceof ServerLevel server)) return;
        grade = regionalGrade(server.getSeed(), server.dimension().location().hashCode(), worldPosition, kind).ordinal();
        remaining = initialReserve();
        setChanged();
    }

    public DepositKind kind() { return kind; }
    public Grade grade() { return grade < 0 ? Grade.STANDARD : Grade.values()[grade]; }
    public int initialReserve() { return kind.baseReserve() * grade().multiplier; }
    public int remaining() { return grade < 0 ? initialReserve() : remaining; }

    public int associatedOutput(int primaryAmount) {
        int interval = kind.byproductInterval();
        if (interval == 0) return 0;
        int used = initialReserve() - remaining();
        return (used + primaryAmount) / interval - used / interval;
    }

    public boolean withdraw(int amount) {
        initialize();
        if (grade < 0 || amount <= 0 || amount > remaining) return false;
        remaining -= amount;
        setChanged();
        return true;
    }

    public double radiationStrength() {
        return kind == DepositKind.BLUTONIUM ? 18.0 * remaining() / initialReserve() : 0;
    }

    public String survey() {
        initialize();
        String unit = kind.fluid() ? "mB" : "ore";
        return String.format(Locale.ROOT, "%s · %s grade · Y %d · %,d / %,d %s%s",
            kind.label(), grade().label, worldPosition.getY(), remaining(), initialReserve(), unit,
            remaining() == 0 ? " · exhausted" : kind.requiredHead() == 1 ? " · Azurine head" : kind.requiredHead() == 2 ? " · Ferrosteel head" : "");
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (grade >= 0) {
            tag.putInt("depositGrade", grade);
            tag.putInt("depositRemaining", remaining);
        }
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        grade = tag.contains("depositGrade") ? Math.clamp(tag.getInt("depositGrade"), 0, Grade.values().length - 1) : -1;
        remaining = grade < 0 ? 0 : Math.clamp(tag.getInt("depositRemaining"), 0, initialReserve());
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) { return saveWithFullMetadata(registries); }
}
