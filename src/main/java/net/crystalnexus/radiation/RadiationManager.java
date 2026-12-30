package net.crystalnexus.radiation;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class RadiationManager {
    private static final Set<IRadiationSource> SOURCES = new HashSet<>();

    private RadiationManager() {}

    public static void register(IRadiationSource source) { SOURCES.add(source); }
    public static void unregister(IRadiationSource source) { SOURCES.remove(source); }

    public static double getRadiationAt(Level level, BlockPos pos) {
        return RadiationQuery.getRadiationAt(level, pos);
    }

    static void collect(Level level, BlockPos center, int radius, int height, List<RadiationScan.Source> result) {
        Iterator<IRadiationSource> iterator = SOURCES.iterator();
        while (iterator.hasNext()) {
            IRadiationSource source = iterator.next();
            if (source == null || !source.isValid()) {
                iterator.remove();
                continue;
            }
            if (source.getLevel() != level) continue;
            BlockPos pos = source.getRadiationPos();
            if (Math.abs(pos.getY() - center.getY()) <= height
                && pos.closerThan(center, Math.min(radius, source.getRadiationRadius())))
                result.add(new RadiationScan.Source(pos.immutable(), source.getRadiationStrength()));
        }
    }
}
