package net.crystalnexus.procedures;

import net.crystalnexus.radiation.RadiationLogic;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber
public final class TimeSickDegradeProcedure {
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0) return;
        long lastExposure = player.getPersistentData().getLong(RadiationLogic.LAST_EXPOSURE_TICK_TAG);
        if (player.level().getGameTime() - lastExposure > 25) RadiationLogic.recoverWithoutEffect(player);
    }
}
