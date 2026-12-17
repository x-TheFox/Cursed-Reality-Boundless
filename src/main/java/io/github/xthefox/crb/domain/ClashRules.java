package io.github.xthefox.crb.domain;

/** domain_clash_main jumps from 152 to 999, then resolves at 1600. */
public final class ClashRules {
    public static final int INTRO = 150;
    public static final int DUEL = 600;
    public static final int RANGE = 50;
    public static final int LIMIT = 4;

    private ClashRules() {}

    /** scripts/domain_clashing.js measures whole health lost and rewards sustained crouching. */
    public static int step(int current, int cap, double loss, int sneak, int hostileShrines) {
        int result = current - (int) Math.floor(Math.max(0, loss)) - hostileShrines;
        if (sneak > 100 && (sneak - 1) % 5 == 0) result++;
        return Math.clamp(result, 0, cap);
    }
}
