package io.github.sungpil987.minerpg.config;

import io.github.sungpil987.minerpg.player.Activity;
import net.minecraftforge.common.ForgeConfigSpec;
import java.util.EnumMap;

public final class GrowthConfig {
    public static final ForgeConfigSpec SPEC;
    private static final EnumMap<Activity, ForgeConfigSpec.IntValue> REWARDS = new EnumMap<>(Activity.class);
    private static final EnumMap<Activity, ForgeConfigSpec.IntValue> CAPS = new EnumMap<>(Activity.class);
    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("activity_xp");
        for (Activity activity : Activity.values()) {
            builder.push(activity.id());
            REWARDS.put(activity, builder.comment(activity == Activity.COMBAT
                ? "Percent of normal combat XP; 0 disables." : "RPG XP per successful eligible action; 0 disables.")
                .defineInRange(activity == Activity.COMBAT ? "reward_percent" : "reward", activity.defaultReward, 0, 1000));
            CAPS.put(activity, builder.comment("Maximum RPG XP per 1200 world ticks; 0 disables.")
                .defineInRange("cap_per_minute", activity.defaultCap, 0, 10000));
            builder.pop();
        }
        builder.pop();
        SPEC = builder.build();
    }
    private GrowthConfig() {}
    public static int reward(Activity activity) { return REWARDS.get(activity).get(); }
    public static int cap(Activity activity) { return CAPS.get(activity).get(); }
}
