package io.github.sungpil987.minerpg.player;

import net.minecraft.nbt.CompoundTag;
import io.github.sungpil987.minerpg.combat.CombatMath;
import net.minecraft.nbt.Tag;
import java.util.EnumMap;

/** Server-authoritative state. Future schemas are preserved but read-only. */
public final class PlayerGrowth {
    public static final int SCHEMA = 5;
    private int xp, statPoints, skillPoints;
    private final EnumMap<Stat, Integer> stats = new EnumMap<>(Stat.class);
    private CompoundTag futureData;
    private Job job = Job.NONE;
    private long jobSkillReadyAt;
    private int mana = CombatMath.maxMana(0, 0);
    private final ActivityBudget activityBudget = new ActivityBudget();

    public int xp() { return xp; }
    public int level() { return Progression.levelFor(xp); }
    public int statPoints() { return statPoints; }
    public int skillPoints() { return skillPoints; }
    public boolean writable() { return futureData == null; }
    public int stat(Stat stat) { return stats.getOrDefault(stat, 0); }
    public int spentStatPoints() { return stats.values().stream().mapToInt(Integer::intValue).sum(); }

    public Job job() { return job; }
    public int maxMana() { return CombatMath.maxMana(stat(Stat.INTELLIGENCE), stat(Stat.SPIRIT)); }
    public int mana() { return Math.min(mana, maxMana()); }
    public boolean regenerateMana(int amount) {
        if (!writable() || amount <= 0 || mana() >= maxMana()) return false;
        mana = (int)Math.min(maxMana(), (long)mana() + amount);
        return true;
    }

    public boolean chooseJob(Job selected) {
        if (!writable() || selected == null || selected == Job.NONE || job != Job.NONE || level() < Job.MIN_LEVEL)
            return false;
        job = selected;
        jobSkillReadyAt = 0;
        return true;
    }

    public long skillRemaining(long now) {
        if (job == Job.NONE || now < 0) return 0;
        if (jobSkillReadyAt <= now) return 0;
        return Math.min(job.cooldownTicks(), jobSkillReadyAt - now);
    }

    public boolean startJobSkill(long now) {
        if (!writable() || job == Job.NONE || now < 0 || now > Long.MAX_VALUE - job.cooldownTicks()
                || skillRemaining(now) > 0 || mana() < job.manaCost()) return false;
        mana = mana() - job.manaCost();
        jobSkillReadyAt = now + job.cooldownTicks();
        return true;
    }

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
        tag.putString("job", job.id());
        tag.putLong("job_skill_ready_at", jobSkillReadyAt);
        tag.putInt("mana", mana());
        return tag;
    }

    public void load(CompoundTag tag) {
        stats.clear();
        job = Job.NONE;
        jobSkillReadyAt = 0;
        mana = 0;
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
        if (tag.getInt("schema_version") >= 4) {
            job = Job.fromId(tag.getString("job"));
            if (job != Job.NONE && level() < Job.MIN_LEVEL) job = Job.NONE;
            if (job != Job.NONE) jobSkillReadyAt = Math.max(0L, tag.getLong("job_skill_ready_at"));
        }
        mana = tag.getInt("schema_version") >= 5 && tag.contains("mana", Tag.TAG_ANY_NUMERIC)
            ? (int)Math.max(0L, Math.min((long)maxMana(), tag.getLong("mana"))) : maxMana();
        statPoints = boundedPoints(tag, "stat_points", budget);
        skillPoints = boundedPoints(tag, "skill_points", earned * Progression.SKILL_POINTS_PER_LEVEL);
    }

    private static int boundedPoints(CompoundTag tag, String key, int maximum) {
        if (!tag.contains(key, Tag.TAG_ANY_NUMERIC)) return maximum;
        return (int) Math.max(0L, Math.min((long) maximum, tag.getLong(key)));
    }

    public void copyFrom(PlayerGrowth other) { load(other.save()); }
}
