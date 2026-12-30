package net.crystalnexus.events;

import net.crystalnexus.CrystalnexusMod;
import net.crystalnexus.util.IndustrialHardwareState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

@EventBusSubscriber(modid = CrystalnexusMod.MODID)
public final class IndustrialHardwareEvents {
    @SubscribeEvent public static void onDrops(BlockDropsEvent event) {
        var machine = event.getBlockEntity();
        if (machine == null) return;
        for (var drop : event.getDrops()) {
            if (drop.getItem().is(machine.getBlockState().getBlock().asItem())) {
                IndustrialHardwareState.preserve(machine, drop.getItem());
                break;
            }
        }
    }
}
