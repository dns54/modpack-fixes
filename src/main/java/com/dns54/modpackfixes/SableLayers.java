package com.dns54.modpackfixes;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;

/** Decides whether Sable's extra pass after each terrain layer has anything to draw. */
public final class SableLayers {
    private static final MethodHandle GET_CONTAINER;
    private static final MethodHandle GET_ALL_SUB_LEVELS;
    private static final MethodHandle SHADOWS_ENABLED;
    private static final MethodHandle SETUP_DYNAMIC_EFFECTS;

    private static boolean usable;

    static {
        MethodHandle getContainer = null;
        MethodHandle getAllSubLevels = null;
        MethodHandle shadowsEnabled = null;
        MethodHandle setupDynamicEffects = null;
        try {
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            Class<?> container = Class.forName("dev.ryanhcode.sable.api.sublevel.SubLevelContainer");
            Class<?> clientContainer = Class.forName("dev.ryanhcode.sable.api.sublevel.ClientSubLevelContainer");
            Class<?> shadows = Class.forName("dev.ryanhcode.sable.render.sky_light_shadow.SableSkyLightShadows");
            Class<?> dispatcher = Class.forName(
                    "dev.ryanhcode.sable.sublevel.render.dispatcher.VanillaSubLevelRenderDispatcher");
            getContainer = lookup.findStatic(
                            container, "getContainer", MethodType.methodType(clientContainer, ClientLevel.class))
                    .asType(MethodType.methodType(Object.class, ClientLevel.class));
            getAllSubLevels = lookup.findVirtual(container, "getAllSubLevels", MethodType.methodType(List.class))
                    .asType(MethodType.methodType(List.class, Object.class));
            shadowsEnabled = lookup.findStatic(shadows, "isEnabled", MethodType.methodType(boolean.class));
            setupDynamicEffects = lookup.findStatic(dispatcher, "setupDynamicEffects",
                    MethodType.methodType(void.class, ShaderInstance.class, boolean.class, boolean.class));
            usable = true;
        } catch (ReflectiveOperationException | LinkageError e) {
            giveUp(e);
        }
        GET_CONTAINER = getContainer;
        GET_ALL_SUB_LEVELS = getAllSubLevels;
        SHADOWS_ENABLED = shadowsEnabled;
        SETUP_DYNAMIC_EFFECTS = setupDynamicEffects;
    }

    private SableLayers() {}

    /**
     * True when no sub-level exists and Sable's sky light shadows are off. The pass has one side effect
     * that other blocks rely on, so that is done here instead.
     */
    public static boolean canSkip(ClientLevel level) {
        if (!usable || level == null) {
            return false;
        }
        try {
            Object container = (Object) GET_CONTAINER.invokeExact(level);
            if (container == null
                    || !((List<?>) (List) GET_ALL_SUB_LEVELS.invokeExact(container)).isEmpty()
                    || (boolean) SHADOWS_ENABLED.invokeExact()) {
                return false;
            }
            resetShaders();
            return true;
        } catch (Throwable t) {
            giveUp(t);
            return false;
        }
    }

    /**
     * Sable adds a sky light factor to Minecraft's terrain shaders, which falling blocks and other moving
     * blocks also use. It is 0 in a new shader, and only the pass sets it to 1. Shaders are replaced on
     * every resource reload and get their uniforms some time later, so this can't be done just once.
     */
    private static void resetShaders() throws Throwable {
        resetShader(GameRenderer.getRendertypeSolidShader());
        resetShader(GameRenderer.getRendertypeCutoutMippedShader());
        resetShader(GameRenderer.getRendertypeCutoutShader());
        resetShader(GameRenderer.getRendertypeTranslucentShader());
        resetShader(GameRenderer.getRendertypeTripwireShader());
    }

    private static void resetShader(ShaderInstance shader) throws Throwable {
        if (shader != null) {
            SETUP_DYNAMIC_EFFECTS.invokeExact(shader, false, false);
        }
    }

    private static void giveUp(Throwable cause) {
        usable = false;
        ModpackFixes.LOGGER.warn("Sable changed, so its empty layer passes are not skipped", cause);
    }
}
