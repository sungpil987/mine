package io.github.sungpil987.minerpg.player;

import net.minecraft.nbt.CompoundTag;

/** Executable regression checks, wired into Gradle check without external test dependencies. */
public final class GrowthChecks {
    private static void require(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        require(Progression.levelFor(-1) == 1, "negative XP");
        require(Progression.threshold(2) == 100, "first level");
        for (int level = 2; level <= Progression.MAX_LEVEL; level++) {
            int threshold = Progression.threshold(level);
            require(Progression.levelFor(threshold - 1) == level - 1, "before threshold");
            require(Progression.levelFor(threshold) == level, "at threshold");
        }
        require(Progression.xpRequired(100) == 0, "maximum level");
        PlayerGrowth data = new PlayerGrowth();
        require(data.grantXp(-50) == 0, "reject negative grant");
        require(data.grantXp(99) == 99 && data.level() == 1, "below level up");
        data.grantXp(1);
        require(data.level() == 2 && data.statPoints() == 3 && data.skillPoints() == 1, "level reward");
        PlayerGrowth restored = new PlayerGrowth();
        restored.load(data.save());
        require(restored.save().equals(data.save()), "NBT round trip");
        restored.copyFrom(data);
        restored.copyFrom(data);
        require(restored.statPoints() == 3, "copy is replacement, not addition");
        restored.grantXp(Integer.MAX_VALUE);
        require(restored.level() == 100 && restored.xp() == Progression.maxXp(), "bounded huge grant");
        require(restored.grantXp(100) == 0, "no gain at cap");
        require(restored.statPoints() == 297 && restored.skillPoints() == 99, "multi-level rewards");
        CompoundTag malformed = new CompoundTag();
        malformed.putLong("xp", -999);
        malformed.putInt("stat_points", Integer.MAX_VALUE);
        malformed.putInt("skill_points", -1);
        restored.load(malformed);
        require(restored.xp() == 0 && restored.statPoints() == 0 && restored.skillPoints() == 0, "corrupt bounds");
        CompoundTag future = new CompoundTag();
        future.putInt("schema_version", 99);
        future.putString("future_key", "preserve");
        restored.load(future);
        require(!restored.writable() && restored.grantXp(100) == 0 && restored.save().equals(future), "future schema preservation");
        require(!restored.invest(Stat.STRENGTH, 1), "future schema read-only");
        PlayerGrowth stats = new PlayerGrowth();
        CompoundTag legacy = new CompoundTag();
        legacy.putInt("schema_version", 1);
        legacy.putInt("xp", 100);
        legacy.putInt("stat_points", 3);
        legacy.putInt("skill_points", 1);
        stats.load(legacy);
        require(stats.statPoints() == 3 && stats.stat(Stat.STRENGTH) == 0, "v1 migration");
        require(!stats.invest(Stat.STRENGTH, -1) && !stats.invest(Stat.STRENGTH, 4), "invalid investment");
        require(stats.invest(Stat.STRENGTH, 2) && stats.invest(Stat.VITALITY, 1), "valid investment");
        require(stats.statPoints() == 0 && stats.spentStatPoints() == 3 && !stats.invest(Stat.LUCK, 1), "budget");
        restored.load(stats.save());
        require(restored.save().equals(stats.save()), "v2 round trip");
        restored.copyFrom(stats);
        require(restored.stat(Stat.STRENGTH) == 2 && restored.statPoints() == 0, "v2 clone");
        stats.grantXp(Integer.MAX_VALUE);
        require(stats.invest(Stat.STRENGTH, 98) && !stats.invest(Stat.STRENGTH, 1), "rank cap");
        require(stats.statPoints() + stats.spentStatPoints() == 297, "total earned");
        CompoundTag bad = stats.save();
        CompoundTag badRanks = new CompoundTag();
        for (Stat stat : Stat.values()) badRanks.putLong(stat.id(), Long.MAX_VALUE);
        bad.put("stats", badRanks);
        bad.putInt("stat_points", Integer.MAX_VALUE);
        restored.load(bad);
        require(restored.spentStatPoints() + restored.statPoints() <= 297, "malformed total budget");
        for (Stat stat : Stat.values()) require(restored.stat(stat) <= Stat.MAX_RANK, "malformed rank bound");
        require(Stat.monsterXp(20, 100) == 30 && Stat.monsterXp(20, 0) == 20, "intelligence XP");
        require(Math.abs(Stat.STRENGTH.attackDamage(10) - 1.5) < 0.00001, "strength damage");
        require(Math.abs(Stat.VITALITY.health(10) - 4) < 0.00001, "vitality health");
        require(Math.abs(Stat.DEXTERITY.attackSpeed(10) - 0.2) < 0.00001, "dexterity speed");
        require(Math.abs(Stat.DEXTERITY.movementMultiplier(10) - 0.02) < 0.00001, "dexterity movement");
        require(Math.abs(Stat.SPIRIT.armor(10) - 1) < 0.00001, "spirit armor");
        require(Math.abs(Stat.LUCK.luck(10) - 0.5) < 0.00001, "luck");
        ActivityBudget quota = new ActivityBudget();
        require(quota.consume(Activity.MINING, 100, 8, 10) == 8, "first activity");
        require(quota.consume(Activity.MINING, 101, 8, 10) == 2, "partial cap");
        require(quota.consume(Activity.MINING, 1299, 8, 10) == 0, "window cap");
        require(quota.consume(Activity.FARMING, 1299, 2, 10) == 2, "independent source");
        ActivityBudget savedQuota = new ActivityBudget();
        savedQuota.load(quota.save());
        require(savedQuota.consume(Activity.MINING, 1299, 8, 10) == 0, "persist cap");
        require(savedQuota.consume(Activity.MINING, 1300, 8, 10) == 8, "window reset");
        require(savedQuota.consume(Activity.MINING, 1301, 8, 0) == 0, "disabled cap");
        PlayerGrowth prior = new PlayerGrowth();
        prior.grantXp(100);
        prior.invest(Stat.STRENGTH, 2);
        CompoundTag v2 = prior.save();
        v2.putInt("schema_version", 2);
        v2.remove("activity_budget");
        prior.load(v2);
        require(prior.stat(Stat.STRENGTH) == 2 && prior.statPoints() == 1, "v2 migration");
        require(prior.consumeActivity(Activity.FISHING, 100, 8, 8) == 8, "growth quota");
        PlayerGrowth copy = new PlayerGrowth();
        copy.copyFrom(prior);
        require(copy.consumeActivity(Activity.FISHING, 101, 8, 8) == 0, "quota survives clone");
        PlacedBlocks placed = new PlacedBlocks();
        require(placed.mark(12) && placed.blocked(12) && !placed.mark(12), "placement recorded once");
        PlacedBlocks loaded = new PlacedBlocks();
        loaded.load(placed.save());
        require(loaded.blocked(12) && !loaded.blocked(13), "placement persisted");
        for (int i = 0; i <= PlacedBlocks.LIMIT; i++) loaded.mark(100L + i);
        require(loaded.blocked(-1L) && loaded.save().getBoolean("saturated"), "bounded fail closed");
        System.out.println("Mine RPG growth, stat and activity regression checks passed");
    }
}
