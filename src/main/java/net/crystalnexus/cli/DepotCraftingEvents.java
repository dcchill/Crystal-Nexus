package net.crystalnexus.cli;

import net.crystalnexus.CrystalnexusMod;
import net.crystalnexus.data.DepotSavedData;
import net.crystalnexus.util.DepotNetwork;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = CrystalnexusMod.MODID)
public final class DepotCraftingEvents {
    private DepotCraftingEvents() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        for (var player : event.getServer().getPlayerList().getPlayers()) {
            DepotSavedData depot = DepotSavedData.get(player);
            if (event.getServer().getTickCount() % net.crystalnexus.automation.DepotStockController.CHECK_INTERVAL == 0)
                net.crystalnexus.automation.DepotStockController.evaluate(player, depot);
            int processors = DepotNetwork.craftingProcessorCount(player);
            if (processors <= 0) continue;
            for (DepotSavedData.CraftingJob job : depot.getCraftingJobs()) {
                DepotSavedData.CraftingJob completed = DepotProcessingService.tick(player, depot, job.id());
                if (completed == null) depot.advanceCraftingJob(job.id(), processors);
            }
        }
    }
}
