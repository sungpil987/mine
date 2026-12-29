package io.github.sungpil987.minerpg.utility;
public final class UtilityMath {
    private UtilityMath(){}
    public static boolean protect(int maximum,int damage){return maximum>0&&damage>=maximum-1;}
    public static boolean hungry(int food,int threshold){return food>=0&&food<=threshold&&food<20;}
    public static int limit(int n){return Math.max(1,Math.min(64,n));}
}
