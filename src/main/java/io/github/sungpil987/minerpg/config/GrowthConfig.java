package io.github.sungpil987.minerpg.config;

import io.github.sungpil987.minerpg.player.Activity;
import io.github.sungpil987.minerpg.player.GrowthRules;
import net.minecraftforge.common.ForgeConfigSpec;
import java.util.EnumMap;

public final class GrowthConfig {
    public static final ForgeConfigSpec SPEC;
    public static final EnumMap<io.github.sungpil987.minerpg.utility.UtilityOptions.Feature,ForgeConfigSpec.BooleanValue> UTILITY=new EnumMap<>(io.github.sungpil987.minerpg.utility.UtilityOptions.Feature.class);
    public static final ForgeConfigSpec.IntValue HARVEST_LIMIT, FOOD_THRESHOLD;
    public static final ForgeConfigSpec.IntValue XP_BASE, XP_STEP, STAT_REWARD, SKILL_REWARD;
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
        builder.push("progression");
        XP_BASE = builder.comment("XP needed at level 1. Nonempty current levels retain their previous requirement.").defineInRange("base_xp",100,1,GrowthRules.MAX_BASE);
        XP_STEP = builder.comment("Extra XP required per subsequent level.").defineInRange("xp_step",25,0,GrowthRules.MAX_STEP);
        STAT_REWARD = builder.comment("Stat points for future level-ups only.").defineInRange("stat_points_per_level",3,0,GrowthRules.MAX_STAT_REWARD);
        SKILL_REWARD = builder.comment("Skill points for future level-ups only.").defineInRange("skill_points_per_level",1,0,GrowthRules.MAX_SKILL_REWARD);
        builder.pop();
        builder.push("utility");
        for(var feature:io.github.sungpil987.minerpg.utility.UtilityOptions.Feature.values())
            UTILITY.put(feature,builder.define(feature.name().toLowerCase(java.util.Locale.ROOT),true));
        HARVEST_LIMIT=builder.defineInRange("harvest_limit",32,1,64);
        FOOD_THRESHOLD=builder.defineInRange("food_threshold",14,1,19);
        builder.pop();
        SPEC = builder.build();
    }
    private GrowthConfig() {}
    public static GrowthRules rules() { return new GrowthRules(XP_BASE.get(), XP_STEP.get(), STAT_REWARD.get(), SKILL_REWARD.get()); }
    public static int reward(Activity activity) { return REWARDS.get(activity).get(); }
    public static int cap(Activity activity) { return CAPS.get(activity).get(); }
}
