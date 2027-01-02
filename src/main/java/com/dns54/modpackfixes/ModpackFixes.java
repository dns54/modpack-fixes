package com.dns54.modpackfixes;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(ModpackFixes.MOD_ID)
public final class ModpackFixes {
    public static final String MOD_ID = "modpack_fixes";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public ModpackFixes(IEventBus modEventBus) {
        if (ModList.get().isLoaded("scorchful")) {
            modEventBus.addListener(ScorchfulPoiFix::onExtendPoiTypes);
        }
        if (FMLEnvironment.dist.isClient() && ModList.get().isLoaded("vanillabackport")) {
            modEventBus.addListener(LocatorBarLayer::onRegisterGuiLayers);
        }
        modEventBus.addListener((FMLLoadCompleteEvent event) -> NestedJarMemory.moveToDiskInBackground());
        LOGGER.info("Modpack Fixes loaded");
    }
}
