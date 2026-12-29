package io.github.sungpil987.minerpg.adventure;
public final class QuestMath {
    private QuestMath(){}
    public static int increment(int current,int goal){return goal<=0?0:Math.min(goal,Math.max(0,Math.min(current,goal-1))+1);}
    public static boolean claimable(int count,int goal,boolean claimed){return goal>0&&count>=goal&&!claimed;}
}
