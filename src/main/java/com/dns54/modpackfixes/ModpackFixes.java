package com.dns54.modpackfixes;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.AddPackFindersEvent;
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
        if (ModList.get().isLoaded("ascended_quark")) {
            modEventBus.addListener(ModpackFixes::addAscendedQuarkRecipes);
        }
        LOGGER.info("Modpack Fixes loaded");
    }

    /** Lowest priority, so Ascended Quark's own recipes win if it adds them back under the same names. */
    private static void addAscendedQuarkRecipes(AddPackFindersEvent event) {
        event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "packs/ascended_quark_recipes"),
                PackType.SERVER_DATA,
                Component.literal("Modpack Fixes: Ascended Quark recipes"),
                PackSource.BUILT_IN,
                true,
                Pack.Position.BOTTOM
        );
    }
}
