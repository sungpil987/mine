package io.github.sungpil987.minerpg.player;

import java.util.Locale;

public enum Activity {
    COMBAT(100, 180), MINING(8, 100), WOODCUTTING(3, 75), FARMING(2, 60), FISHING(8, 80);
    public final int defaultReward, defaultCap;
    Activity(int reward, int cap) { defaultReward = reward; defaultCap = cap; }
    public String id() { return name().toLowerCase(Locale.ROOT); }
}
