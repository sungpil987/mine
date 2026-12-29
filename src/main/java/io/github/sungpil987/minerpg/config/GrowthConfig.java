package io.github.sungpil987.minerpg.config;

import io.github.sungpil987.minerpg.player.Activity;
import net.minecraftforge.common.ForgeConfigSpec;
import java.util.EnumMap;

public final class GrowthConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue CRIT_BASE, CRIT_DAMAGE, MANA_REGEN;
    public static final ForgeConfigSpec.BooleanValue CRIT_ENABLED;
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
        builder.push("combat");
        CRIT_ENABLED = builder.comment("Enable RPG critical hits, separate from vanilla critical hits.").define("critical_enabled", true);
        CRIT_BASE = builder.comment("Base RPG critical chance in basis points; 100 = 1%.").defineInRange("critical_base_bps", 500, 0, 5000);
        CRIT_DAMAGE = builder.comment("RPG critical damage percent of normal damage.").defineInRange("critical_damage_percent", 150, 100, 300);
        MANA_REGEN = builder.comment("Base mana per 20 active player ticks; 0 disables regeneration.").defineInRange("mana_regen", 2, 0, 100);
        builder.pop();
        SPEC = builder.build();
    }
    private GrowthConfig() {}
    public static int reward(Activity activity) { return REWARDS.get(activity).get(); }
    public static int cap(Activity activity) { return CAPS.get(activity).get(); }
}
