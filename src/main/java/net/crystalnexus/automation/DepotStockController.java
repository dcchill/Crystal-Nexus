package net.crystalnexus.automation;

import net.crystalnexus.cli.DepotCraftingService;
import net.crystalnexus.data.DepotSavedData;
import net.crystalnexus.util.DepotNetwork;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;

import java.util.Map;
import java.util.WeakHashMap;

/** At most one planning attempt per depot per scan, rotating between configured targets. */
public final class DepotStockController {
    public static final int CHECK_INTERVAL = 100;
    private static final Map<DepotSavedData, Integer> NEXT = new WeakHashMap<>();

    private DepotStockController() {}

    public static void evaluate(ServerPlayer player, DepotSavedData depot) {
        var targets = depot.getStockTargets();
        if (targets.isEmpty()) return;
        int capacity = DepotNetwork.craftingJobCapacity(player);
        int start = Math.floorMod(NEXT.getOrDefault(depot, 0), targets.size());
        boolean attempted = false;
        for (int offset = 0; offset < targets.size(); offset++) {
            int index = (start + offset) % targets.size();
            DepotStockTarget target = targets.get(index);
            if (!target.enabled()) continue;
            long count = depot.getCount(target.itemId());
            boolean refill = target.needsRefill(count);
            var active = depot.getCraftingJobs().stream().filter(job -> job.targetId().equals(target.itemId())).findFirst();
            if (active.isPresent()) {
                depot.putStockTarget(target.state(refill, "Job #" + active.get().id() + " in progress"));
            } else if (!refill) {
                depot.putStockTarget(target.state(false, count >= target.high() ? "Target reached" : "Within stock band"));
            } else if (capacity <= 0) {
                depot.putStockTarget(target.state(true, "Waiting for powered crafting processor"));
            } else if (depot.getCraftingJobs().size() >= capacity) {
                depot.putStockTarget(target.state(true, "Waiting for free crafting job"));
            } else if (!attempted) {
                attempted = true;
                NEXT.put(depot, (index + 1) % targets.size());
                var item = BuiltInRegistries.ITEM.get(target.itemId());
                if (item == null || item == Items.AIR) {
                    depot.putStockTarget(target.state(true, "Item unavailable"));
                    continue;
                }
                int amount = target.requestAmount(count);
                var result = target.processing() ? DepotCraftingService.process(player, depot, item, amount)
                    : DepotCraftingService.craft(player, depot, item, amount);
                if (result.success() && result.job() != null) {
                    depot.putStockTarget(target.state(true, "Queued job #" + result.job().id() + " for " + result.job().amount()));
                } else {
                    String reason = String.join(" | ", result.details().stream().limit(5).toList());
                    depot.putStockTarget(target.state(true, "Blocked: " + (reason.isBlank() ? "No crafting route" : reason)));
                }
            } else {
                depot.putStockTarget(target.state(true, target.status().startsWith("Blocked:") ? target.status() : "Waiting for refill pass"));
            }
        }
    }
}
