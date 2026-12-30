package net.crystalnexus.energy;

public enum PowerPortTier {
    STANDARD(131_072), FERROSTEEL(1_048_576), OBSIDRAX(8_388_608);

    private final int rate;
    PowerPortTier(int rate) { this.rate = rate; }
    public int rate() { return rate; }
    public static PowerPortTier read(String id) {
        for (PowerPortTier tier : values()) if (tier.name().equals(id)) return tier;
        return STANDARD;
    }
}
