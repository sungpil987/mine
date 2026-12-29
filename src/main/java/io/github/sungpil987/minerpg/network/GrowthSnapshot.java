package io.github.sungpil987.minerpg.network;

import io.github.sungpil987.minerpg.player.*;
import io.github.sungpil987.minerpg.combat.CombatMath;
import net.minecraft.network.FriendlyByteBuf;
import java.util.List;
import java.util.ArrayList;

/** Explicit server level and current goal; clients never infer levels using local config. */
public record GrowthSnapshot(int xp, int statPoints, int skillPoints, Job job,
    int cooldown, boolean writable, List<Integer> ranks, int mana,
    int level, int levelXp, int requiredXp, int earnedStats, int earnedSkills, Promotion promotion, int activeRank, int passiveRank) {
    public GrowthSnapshot {
        ranks = List.copyOf(ranks);
        if(promotion==null||activeRank<0||activeRank>PlayerGrowth.MAX_SKILL_RANK||passiveRank<0||passiveRank>PlayerGrowth.MAX_SKILL_RANK
            ||(activeRank==0&&passiveRank>0)||(job==Job.NONE&&activeRank+passiveRank>0)
            ||(promotion!=Promotion.NONE&&!promotion.available(job,level,activeRank))
            ||(long)skillPoints+activeRank+passiveRank>earnedSkills)throw new IllegalArgumentException("Invalid skill tree");
        if (job == null || level < 1 || level > Progression.MAX_LEVEL
                || xp < 0 || xp > GrowthRules.MAX_TOTAL_XP || ranks.size() != Stat.values().length
                || statPoints < 0 || skillPoints < 0 || cooldown < 0 || cooldown > job.cooldownTicks()
                || (level == Progression.MAX_LEVEL ? requiredXp != 0 || levelXp != 0
                    : requiredXp < 1 || requiredXp > GrowthRules.MAX_REQUIREMENT || levelXp < 0 || levelXp >= requiredXp)
                || xp < level - 1 + levelXp || xp > (level - 1)*GrowthRules.MAX_REQUIREMENT + levelXp
                || earnedStats < 0 || earnedStats > (level-1)*GrowthRules.MAX_STAT_REWARD
                || earnedSkills < 0 || earnedSkills > (level-1)*GrowthRules.MAX_SKILL_REWARD)
            throw new IllegalArgumentException("Invalid growth snapshot");
        int spent = 0;
        for (int rank : ranks) {
            if (rank < 0 || rank > Stat.MAX_RANK) throw new IllegalArgumentException("Invalid rank");
            spent += rank;
        }
        if (mana < 0 || mana > CombatMath.maxMana(ranks.get(Stat.INTELLIGENCE.ordinal()), ranks.get(Stat.SPIRIT.ordinal()))
            || statPoints > earnedStats - spent || skillPoints > earnedSkills
            || (job != Job.NONE && level < Job.MIN_LEVEL))
            throw new IllegalArgumentException("Invalid growth budget");
    }
    public GrowthSnapshot(int xp,int statPoints,int skillPoints,Job job,int cooldown,boolean writable,List<Integer> ranks,int mana,
        int level,int levelXp,int requiredXp,int earnedStats,int earnedSkills){
        this(xp,statPoints,skillPoints,job,cooldown,writable,ranks,mana,level,levelXp,requiredXp,earnedStats,earnedSkills,Promotion.NONE,0,0);
    }
    public int maxMana() { return CombatMath.maxMana(rank(Stat.INTELLIGENCE), rank(Stat.SPIRIT)); }
    public int rank(Stat stat) { return ranks.get(stat.ordinal()); }
    public static GrowthSnapshot capture(PlayerGrowth data, long now) {
        List<Integer> ranks = new ArrayList<>();
        for (Stat stat : Stat.values()) ranks.add(data.stat(stat));
        return new GrowthSnapshot(data.xp(), data.statPoints(), data.skillPoints(), data.job(),
            (int)data.skillRemaining(now), data.writable(), ranks, data.mana(), data.level(),
            data.levelXp(), data.requiredXp(), data.earnedStats(), data.earnedSkills(),data.promotion(),data.activeRank(),data.passiveRank());
    }
    public static void encode(GrowthSnapshot value, FriendlyByteBuf buf) {
        buf.writeVarInt(value.xp); buf.writeVarInt(value.statPoints); buf.writeVarInt(value.skillPoints);
        buf.writeByte(value.job.ordinal()); buf.writeVarInt(value.cooldown); buf.writeBoolean(value.writable);
        for (int rank : value.ranks) buf.writeByte(rank);
        buf.writeVarInt(value.mana); buf.writeVarInt(value.level); buf.writeVarInt(value.levelXp);
        buf.writeVarInt(value.requiredXp); buf.writeVarInt(value.earnedStats); buf.writeVarInt(value.earnedSkills);buf.writeByte(value.promotion.ordinal());buf.writeByte(value.activeRank);buf.writeByte(value.passiveRank);
    }
    public static GrowthSnapshot decode(FriendlyByteBuf buf) {
        int xp = buf.readVarInt(), points = buf.readVarInt(), skill = buf.readVarInt();
        int job = buf.readUnsignedByte(), cooldown = buf.readVarInt();
        boolean writable = buf.readBoolean();
        if (job >= Job.values().length) throw new IllegalArgumentException("Invalid job");
        List<Integer> ranks = new ArrayList<>();
        for (Stat stat : Stat.values()) ranks.add((int)buf.readUnsignedByte());
        int mana = buf.readVarInt(), level = buf.readVarInt(), progress = buf.readVarInt();
        int required = buf.readVarInt(), earnedStats = buf.readVarInt(), earnedSkills = buf.readVarInt();
        int promotion=buf.readUnsignedByte(),active=buf.readUnsignedByte(),passive=buf.readUnsignedByte();
        if(promotion>=Promotion.values().length)throw new IllegalArgumentException("Invalid promotion");
        if (buf.isReadable()) throw new IllegalArgumentException("Unexpected snapshot bytes");
        return new GrowthSnapshot(xp, points, skill, Job.values()[job], cooldown, writable, ranks, mana,
            level, progress, required, earnedStats, earnedSkills,Promotion.values()[promotion],active,passive);
    }
}
