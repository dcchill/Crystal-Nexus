package net.crystalnexus.fluid.logistics;

/** Counts completed fluid transfers in the last twenty game ticks. */
public final class FluidFlowMeter {
    private static final int WINDOW = 20;
    private final long[] ticks = new long[WINDOW];
    private final int[] amounts = new int[WINDOW];

    public void record(long now, int amount) {
        if (amount <= 0) return;
        int index = Math.floorMod(now, WINDOW);
        if (ticks[index] != now) {
            ticks[index] = now;
            amounts[index] = 0;
        }
        amounts[index] += amount;
    }

    public int lastSecond(long now) {
        int total = 0;
        for (int i = 0; i < WINDOW; i++) {
            if (ticks[i] <= now && now - ticks[i] < WINDOW) total += amounts[i];
        }
        return total;
    }
}
