package net.crystalnexus.radiation;

import net.crystalnexus.init.CrystalnexusModMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class RadiationLogic {
    public static final String LAST_EXPOSURE_TICK_TAG = "lastRadiationExposureTick";
    public static final String DOSE_TAG = "timeSick";
    public static final double RECOVERY_PER_TICK = .5;

    private RadiationLogic() {}

    public static void recoverWithoutEffect(LivingEntity entity) {
        if (!entity.hasEffect(CrystalnexusModMobEffects.RADIATION_SICKNESS)) {
            var data = entity.getPersistentData();
            double dose = data.getDouble(DOSE_TAG);
            if (dose > 0) data.putDouble(DOSE_TAG, Math.max(0, dose - RECOVERY_PER_TICK * 20));
        }
    }

    public static void expose(LivingEntity entity, double radiation) {
        if (radiation < 6 || entity instanceof Player player && (player.isCreative() || player.isSpectator())) return;
        int amplifier = Math.min(4, (int) (radiation / 20));
        entity.addEffect(new MobEffectInstance(CrystalnexusModMobEffects.RADIATION_SICKNESS, 60, amplifier, true, true));
        entity.getPersistentData().putLong(LAST_EXPOSURE_TICK_TAG, entity.level().getGameTime());
    }
}
