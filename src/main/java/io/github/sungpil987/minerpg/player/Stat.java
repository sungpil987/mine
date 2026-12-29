package io.github.sungpil987.minerpg.player;

import java.util.Locale;

/** Stable save and command IDs. Never rename without a migration. */
public enum Stat {
    STRENGTH, DEXTERITY, VITALITY, INTELLIGENCE, SPIRIT, LUCK;

    public static final int MAX_RANK = 100;

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public String translationKey() { return "mine_rpg.stat." + id(); }

    public double attackDamage(int rank) { return this == STRENGTH ? rank * 0.15 : 0; }
    public double attackSpeed(int rank) { return this == DEXTERITY ? rank * 0.02 : 0; }
    public double movementMultiplier(int rank) { return this == DEXTERITY ? rank * 0.002 : 0; }
    public double health(int rank) { return this == VITALITY ? rank * 0.4 : 0; }
    public double armor(int rank) { return this == SPIRIT ? rank * 0.1 : 0; }
    public double luck(int rank) { return this == LUCK ? rank * 0.05 : 0; }

    public static int monsterXp(int base, int intelligence) {
        if (base <= 0) return 0;
        int bounded = Math.max(0, Math.min(MAX_RANK, intelligence));
        return (int) Math.min(Integer.MAX_VALUE, Math.round(base * (1.0 + 0.005 * bounded)));
    }
}
