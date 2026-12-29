package io.github.sungpil987.minerpg.player;

import java.util.Locale;

/** Stable class IDs. NONE is the unrestricted starting state. */
public enum Job {
    NONE(0), WARRIOR(200), RANGER(160), MAGE(100);

    public static final int MIN_LEVEL = 3;
    private final int cooldownTicks;
    Job(int cooldownTicks) { this.cooldownTicks = cooldownTicks; }
    public String id() { return name().toLowerCase(Locale.ROOT); }
    public String key() { return "mine_rpg.job." + id(); }
    public String descriptionKey() { return key() + ".description"; }
    public int cooldownTicks() { return cooldownTicks; }

    public static Job fromId(String id) {
        for (Job job : values()) if (job.id().equals(id)) return job;
        return NONE;
    }

    public float damageMultiplier(boolean melee, boolean arrow, boolean magic) {
        return switch (this) {
            case WARRIOR -> melee ? 1.15F : 1F;
            case RANGER -> arrow ? 1.20F : 1F;
            case MAGE -> magic ? 1.25F : 1F;
            default -> 1F;
        };
    }

    public float arcaneDamage(int intelligence) {
        return this == MAGE ? 5F + 0.08F * Math.max(0, Math.min(Stat.MAX_RANK, intelligence)) : 0F;
    }
}
