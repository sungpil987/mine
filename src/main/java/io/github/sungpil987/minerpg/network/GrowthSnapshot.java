package io.github.sungpil987.minerpg.network;

import io.github.sungpil987.minerpg.player.*;
import io.github.sungpil987.minerpg.combat.CombatMath;
import net.minecraft.network.FriendlyByteBuf;
import java.util.List;
import java.util.ArrayList;

/** Immutable, display-only projection; never used to decide server rewards. */
public record GrowthSnapshot(int xp, int statPoints, int skillPoints, Job job,
                             int cooldown, boolean writable, List<Integer> ranks, int mana) {
    public GrowthSnapshot {
        ranks = List.copyOf(ranks);
        if (job == null || xp < 0 || xp > Progression.maxXp() || ranks.size() != Stat.values().length
                || statPoints < 0 || skillPoints < 0 || cooldown < 0 || cooldown > job.cooldownTicks())
            throw new IllegalArgumentException("Invalid growth snapshot");
        int earned = Progression.levelFor(xp) - 1;
        int spent = 0;
        for (int rank : ranks) {
            if (rank < 0 || rank > Stat.MAX_RANK) throw new IllegalArgumentException("Invalid rank");
            spent += rank;
        }
        if (mana < 0 || mana > CombatMath.maxMana(ranks.get(Stat.INTELLIGENCE.ordinal()), ranks.get(Stat.SPIRIT.ordinal())))
            throw new IllegalArgumentException("Invalid mana");
        if (statPoints > earned * Progression.STAT_POINTS_PER_LEVEL - spent
                || skillPoints > earned * Progression.SKILL_POINTS_PER_LEVEL
                || (job != Job.NONE && Progression.levelFor(xp) < Job.MIN_LEVEL))
            throw new IllegalArgumentException("Invalid growth budget");
    }
    public int level() { return Progression.levelFor(xp); }
    public int maxMana() { return CombatMath.maxMana(rank(Stat.INTELLIGENCE), rank(Stat.SPIRIT)); }
    public int rank(Stat stat) { return ranks.get(stat.ordinal()); }
    public static GrowthSnapshot capture(PlayerGrowth data, long now) {
        List<Integer> ranks = new ArrayList<>();
        for (Stat stat : Stat.values()) ranks.add(data.stat(stat));
        return new GrowthSnapshot(data.xp(), data.statPoints(), data.skillPoints(), data.job(),
            (int)data.skillRemaining(now), data.writable(), ranks, data.mana());
    }
    public static void encode(GrowthSnapshot value, FriendlyByteBuf buf) {
        buf.writeVarInt(value.xp); buf.writeVarInt(value.statPoints); buf.writeVarInt(value.skillPoints);
        buf.writeByte(value.job.ordinal()); buf.writeVarInt(value.cooldown); buf.writeBoolean(value.writable);
        for (int rank : value.ranks) buf.writeByte(rank);
        buf.writeVarInt(value.mana);
    }
    public static GrowthSnapshot decode(FriendlyByteBuf buf) {
        int xp = buf.readVarInt(), points = buf.readVarInt(), skill = buf.readVarInt();
        int job = buf.readUnsignedByte(), cooldown = buf.readVarInt();
        boolean writable = buf.readBoolean();
        if (job >= Job.values().length) throw new IllegalArgumentException("Invalid job");
        List<Integer> ranks = new ArrayList<>();
        for (Stat stat : Stat.values()) ranks.add((int)buf.readUnsignedByte());
        int mana = buf.readVarInt();
        if (buf.isReadable()) throw new IllegalArgumentException("Unexpected snapshot bytes");
        return new GrowthSnapshot(xp, points, skill, Job.values()[job], cooldown, writable, ranks, mana);
    }
}
