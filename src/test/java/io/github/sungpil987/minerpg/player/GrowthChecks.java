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
        System.out.println("Mine RPG growth regression checks passed");
    }
}
