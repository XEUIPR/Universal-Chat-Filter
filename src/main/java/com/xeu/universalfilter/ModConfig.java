package com.xeu.universalfilter;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ModConfig {
    private static final Logger LOGGER = LogManager.getLogger("universalfilter");
    public static final ForgeConfigSpec SERVER_SPEC;
    
    public static ForgeConfigSpec.ConfigValue<String> FILTER_TARGET;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> BASIC_FILTERS;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> REGEX_FILTERS;
    public static ForgeConfigSpec.ConfigValue<List<? extends String>> LOGGER_FILTERS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Universal Chat Filter configuration.",
                        "Messages matching any filter below are silently hidden.").push("filters");

        // Target environment --------------------------------------------------
        FILTER_TARGET = builder
                .comment("Where should the filters apply? One of: BOTH, SERVER, CLIENT.")
                .comment("CLIENT - use in singleplayer or when connected to a server; hides matching messages from your chat.")
                .comment("SERVER - use on a dedicated server; hides matching messages from the server console.")
                .comment("BOTH   - server-side only; hides matching messages from both the console and in-game chat.")
                .define("filterTarget", "BOTH", value -> {
                    if (!(value instanceof String)) return false; //null or wrong type: fall back to default
                    String target = ((String) value).toUpperCase(Locale.ROOT);
                    if (!target.equals("BOTH") && !target.equals("SERVER") && !target.equals("CLIENT")) {
                        LOGGER.error("Invalid filterTarget '{}' in config, expected BOTH, SERVER or CLIENT. Falling back to BOTH.", value);
                        return false;
                    }
                    return true;
                });

        // Plain-text filters --------------------------------------------------
        BASIC_FILTERS = builder
                .comment("Plain text filters: any console or chat message containing one of these strings is hidden.")
                .comment("Matching is case-sensitive.")
                .comment("Example: [\"secret word\", \"another word\"]")
                .defineListAllowEmpty(List.of("basicFilters"), ArrayList::new, o -> o instanceof String);

        // Regex filters -------------------------------------------------------
        REGEX_FILTERS = builder
                .comment("Regular expression filters: any console or chat message matching one of these patterns is hidden.")
                .comment("Uses Java regex syntax. Backslashes must be doubled in this file:")
                .comment("write \\\\a where a Java regex would use \\a.")
                .defineListAllowEmpty(List.of("regexFilters"), ArrayList::new, o -> o instanceof String);

        // Logger filters ------------------------------------------------------
        LOGGER_FILTERS = builder
                .comment("Logger name filters: any console message from a logger whose name contains one of these strings is hidden.")
                .comment("Useful for silencing spammy mods. Only affects the console, not in-game chat.")
                .comment("Example: [\"some_modid\"]")
                .defineListAllowEmpty(List.of("loggerFilters"), ArrayList::new, o -> o instanceof String);

        builder.pop();
        SERVER_SPEC = builder.build();
    }

    /**
     * Returns true if filtering should be active in the given environment.
     */
    public static boolean matchesEnvironment(boolean isDedicatedServer) {
        String target = FILTER_TARGET.get().toUpperCase(Locale.ROOT);
        return !(target.equals("SERVER") && !isDedicatedServer)
                && !(target.equals("CLIENT") && isDedicatedServer);
    }
}