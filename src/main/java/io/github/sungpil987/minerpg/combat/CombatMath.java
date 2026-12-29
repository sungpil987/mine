package io.github.sungpil987.minerpg.combat;

import io.github.sungpil987.minerpg.player.Stat;

/** Pure bounded formulas for authoritative combat. */
public final class CombatMath {
    private CombatMath() {}
    private static int rank(int rank) { return Math.max(0, Math.min(Stat.MAX_RANK, rank)); }
    public static int maxMana(int intelligence, int spirit) { return 40 + 2 * rank(intelligence) + rank(spirit); }
    public static int manaRegen(int spirit, int base) { return base <= 0 ? 0 : Math.min(100, base) + rank(spirit) / 10; }
    public static int critChance(int dexterity, int luck, int base) {
        return Math.min(5000, Math.max(0, Math.min(5000, base)) + rank(dexterity)*15 + rank(luck)*10);
    }
    public static boolean critical(int roll, int chance) {
        return roll >= 0 && roll < 10000 && roll < Math.max(0, Math.min(5000, chance));
    }
    public static float damage(float amount, float jobMultiplier, boolean critical, int critPercent) {
        if (!Float.isFinite(amount) || amount <= 0 || !Float.isFinite(jobMultiplier) || jobMultiplier <= 0) return amount;
        double multiplier = critical ? Math.max(100, Math.min(300, critPercent))/100.0 : 1.0;
        return (float)Math.min(Float.MAX_VALUE, amount * (double)jobMultiplier * multiplier);
    }
}
