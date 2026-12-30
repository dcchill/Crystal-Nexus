package net.crystalnexus.energy;

/** One aggregate allowance per game tick, independent of the number of callers or capability faces. */
public final class TickTransferBudget {
    private long tick = Long.MIN_VALUE;
    private int used;

    public int remaining(long now, int limit) {
        if (tick != now) { tick = now; used = 0; }
        return Math.max(0, limit - used);
    }

    public void refund(long now, int amount) {
        if (tick == now) used = Math.max(0, used - Math.max(0, amount));
    }

    public void spend(long now, int amount) {
        if (tick != now) { tick = now; used = 0; }
        used = Math.addExact(used, amount);
    }
}
