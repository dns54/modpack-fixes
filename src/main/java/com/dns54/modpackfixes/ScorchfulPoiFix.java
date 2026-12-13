package com.dns54.modpackfixes;

import java.lang.reflect.Field;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.world.poi.ExtendPoiTypesEvent;

public final class ScorchfulPoiFix {
    private static volatile boolean legacyInitCancelled;

    private ScorchfulPoiFix() {}

    public static void markLegacyInitCancelled() {
        legacyInitCancelled = true;
    }

    @SuppressWarnings("unchecked")
    public static void onExtendPoiTypes(ExtendPoiTypesEvent event) {
        if (!legacyInitCancelled) {
            return;
        }
        try {
            Class<?> poiClass = Class.forName("com.github.thedeathlycow.scorchful.registry.SPointsOfInterest");
            Field field = poiClass.getField("SAND_CAULDRONS");
            Set<BlockState> sandCauldrons = (Set<BlockState>) field.get(null);
            if (sandCauldrons == null || sandCauldrons.isEmpty()) {
                return;
            }
            Set<BlockState> unregisteredStates = new LinkedHashSet<>();
            for (BlockState state : sandCauldrons) {
                if (PoiTypes.forState(state).isEmpty()) {
                    unregisteredStates.add(state);
                }
            }
            if (!unregisteredStates.isEmpty()) {
                event.addStatesToPoi(PoiTypes.LEATHERWORKER, unregisteredStates);
                ModpackFixes.LOGGER.info(
                        "Registered {} Scorchful sand cauldron block states to minecraft:leatherworker POI via ExtendPoiTypesEvent",
                        unregisteredStates.size()
                );
            }
        } catch (Throwable t) {
            ModpackFixes.LOGGER.error("Failed to register Scorchful sand cauldron POI states via ExtendPoiTypesEvent", t);
        }
    }
}
