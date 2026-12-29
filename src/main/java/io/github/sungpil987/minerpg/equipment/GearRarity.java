package io.github.sungpil987.minerpg.equipment;

import java.util.Locale;
import net.minecraft.ChatFormatting;

/** Stable rarity IDs and integer weights; rank is not serialized as ordinal. */
public enum GearRarity {
    COMMON(5000, ChatFormatting.GRAY, 0),
    UNCOMMON(2500, ChatFormatting.GREEN, 1),
    RARE(1500, ChatFormatting.BLUE, 2),
    EPIC(700, ChatFormatting.LIGHT_PURPLE, 3),
    LEGENDARY(250, ChatFormatting.GOLD, 4),
    MYTHIC(45, ChatFormatting.RED, 5),
    TRANSCENDENT(5, ChatFormatting.WHITE, 6);

    public static final int TOTAL_WEIGHT = 10000;
    private final int weight, rank;
    private final ChatFormatting color;
    GearRarity(int weight, ChatFormatting color, int rank) {
        this.weight = weight; this.color = color; this.rank = rank;
    }
    public String id() { return name().toLowerCase(Locale.ROOT); }
    public String key() { return "mine_rpg.rarity." + id(); }
    public int weight() { return weight; }
    public ChatFormatting color() { return color; }
    public double meleeBonus() { return rank * .5; }
    public double armorBonus() { return rank * .5; }
    public double rangedMovementBonus() { return rank * .01; }

    public static GearRarity fromId(String id) {
        for (GearRarity rarity : values()) if (rarity.id().equals(id)) return rarity;
        return null;
    }

    /** Exactly one of 10000 equiprobable integer outcomes. */
    public static GearRarity roll(int value) {
        if (value < 0 || value >= TOTAL_WEIGHT) throw new IllegalArgumentException("rarity roll out of range");
        for (GearRarity rarity : values()) {
            if (value < rarity.weight) return rarity;
            value -= rarity.weight;
        }
        throw new IllegalStateException("Invalid rarity weights");
    }
}
