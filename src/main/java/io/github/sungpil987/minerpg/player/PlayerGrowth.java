package io.github.sungpil987.minerpg.player;

import net.minecraft.nbt.CompoundTag;
import io.github.sungpil987.minerpg.combat.CombatMath;
import net.minecraft.nbt.Tag;
import java.util.EnumMap;

/** Server-authoritative state. Future schemas are preserved but read-only. */
public final class PlayerGrowth {
    public static final int SCHEMA = 7;
    private int xp, statPoints, skillPoints;
    private int level = 1, levelXp, requiredXp = 100, earnedStats, earnedSkills;
    private final EnumMap<Stat, Integer> stats = new EnumMap<>(Stat.class);
    private CompoundTag futureData;
    private Job job = Job.NONE;
    private Promotion promotion=Promotion.NONE;
    private int activeRank,passiveRank;
    public static final int MAX_SKILL_RANK=5;
    private long jobSkillReadyAt;
    private int mana = CombatMath.maxMana(0, 0);
    private final ActivityBudget activityBudget = new ActivityBudget();

    public int xp() { return xp; }
    public int level() { return level; }
    public int levelXp() { return levelXp; }
    public int requiredXp() { return requiredXp; }
    public int earnedStats() { return earnedStats; }
    public int earnedSkills() { return earnedSkills; }

    /** Only an empty level may adopt a changed requirement. */
    public void prepareRules(GrowthRules rules) {
        if (writable() && levelXp == 0) requiredXp = rules.required(level);
    }
    public int statPoints() { return statPoints; }
    public int skillPoints() { return skillPoints; }
    public boolean writable() { return futureData == null; }
    public int stat(Stat stat) { return stats.getOrDefault(stat, 0); }
    public int spentStatPoints() { return stats.values().stream().mapToInt(Integer::intValue).sum(); }

    public Job job() { return job; }
    public Promotion promotion(){return promotion;}
    public int activeRank(){return activeRank;}
    public int passiveRank(){return passiveRank;}
    public boolean train(boolean passive){
        if(!writable()||job==Job.NONE||skillPoints<=0)return false;
        if(passive){if(activeRank<1||passiveRank>=MAX_SKILL_RANK)return false;passiveRank++;}
        else{if(activeRank>=MAX_SKILL_RANK)return false;activeRank++;}
        skillPoints--;return true;
    }
    public boolean promote(Promotion next){
        if(!writable()||promotion!=Promotion.NONE||next==null||!next.available(job,level(),activeRank))return false;
        promotion=next;return true;
    }
    public int maxMana() { return CombatMath.maxMana(stat(Stat.INTELLIGENCE), stat(Stat.SPIRIT)); }
    public int mana() { return Math.min(mana, maxMana()); }
    public boolean spendMana(int amount){
        if(!writable()||amount<=0||mana()<amount)return false;
        mana=mana()-amount;return true;
    }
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

    public int grantXp(int amount) { return grantXp(amount, GrowthRules.DEFAULT); }

    public int grantXp(int amount, GrowthRules rules) {
        if (amount <= 0 || !writable() || level >= Progression.MAX_LEVEL) return 0;
        prepareRules(rules);
        int oldXp = xp;
        while (amount > 0 && level < Progression.MAX_LEVEL) {
            int gain = Math.min(amount, requiredXp - levelXp);
            xp += gain;
            levelXp += gain;
            amount -= gain;
            if (levelXp == requiredXp) {
                level++;
                levelXp = 0;
                requiredXp = rules.required(level);
                earnedStats += rules.statReward();
                earnedSkills += rules.skillReward();
                statPoints += rules.statReward();
                skillPoints += rules.skillReward();
            }
        }
        return xp - oldXp;
    }

