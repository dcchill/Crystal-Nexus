package net.crystalnexus.automation;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Objects;

/** A low-water mark starts replenishment; an active refill continues to the upper target. */
public record DepotStockTarget(ResourceLocation itemId, int low, int high, boolean processing,
                               boolean enabled, boolean refilling, String status) {
    public static final int MAX_TARGET = 1_000_000;
    public static final int MAX_BATCH = 4096;

    public DepotStockTarget {
        Objects.requireNonNull(itemId);
        if (low < 0 || high <= low || high > MAX_TARGET)
            throw new IllegalArgumentException("Stock levels must satisfy 0 <= low < high <= " + MAX_TARGET);
        status = Objects.requireNonNullElse(status, "Ready");
        if (status.length() > 240) status = status.substring(0, 240);
    }

    public DepotStockTarget(ResourceLocation itemId, int low, int high, boolean processing) {
        this(itemId, low, high, processing, true, false, "Ready");
    }

    public DepotStockTarget state(boolean refilling, String status) {
        return new DepotStockTarget(itemId, low, high, processing, enabled, refilling, status);
    }

    public DepotStockTarget enabled(boolean enabled) {
        return new DepotStockTarget(itemId, low, high, processing, enabled, enabled && refilling,
            enabled ? "Ready" : "Disabled");
    }

    public boolean needsRefill(long count) {
        return enabled && count < high && (refilling || count <= low);
    }

    public int requestAmount(long count) {
        return needsRefill(count) ? (int) Math.min(MAX_BATCH, (long) high - Math.max(0, count)) : 0;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("item", itemId.toString());
        tag.putInt("low", low);
        tag.putInt("high", high);
        tag.putBoolean("processing", processing);
        tag.putBoolean("enabled", enabled);
        tag.putBoolean("refilling", refilling);
        tag.putString("status", status);
        return tag;
    }

    @Nullable public static DepotStockTarget load(CompoundTag tag) {
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("item"));
        if (id == null) return null;
        try {
            return new DepotStockTarget(id, tag.getInt("low"), tag.getInt("high"),
                tag.getBoolean("processing"), tag.getBoolean("enabled"), tag.getBoolean("refilling"), tag.getString("status"));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
