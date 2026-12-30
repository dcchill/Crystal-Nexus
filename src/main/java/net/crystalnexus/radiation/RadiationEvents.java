package net.crystalnexus.radiation;

import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import net.crystalnexus.CrystalnexusMod;
import net.crystalnexus.init.CrystalnexusModItems;
import net.crystalnexus.init.CrystalnexusModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = CrystalnexusMod.MODID)
public final class RadiationEvents {
    private static final Map<ServerPlayer, RadiationScan.Reading> readings = new WeakHashMap<>();

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        for (ServerLevel level : event.getServer().getAllLevels()) {
            for (ServerPlayer player : level.players()) {
                if (level.getGameTime() % 20 == 0 || !readings.containsKey(player)) {
                    var sources = RadiationScan.collect(level, player.blockPosition(), RadiationScan.RANGE, RadiationScan.VERTICAL_RANGE);
                    var reading = RadiationScan.readingAt(level, player.blockPosition(), sources);
                    double inventory = 0;
                    for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++)
                        inventory += RadiationScan.itemStrength(player.getInventory().getItem(slot), level.registryAccess());
                    readings.put(player, new RadiationScan.Reading(reading.total() + inventory, reading.strongestPos()));
                    RadiationLogic.expose(player, reading.total() + inventory);
                    if (!sources.isEmpty()) {
                        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class,
                                new AABB(player.blockPosition()).inflate(24, 8, 24), entity -> !(entity instanceof ServerPlayer))) {
                            RadiationLogic.expose(entity, RadiationScan.readingAt(level, entity.blockPosition(), sources).total());
                        }
                    }
                }
                ItemStack stack = player.getMainHandItem();
                if (!stack.is(CrystalnexusModItems.GEIGER_COUNTER.get())
                        || !net.crystalnexus.item.ToolEnergy.consume(player, stack, 1, false)) continue;
                RadiationScan.Reading reading = readings.get(player);
                double radiation = Math.min(reading.total(), 200);
                double intensity = Math.min(radiation / 35, 1);
                int interval = Math.max(2, (int) (16 - intensity * 14));
                if (radiation > .01 && (level.getGameTime() % interval == 0 || level.random.nextFloat() < .02 * intensity)) {
                    level.playSound(null, player.blockPosition(), CrystalnexusModSounds.GEIGER_CLICK.get(), SoundSource.PLAYERS,
                        .6F + (float) (intensity * .9F), .95F + level.random.nextFloat() * .1F);
                }
                if (level.getGameTime() % 5 == 0) {
                    String direction = reading.strongestPos() == null ? "" : "  " + buildCompassBar(player, reading.strongestPos());
                    player.displayClientMessage(Component.literal(String.format(Locale.ROOT, "Radiation %.1f  |  Dose %.0f%s",
                        reading.total(), player.getPersistentData().getDouble(RadiationLogic.DOSE_TAG), direction))
                        .withStyle(getColorForRadiation(radiation)), true);
                }
            }
        }
    }

    private static String buildCompassBar(ServerPlayer player, BlockPos target) {
	
	    int size = 15;
	    int center = size / 2;
	
	    Vec3 playerPos = player.position();
	    Vec3 look = player.getLookAngle().normalize();
	
	    Vec3 toSource = new Vec3(
	            target.getX() + 0.5 - playerPos.x,
	            0,
	            target.getZ() + 0.5 - playerPos.z
	    ).normalize();
	
	    double dot = look.dot(toSource);
	
	    if (dot <= 0) {
	        return "================"; //
	    }
	
	    double cross = look.x * toSource.z - look.z * toSource.x;
	
	    int offset = (int)(cross * center);
	    offset = Math.max(-center, Math.min(center, offset));
	
	    int pointerIndex = center + offset;
	
	    StringBuilder bar = new StringBuilder();
	
	    for (int i = 0; i < size; i++) {
	        if (i == pointerIndex) {
	            bar.append("<>");
	        } else {
	            bar.append("=");
	        }
	    }
	
	    return bar.toString();
	}



    private static Style getColorForRadiation(double radiation) {

        if (radiation < 10)
            return Style.EMPTY.withColor(TextColor.fromRgb(0x55FF55)); 

        if (radiation < 25)
            return Style.EMPTY.withColor(TextColor.fromRgb(0xFFFF55)); 

        if (radiation < 50)
            return Style.EMPTY.withColor(TextColor.fromRgb(0xFFAA00)); 

        return Style.EMPTY.withColor(TextColor.fromRgb(0xFF5555)); 
    }


}
