package com.xeu.universalfilter;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Caches {
    private static final Logger LOGGER = LogManager.getLogger("universalfilter");

    private static volatile List<Pattern> compiled = List.of();

    //Rebuild the compiled regex cache. Safe to call on config load/reload.
    public static void refresh(List<? extends String> patterns) {
        List<Pattern> out = new ArrayList<>();
        for (String pattern : patterns) {
            try {
                out.add(Pattern.compile(pattern));
            } catch (PatternSyntaxException e) {
                LOGGER.warn("Invalid regex skipped: {}", pattern);
            }
        }
        compiled = List.copyOf(out);
    }

    public static List<Pattern> getCompiledPatterns() {
        return compiled;
    }
}