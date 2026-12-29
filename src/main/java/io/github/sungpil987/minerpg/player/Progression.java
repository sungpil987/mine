package io.github.sungpil987.minerpg.player;

/** Pure, bounded progression math; no world or client dependencies. */
public final class Progression {
    public static final int MAX_LEVEL = 100;
    public static final int STAT_POINTS_PER_LEVEL = 3;
    public static final int SKILL_POINTS_PER_LEVEL = 1;

    private Progression() {}

    public static int threshold(int level) {
        int n = Math.max(0, Math.min(MAX_LEVEL - 1, level - 1));
        return 100 * n + 25 * n * (n - 1) / 2;
    }

    public static int maxXp() { return threshold(MAX_LEVEL); }

    public static int clampXp(long xp) {
        return (int) Math.max(0L, Math.min((long) maxXp(), xp));
    }

    public static int levelFor(int xp) {
        int clamped = clampXp(xp);
        int lo = 1, hi = MAX_LEVEL;
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2;
            if (threshold(mid) <= clamped) lo = mid;
            else hi = mid - 1;
        }
        return lo;
    }

    public static int xpInLevel(int xp) {
        int value = clampXp(xp);
        int level = levelFor(value);
        return value - threshold(level);
    }

    public static int xpRequired(int level) {
        int bounded = Math.max(1, Math.min(MAX_LEVEL, level));
        return bounded == MAX_LEVEL ? 0 : threshold(bounded + 1) - threshold(bounded);
    }
}
