package io.github.sungpil987.minerpg.content;
public enum EliteTrait {
    REGENERATION, VAMPIRIC, SWIFT, ARMORED, BERSERK, FROST, VENOM, FLAME;
    public static EliteTrait fromId(int id){return id>=0&&id<values().length?values()[id]:null;}
    public static int mask(int first,int second){return (1<<first)|(second>=0?1<<second:0);}
    public static boolean valid(int mask){return mask>0&&(mask&~255)==0&&Integer.bitCount(mask)<=2;}
}
