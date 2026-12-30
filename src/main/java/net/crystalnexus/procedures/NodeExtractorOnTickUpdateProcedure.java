package net.crystalnexus.procedures;

import net.crystalnexus.block.entity.NodeExtractorBlockEntity;
import net.crystalnexus.extraction.NodeExtractionProcess;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;

public final class NodeExtractorOnTickUpdateProcedure {
    private NodeExtractorOnTickUpdateProcedure() {}

    public static void execute(LevelAccessor world, double x, double y, double z) {
        if (world instanceof ServerLevel level && level.getBlockEntity(BlockPos.containing(x, y, z)) instanceof NodeExtractorBlockEntity machine)
            NodeExtractionProcess.tickExtractor(level, machine);
    }
}
