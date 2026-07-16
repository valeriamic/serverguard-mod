package com.example.examplemod;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

public class Config {

    public static final ForgeConfigSpec SPEC;


    public static ForgeConfigSpec.IntValue minIntervalSeconds;
    public static ForgeConfigSpec.IntValue maxIntervalSeconds;
    public static ForgeConfigSpec.IntValue responseTimeoutSeconds;

    // Whitelist mode: anything reported by the client that is NOT in these
    // lists is treated as a violation. Empty list = nothing is allowed, so
    // make sure to fill these in before enabling banOnViolation.
    public static ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> allowedModIds;
    public static ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> allowedResourcePackIds;

    // Actions
    public static ForgeConfigSpec.BooleanValue logOnly;
    public static ForgeConfigSpec.BooleanValue banOnViolation;
    public static ForgeConfigSpec.ConfigValue<String> alertCommand; // used when logOnly=true / as a staff ping alongside a ban
    public static ForgeConfigSpec.ConfigValue<String> banCommand;   // used when banOnViolation=true

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("recheck");
        minIntervalSeconds = builder
                .comment("Minimum delay (seconds) before a player's next mod/resourcepack-list recheck.")
                .defineInRange("minIntervalSeconds", 45, 5, 3600);
        maxIntervalSeconds = builder
                .comment("Maximum delay (seconds) before a player's next recheck. Each cycle picks a fresh random value in [min, max] so the timing can't be learned/timed around.")
                .defineInRange("maxIntervalSeconds", 240, 10, 7200);
        responseTimeoutSeconds = builder
                .comment("How long to wait for a recheck response before treating the player as a violation for not responding at all.")
                .defineInRange("responseTimeoutSeconds", 10, 2, 120);
        builder.pop();

        builder.push("whitelist");
        allowedModIds = builder
                .comment("Whitelist mode: the ONLY mod IDs a client is allowed to report, checked at every periodic recheck. Anything else present triggers a violation. Leave empty only if you intend to flag literally every mod (not recommended).")
                .defineList("allowedModIds", new java.util.ArrayList<>(), o -> o instanceof String);
        allowedResourcePackIds = builder
                .comment("Whitelist mode: the ONLY resource pack IDs a client is allowed to report, checked at every periodic recheck. Anything else present triggers a violation.")
                .defineList("allowedResourcePackIds", new java.util.ArrayList<>(), o -> o instanceof String);
        builder.pop();

        builder.push("actions");
        logOnly = builder
                .comment("If true, violations are only logged to console/log file, banCommand/alertCommand are never run. Set to false once you've verified your allowedModIds/allowedResourcePackIds lists are correct and complete, otherwise you WILL ban legitimate players.")
                .define("logOnly", true);
        banOnViolation = builder
                .comment("If true (and logOnly is false), banCommand runs automatically the moment a client reports a mod/resourcepack outside the whitelist, or fails to respond to a recheck in time.")
                .define("banOnViolation", false);
        banCommand = builder
                .comment("Command run (as console) on a violation when banOnViolation is true. %player% is replaced with the player's name, %reason% with a short description of what triggered it.")
                .define("banCommand", "ban %player% Unauthorized client modification detected: %reason%");
        alertCommand = builder
                .comment("Command run (as console) alongside/instead of banCommand, e.g. to ping staff. %player% and %reason% are substituted the same way.")
                .define("alertCommand", "tell @a[tag=staff] Possible cheat detected: %player% (%reason%)");
        builder.pop();

        SPEC = builder.build();
    }

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SPEC);
    }
}
