package io.github.sungpil987.minerpg.player;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** Server-authoritative state. Future schemas are preserved but read-only. */
public final class PlayerGrowth {
    public static final int SCHEMA = 1;
    private int xp, statPoints, skillPoints;
    private CompoundTag futureData;

    public int xp() { return xp; }
    public int level() { return Progression.levelFor(xp); }
    public int statPoints() { return statPoints; }
    public int skillPoints() { return skillPoints; }
    public boolean writable() { return futureData == null; }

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
        return tag;
    }

    public void load(CompoundTag tag) {
        if (tag.getInt("schema_version") > SCHEMA) {
            futureData = tag.copy();
            xp = statPoints = skillPoints = 0;
            return;
        }
        futureData = null;
        xp = Progression.clampXp(tag.getLong("xp"));
        int earned = level() - 1;
        statPoints = boundedPoints(tag, "stat_points", earned * Progression.STAT_POINTS_PER_LEVEL);
        skillPoints = boundedPoints(tag, "skill_points", earned * Progression.SKILL_POINTS_PER_LEVEL);
    }

    private static int boundedPoints(CompoundTag tag, String key, int maximum) {
        if (!tag.contains(key, Tag.TAG_ANY_NUMERIC)) return maximum;
        return (int) Math.max(0L, Math.min((long) maximum, tag.getLong(key)));
    }

    public void copyFrom(PlayerGrowth other) { load(other.save()); }
}
