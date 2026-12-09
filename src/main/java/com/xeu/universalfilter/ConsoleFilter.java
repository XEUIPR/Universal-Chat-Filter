package com.xeu.universalfilter;

import java.util.regex.Pattern;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.filter.AbstractFilter;
import org.apache.logging.log4j.core.LogEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;

public class ConsoleFilter {

    //Environment never changes at runtime, so resolve it once.
    private static final boolean IS_DEDICATED_SERVER = FMLEnvironment.dist.isDedicatedServer();

    public static void registerLoggerFilter() {
        LoggerContext context = (LoggerContext) LogManager.getContext(false);

        context.getConfiguration().addFilter(new AbstractFilter() {
            @Override
            public Result filter(LogEvent event) {
                if (event == null) return Result.NEUTRAL;

                //Skip filtering if target doesn't match the active environment
                if (!ModConfig.matchesEnvironment(IS_DEDICATED_SERVER)) return Result.NEUTRAL;

                String msg = event.getMessage().getFormattedMessage();
                String loggerName = event.getLoggerName();

                //Filter by Logger Name
                for (String logger : ModConfig.LOGGER_FILTERS.get()) {
                    if (loggerName != null && loggerName.contains(logger)) {
                        return Result.DENY;
                    }
                }

                //Filter by Basic Text
                for (String basic : ModConfig.BASIC_FILTERS.get()) {
                    if (msg.contains(basic)) {
                        return Result.DENY;
                    }
                }

                //Regex
                for (Pattern p : Caches.getCompiledPatterns()) {
                    if (p.matcher(msg).find()) {
                        return Result.DENY;
                    }
                }

                return Result.NEUTRAL;
            }
        });

        context.updateLoggers();
    }
}