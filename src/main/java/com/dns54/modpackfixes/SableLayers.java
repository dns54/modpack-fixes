package com.dns54.modpackfixes;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;

/** Decides whether Sable's extra pass after each terrain layer has anything to draw. */
public final class SableLayers {
    /** Enough calls to cover every layer of a few more frames. */
    private static final int TRAILING_PASSES = 64;

    private static final MethodHandle GET_CONTAINER;
    private static final MethodHandle GET_ALL_SUB_LEVELS;
    private static final MethodHandle SHADOWS_ENABLED;

    private static int trailingPasses = TRAILING_PASSES;

    static {
        MethodHandle getContainer = null;
        MethodHandle getAllSubLevels = null;
        MethodHandle shadowsEnabled = null;
        try {
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            Class<?> container = Class.forName("dev.ryanhcode.sable.api.sublevel.SubLevelContainer");
            Class<?> clientContainer = Class.forName("dev.ryanhcode.sable.api.sublevel.ClientSubLevelContainer");
            Class<?> shadows = Class.forName("dev.ryanhcode.sable.render.sky_light_shadow.SableSkyLightShadows");
            getContainer = lookup.findStatic(
                            container, "getContainer", MethodType.methodType(clientContainer, ClientLevel.class))
                    .asType(MethodType.methodType(Object.class, ClientLevel.class));
            getAllSubLevels = lookup.findVirtual(container, "getAllSubLevels", MethodType.methodType(List.class))
                    .asType(MethodType.methodType(List.class, Object.class));
            shadowsEnabled = lookup.findStatic(shadows, "isEnabled", MethodType.methodType(boolean.class));
        } catch (ReflectiveOperationException e) {
            ModpackFixes.LOGGER.warn("Sable changed, so its empty layer passes are not skipped", e);
            getContainer = null;
        }
        GET_CONTAINER = getContainer;
        GET_ALL_SUB_LEVELS = getAllSubLevels;
        SHADOWS_ENABLED = shadowsEnabled;
    }

    private SableLayers() {}

    /**
     * True when no sub-level exists. The pass also resets Sable's shader uniforms, so it keeps running
     * for a moment after the last sub-level is gone, and always while Sable's sky light shadows are on.
     */
    public static boolean canSkip(ClientLevel level) {
        if (GET_CONTAINER == null || level == null) {
            return false;
        }
        try {
            Object container = (Object) GET_CONTAINER.invokeExact(level);
            if (container == null) {
                return false;
            }
            List<?> subLevels = (List) GET_ALL_SUB_LEVELS.invokeExact(container);
            if (!subLevels.isEmpty() || (boolean) SHADOWS_ENABLED.invokeExact()) {
                trailingPasses = TRAILING_PASSES;
                return false;
            }
        } catch (Throwable e) {
            throw new IllegalStateException("Could not read Sable's sub-levels", e);
        }
        if (trailingPasses > 0) {
            trailingPasses--;
            return false;
        }
        return true;
    }
}
