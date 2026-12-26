package net.nekoyuni.SimpleEnemyMod.config.common;

import net.minecraftforge.common.ForgeConfigSpec;
import net.nekoyuni.SimpleEnemyMod.stance.Stance;

public class FactionsConfig {

    public static ForgeConfigSpec.ConfigValue<Boolean> RU_UNITS_FRIENDLY;
    public static ForgeConfigSpec.ConfigValue<Boolean> US_UNITS_FRIENDLY;
    public static ForgeConfigSpec.ConfigValue<Boolean> TEAM_SYSTEM_ENABLED;
    public static ForgeConfigSpec.ConfigValue<Boolean> FRIENDLY_FIRE_BLOCKED;
    public static ForgeConfigSpec.ConfigValue<Integer> TEAM_CACHE_TICKS;
    public static ForgeConfigSpec.EnumValue<Stance> DEFAULT_STANCE_UNAFFILIATED;
    public static ForgeConfigSpec.EnumValue<Stance> DEFAULT_STANCE_SOLO;
    public static ForgeConfigSpec.ConfigValue<Integer> RETALIATION_TICKS;
    public static ForgeConfigSpec.ConfigValue<Boolean> RETALIATION_SHARED;
    public static ForgeConfigSpec.ConfigValue<Boolean> STANCE_COMMANDS_ENABLED;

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

        DEFAULT_STANCE_UNAFFILIATED = builder.comment("Default stance toward players without a team.")
                .defineEnum("defaultStanceVsUnaffiliated", Stance.HOSTILE);

        DEFAULT_STANCE_SOLO = builder.comment("Default stance while the PMC owner has no team.")
                .defineEnum("defaultStanceSolo", Stance.HOSTILE);

        RETALIATION_TICKS = builder.comment("How long (ticks) a neutral PMC stays hostile after being hurt.")
                .defineInRange("retaliationTicks", 600, 20, 72000);

        RETALIATION_SHARED = builder.comment("Share provocation among PMC units of the same owner.")
                .define("retaliationShared", true);

        STANCE_COMMANDS_ENABLED = builder.comment("Enable the /sem stance command.")
                .define("stanceCommandsEnabled", true);

        builder.pop();

    }
}
