package net.crystalnexus.procedures;

import net.crystalnexus.block.entity.NodeMinerBlockEntity;
import net.crystalnexus.extraction.NodeExtractionProcess;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;

public final class NodeMinerOnTickUpdateProcedure {
    private NodeMinerOnTickUpdateProcedure() {}

    public static void execute(LevelAccessor world, double x, double y, double z) {
        if (world instanceof ServerLevel level && level.getBlockEntity(BlockPos.containing(x, y, z)) instanceof NodeMinerBlockEntity machine)
            NodeExtractionProcess.tickMiner(level, machine);
    }
}
