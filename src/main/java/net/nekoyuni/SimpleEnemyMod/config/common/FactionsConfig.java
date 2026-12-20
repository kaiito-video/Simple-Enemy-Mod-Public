package net.nekoyuni.SimpleEnemyMod.config.common;

import net.minecraftforge.common.ForgeConfigSpec;

public class FactionsConfig {

    public static ForgeConfigSpec.ConfigValue<Boolean> RU_UNITS_FRIENDLY;
    public static ForgeConfigSpec.ConfigValue<Boolean> US_UNITS_FRIENDLY;
    public static ForgeConfigSpec.ConfigValue<Boolean> TEAM_SYSTEM_ENABLED;
    public static ForgeConfigSpec.ConfigValue<Boolean> FRIENDLY_FIRE_BLOCKED;
    public static ForgeConfigSpec.ConfigValue<Integer> TEAM_CACHE_TICKS;

    public static void init (ForgeConfigSpec.Builder builder) {
        builder.push("Factions");

        RU_UNITS_FRIENDLY = builder.comment("If true, Ru Units will be friendly with Players and PMC Units")
                .define("ruUnitsFriendly", false);

        US_UNITS_FRIENDLY = builder.comment("If true, Us Units will be friendly with Players and PMC Units")
                .define("usUnitsFriendly", false);

        TEAM_SYSTEM_ENABLED = builder.comment("If true, PMC units and players use scoreboard teams to decide friend or foe. If false, vanilla SEM behavior.")
                .define("teamSystemEnabled", false);

        FRIENDLY_FIRE_BLOCKED = builder.comment("If true, gun damage between same-team members is cancelled.")
                .define("friendlyFireBlocked", true);

        TEAM_CACHE_TICKS = builder.comment("How long (ticks) a team lookup is cached.")
                .defineInRange("teamCacheTicks", 40, 10, 200);

        builder.pop();

    }
}
