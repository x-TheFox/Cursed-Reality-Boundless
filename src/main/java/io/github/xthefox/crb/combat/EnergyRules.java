package io.github.xthefox.crb.combat;

/** Modulo scripts/index.js:2248–2296, scripts/traits.js:3–44 and functions/energyrefill:23–30. */
public final class EnergyRules {
    public static final int PASSIVE_INTERVAL = 60;
    public static final int CHARGE_DELAY_TICKS = 5;

    private EnergyRules() {}

    public record Context(int energyCap, boolean busy, boolean inDomain, boolean clashing,
                          boolean heavenlyRestriction, boolean burnout, boolean fasterCharge,
                          boolean extraordinaryOutput, boolean mechamaru, int sneakTicks, long gameTime) {}

    /** Passive recovery is a separate clock. The crouch branch can run inside a completed domain. */
    public static int gainThisTick(Context c) {
        int cap = c.energyCap();
        if (cap <= 0 || c.heavenlyRestriction() || c.busy() || c.clashing() || c.burnout()) return 0;
        int gain = 0;
        if (!c.inDomain() && c.gameTime() % PASSIVE_INTERVAL == 0) {
            gain = cap <= 10_000 ? Math.ceilDiv(cap, 240) : 100;
        }
        if (c.sneakTicks() < CHARGE_DELAY_TICKS) return gain;
        gain++;
        if (cap >= 150) gain++;
        if (cap >= 250) gain++;
        if (cap >= 500) gain += 2;
        if (cap >= 1000) gain += 3;
        if (c.fasterCharge()) gain += 2;
        if (c.extraordinaryOutput()) gain += 5;
        if (c.mechamaru() && cap >= 1000) gain += 10;
        return gain;
    }

    /** Settle exactly once, after all gains and costs. Never discount a minimum CE check. */
    public static int settle(int before, int current, boolean sixEyes) {
        if (sixEyes && before > current) return before - (before - current) / 20;
        return current;
    }
}