    public CompoundTag save() {
        if (!writable()) return futureData.copy();
        CompoundTag tag = new CompoundTag();
        tag.putInt("schema_version", SCHEMA);
        tag.putInt("xp", xp);
        tag.putInt("level", level);
        tag.putInt("level_xp", levelXp);
        tag.putInt("required_xp", requiredXp);
        tag.putInt("earned_stats", earnedStats);
        tag.putInt("earned_skills", earnedSkills);
        tag.putInt("stat_points", statPoints);
        tag.putInt("skill_points", skillPoints);
        CompoundTag ranks = new CompoundTag();
        for (Stat stat : Stat.values()) ranks.putInt(stat.id(), stat(stat));
        tag.put("stats", ranks);
        tag.put("activity_budget", activityBudget.save());
        tag.putString("job", job.id());
        tag.putString("promotion",promotion.id());
        tag.putInt("active_rank",activeRank);tag.putInt("passive_rank",passiveRank);
        tag.putLong("job_skill_ready_at", jobSkillReadyAt);
        tag.putInt("mana", mana());
        return tag;
    }

    public void load(CompoundTag tag) {
        stats.clear();
        level = 1; levelXp = earnedStats = earnedSkills = 0; requiredXp = 100;
        job = Job.NONE;
        promotion=Promotion.NONE;activeRank=passiveRank=0;
        jobSkillReadyAt = 0;
        mana = 0;
        activityBudget.load(new CompoundTag());
        if (tag.getInt("schema_version") > SCHEMA) {
            futureData = tag.copy();
            xp = statPoints = skillPoints = 0;
            return;
        }
        futureData = null;
        if (tag.getInt("schema_version") >= 6) {
            level = GrowthRules.bounded(tag.getLong("level"), 1, Progression.MAX_LEVEL);
            requiredXp = level == Progression.MAX_LEVEL ? 0 : GrowthRules.bounded(tag.getLong("required_xp"), 1, GrowthRules.MAX_REQUIREMENT);
            levelXp = requiredXp == 0 ? 0 : GrowthRules.bounded(tag.getLong("level_xp"), 0, requiredXp - 1);
            xp = GrowthRules.bounded(tag.getLong("xp"), level - 1 + levelXp,
                (level - 1) * GrowthRules.MAX_REQUIREMENT + levelXp);
            earnedStats = GrowthRules.bounded(tag.getLong("earned_stats"), 0, (level - 1) * GrowthRules.MAX_STAT_REWARD);
            earnedSkills = GrowthRules.bounded(tag.getLong("earned_skills"), 0, (level - 1) * GrowthRules.MAX_SKILL_REWARD);
        } else {
            xp = Progression.clampXp(tag.getLong("xp"));
            level = Progression.levelFor(xp);
            levelXp = Progression.xpInLevel(xp);
            requiredXp = Progression.xpRequired(level);
            earnedStats = (level - 1) * Progression.STAT_POINTS_PER_LEVEL;
            earnedSkills = (level - 1) * Progression.SKILL_POINTS_PER_LEVEL;
        }
        int budget = earnedStats;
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
        if(tag.getInt("schema_version")>=7&&job!=Job.NONE){
            activeRank=GrowthRules.bounded(tag.getLong("active_rank"),0,Math.min(MAX_SKILL_RANK,earnedSkills));
            passiveRank=activeRank==0?0:GrowthRules.bounded(tag.getLong("passive_rank"),0,Math.min(MAX_SKILL_RANK,earnedSkills-activeRank));
            var savedPromotion=Promotion.fromId(tag.getString("promotion"));
            if(savedPromotion.available(job,level(),activeRank))promotion=savedPromotion;
        }
        skillPoints = boundedPoints(tag, "skill_points", earnedSkills-activeRank-passiveRank);
    }

    private static int boundedPoints(CompoundTag tag, String key, int maximum) {
        if (!tag.contains(key, Tag.TAG_ANY_NUMERIC)) return maximum;
        return (int) Math.max(0L, Math.min((long) maximum, tag.getLong(key)));
    }

    public void copyFrom(PlayerGrowth other) { load(other.save()); }
}
