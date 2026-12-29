package io.github.sungpil987.minerpg.player;

/** Bounded server rules. Previously earned points and levels are never recalculated. */
public record GrowthRules(int baseXp, int stepXp, int statReward, int skillReward) {
    public static final int MAX_BASE = 10000, MAX_STEP = 1000, MAX_STAT_REWARD = 20, MAX_SKILL_REWARD = 10;
    public static final int MAX_REQUIREMENT = MAX_BASE + MAX_STEP * (Progression.MAX_LEVEL - 2);
    public static final int MAX_TOTAL_XP = (Progression.MAX_LEVEL - 1) * MAX_REQUIREMENT;
    public static final GrowthRules DEFAULT = new GrowthRules(100, 25, 3, 1);
    public GrowthRules {
        if (baseXp < 1 || baseXp > MAX_BASE || stepXp < 0 || stepXp > MAX_STEP
            || statReward < 0 || statReward > MAX_STAT_REWARD || skillReward < 0 || skillReward > MAX_SKILL_REWARD)
            throw new IllegalArgumentException("Invalid growth rules");
    }
    public int required(int level) {
        return level >= Progression.MAX_LEVEL ? 0 : baseXp + stepXp * Math.max(0, level - 1);
    }
    public static int bounded(long value, int min, int max) {
        return (int)Math.max(min, Math.min((long)max, value));
    }
}
