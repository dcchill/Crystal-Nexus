package net.crystalnexus.energy;

public interface RatedPowerPort {
    String TIER_TAG = "powerPortTier";
    PowerPortTier powerTier();
    boolean upgradePowerTier(PowerPortTier tier);
}
