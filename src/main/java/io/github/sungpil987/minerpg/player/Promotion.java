package io.github.sungpil987.minerpg.player;
import java.util.Locale;
public enum Promotion {
    NONE(Job.NONE), BERSERKER(Job.WARRIOR), SWORDMASTER(Job.WARRIOR),
    MARKSMAN(Job.RANGER), BEAST_HUNTER(Job.RANGER), ARCHMAGE(Job.MAGE), ELEMENTALIST(Job.MAGE),
    PALADIN(Job.KNIGHT), DARK_KNIGHT(Job.KNIGHT), SHADOW_LORD(Job.ASSASSIN), POISONER(Job.ASSASSIN),
    INQUISITOR(Job.PRIEST), LIGHT_GUARDIAN(Job.PRIEST), NECROMANCER(Job.SUMMONER), BEAST_MASTER(Job.SUMMONER), SPIRIT_KING(Job.SPIRITUALIST), NATURE_GUARDIAN(Job.SPIRITUALIST), BLAST_ALCHEMIST(Job.ALCHEMIST), SAGE(Job.ALCHEMIST), RUNE_KNIGHT(Job.SPELLBLADE), VOID_SWORDSMAN(Job.SPELLBLADE);
    public static final int MIN_LEVEL=15, REQUIRED_ACTIVE=2;
    private final Job job;
    Promotion(Job job){this.job=job;}
    public Job job(){return job;}
    public String id(){return name().toLowerCase(Locale.ROOT);}
    public String key(){return "mine_rpg.promotion."+id();}
    public static Promotion fromId(String id){for(var p:values())if(p.id().equals(id))return p;return NONE;}
    public boolean available(Job base,int level,int active){return this!=NONE&&job==base&&level>=MIN_LEVEL&&active>=REQUIRED_ACTIVE;}
}
