package com.xeu.universalfilter;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("universalfilter")
public class UniversalChatFilter {
    public UniversalChatFilter() {
        ModLoadingContext.get().registerConfig(Type.COMMON, com.xeu.universalfilter.ModConfig.SERVER_SPEC);
        
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::onConfigEvent);
    }

    private void setup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ConsoleFilter::registerLoggerFilter);
    }

    //Rebuild the regex cache on initial load AND on config file changes.
    //Note: Reloading does NOT extend Loading, so listen for the base event.
    //Forge docs warn reloads may fire off-thread; Caches.refresh is thread-safe.
    private void onConfigEvent(final ModConfigEvent event) {
        if (event.getConfig().getSpec() == ModConfig.SERVER_SPEC) {
            Caches.refresh(ModConfig.REGEX_FILTERS.get());
        }
    }
}