package io.github.sungpil987.minerpg.player;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import java.util.EnumMap;

/** Server-authoritative state. Future schemas are preserved but read-only. */
public final class PlayerGrowth {
    public static final int SCHEMA = 3;
    private int xp, statPoints, skillPoints;
    private final EnumMap<Stat, Integer> stats = new EnumMap<>(Stat.class);
    private CompoundTag futureData;
    private final ActivityBudget activityBudget = new ActivityBudget();

    public int xp() { return xp; }
    public int level() { return Progression.levelFor(xp); }
    public int statPoints() { return statPoints; }
    public int skillPoints() { return skillPoints; }
    public boolean writable() { return futureData == null; }
    public int stat(Stat stat) { return stats.getOrDefault(stat, 0); }
    public int spentStatPoints() { return stats.values().stream().mapToInt(Integer::intValue).sum(); }

    public int consumeActivity(Activity activity, long now, int requested, int cap) {
        return writable() ? activityBudget.consume(activity, now, requested, cap) : 0;
    }

    /** All or nothing; callers must be on the logical server thread. */
    public boolean invest(Stat stat, int amount) {
        if (!writable() || stat == null || amount <= 0 || amount > statPoints
                || amount > Stat.MAX_RANK - stat(stat)) return false;
        stats.put(stat, stat(stat) + amount);
        statPoints -= amount;
        return true;
    }

    public int grantXp(int amount) {
        if (amount <= 0 || !writable()) return 0;
        int oldXp = xp, oldLevel = level();
        xp = Progression.clampXp((long) xp + amount);
        int gained = level() - oldLevel;
        statPoints += gained * Progression.STAT_POINTS_PER_LEVEL;
        skillPoints += gained * Progression.SKILL_POINTS_PER_LEVEL;
        return xp - oldXp;
    }

    public CompoundTag save() {
        if (!writable()) return futureData.copy();
        CompoundTag tag = new CompoundTag();
        tag.putInt("schema_version", SCHEMA);
        tag.putInt("xp", xp);
        tag.putInt("stat_points", statPoints);
        tag.putInt("skill_points", skillPoints);
        CompoundTag ranks = new CompoundTag();
        for (Stat stat : Stat.values()) ranks.putInt(stat.id(), stat(stat));
        tag.put("stats", ranks);
        tag.put("activity_budget", activityBudget.save());
        return tag;
    }

    public void load(CompoundTag tag) {
        stats.clear();
        activityBudget.load(new CompoundTag());
        if (tag.getInt("schema_version") > SCHEMA) {
            futureData = tag.copy();
            xp = statPoints = skillPoints = 0;
            return;
        }
        futureData = null;
        xp = Progression.clampXp(tag.getLong("xp"));
        int earned = level() - 1;
        int budget = earned * Progression.STAT_POINTS_PER_LEVEL;
        if (tag.getInt("schema_version") >= 2) {
            CompoundTag ranks = tag.getCompound("stats");
            for (Stat stat : Stat.values()) {
                int rank = (int) Math.max(0L, Math.min((long) Math.min(Stat.MAX_RANK, budget), ranks.getLong(stat.id())));
                stats.put(stat, rank);
                budget -= rank;
            }
        }
        if (tag.getInt("schema_version") >= 3) activityBudget.load(tag.getCompound("activity_budget"));
        statPoints = boundedPoints(tag, "stat_points", budget);
        skillPoints = boundedPoints(tag, "skill_points", earned * Progression.SKILL_POINTS_PER_LEVEL);
    }

    private static int boundedPoints(CompoundTag tag, String key, int maximum) {
        if (!tag.contains(key, Tag.TAG_ANY_NUMERIC)) return maximum;
        return (int) Math.max(0L, Math.min((long) maximum, tag.getLong(key)));
    }

    public void copyFrom(PlayerGrowth other) { load(other.save()); }
}
