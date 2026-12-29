package io.github.sungpil987.minerpg.equipment;
import java.util.Locale;
public enum CharmKind {
    IRON_RING(0),
    RIME_NECKLACE(1),
    STORM_BRACELET(2),
    WIND_EARRING(3),
    CRYPT_TALISMAN(4),
    GUARDIAN_BELT(5),
    PHOENIX_HEART(6),
    ABYSS_PEARL(6),
    STAR_FRAGMENT(6), CRYSTAL_AEGIS(6);
    public static final int SLOTS=7, MASK=1023;
    private final int slot;
    CharmKind(int slot){this.slot=slot;}
    public int slot(){return slot;}
    public String id(){return name().toLowerCase(Locale.ROOT);}
    public boolean relic(){return slot==6;}
    public static boolean fits(int slot,int kind){return slot>=0&&slot<SLOTS&&kind>=0&&kind<values().length&&values()[kind].slot==slot;}
    public static int discovered(int mask,CharmKind kind){return (mask&MASK)|(1<<kind.ordinal());}
}
