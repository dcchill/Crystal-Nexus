package net.crystalnexus.radiation;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class RadiationQuery {
    private RadiationQuery() {}

    public static double getRadiationAt(Level level, BlockPos center) {
        return level instanceof ServerLevel server ? RadiationScan.sample(server, center).total() : 0;
    }
}
