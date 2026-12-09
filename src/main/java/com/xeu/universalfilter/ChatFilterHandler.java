package com.xeu.universalfilter;

import java.util.regex.Pattern;

import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod.EventBusSubscriber(modid = "universalfilter")
public class ChatFilterHandler {

    //Environment never changes at runtime, so resolve it once.
    private static final boolean IS_DEDICATED_SERVER = FMLEnvironment.dist.isDedicatedServer();

    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        //Skip chat filtering if config doesn't match current environment
        if (!ModConfig.matchesEnvironment(IS_DEDICATED_SERVER)) return;

        String msg = event.getRawText(); //message sent in chat

        //Basic Filters
        for (String filter : ModConfig.BASIC_FILTERS.get()) {
            if (msg.contains(filter)) {
                event.setCanceled(true); //if message contains string, cancel event
                return;
            }
        }

        //Regex
        for (Pattern p : Caches.getCompiledPatterns()) {
            if (p.matcher(msg).find()) {
                event.setCanceled(true);
                return;
            }
        }
    }
}