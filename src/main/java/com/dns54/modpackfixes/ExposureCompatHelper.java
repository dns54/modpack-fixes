package com.dns54.modpackfixes;

import com.mojang.blaze3d.pipeline.RenderTarget;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public final class ExposureCompatHelper {
    private static final MethodHandle IS_CAPTURING;
    private static final MethodHandle GET_RENDER_TARGET;
    private static volatile boolean failed;

    static {
        MethodHandle isCapturing = null;
        MethodHandle getRenderTarget = null;
        try {
            Class<?> cls = Class.forName("io.github.mortuusars.exposure.client.capture.task.BackgroundScreenshotCaptureTask");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            isCapturing = lookup.findStatic(cls, "isCapturing", MethodType.methodType(boolean.class));
            getRenderTarget = lookup.findStatic(cls, "getRenderTarget", MethodType.methodType(RenderTarget.class));
        } catch (Throwable t) {
            ModpackFixes.LOGGER.warn("Could not bind Exposure BackgroundScreenshotCaptureTask for KubeJS compat: {}", t.toString());
        }
        IS_CAPTURING = isCapturing;
        GET_RENDER_TARGET = getRenderTarget;
    }

    private ExposureCompatHelper() {}

    public static void rebindIfCapturing() {
        if (failed || IS_CAPTURING == null || GET_RENDER_TARGET == null) {
            return;
        }
        try {
            if ((boolean) IS_CAPTURING.invokeExact()) {
                RenderTarget target = (RenderTarget) GET_RENDER_TARGET.invokeExact();
                if (target != null) {
                    target.bindWrite(false);
                }
            }
        } catch (Throwable t) {
            failed = true;
            ModpackFixes.LOGGER.error("Failed to rebind Exposure screenshot RenderTarget after KubeJS worldRender", t);
        }
    }
}
