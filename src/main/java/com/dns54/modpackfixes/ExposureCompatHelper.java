package com.dns54.modpackfixes;

import com.mojang.blaze3d.pipeline.RenderTarget;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public final class ExposureCompatHelper {
    private static boolean initialized;
    private static MethodHandle isCapturingHandle;
    private static MethodHandle getRenderTargetHandle;

    private ExposureCompatHelper() {}

    public static void rebindIfCapturing() {
        if (!initialized) {
            init();
        }
        if (isCapturingHandle == null || getRenderTargetHandle == null) {
            return;
        }
        try {
            if ((boolean) isCapturingHandle.invokeExact()) {
                RenderTarget target = (RenderTarget) getRenderTargetHandle.invokeExact();
                if (target != null) {
                    target.bindWrite(false);
                }
            }
        } catch (Throwable t) {
            ModpackFixes.LOGGER.error("Failed to rebind Exposure screenshot RenderTarget after KubeJS worldRender", t);
            isCapturingHandle = null;
            getRenderTargetHandle = null;
        }
    }

    private static void init() {
        initialized = true;
        try {
            Class<?> cls = Class.forName("io.github.mortuusars.exposure.client.capture.task.BackgroundScreenshotCaptureTask");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            isCapturingHandle = lookup.findStatic(cls, "isCapturing", MethodType.methodType(boolean.class));
            getRenderTargetHandle = lookup.findStatic(cls, "getRenderTarget", MethodType.methodType(RenderTarget.class));
        } catch (Throwable t) {
            ModpackFixes.LOGGER.warn("Could not bind Exposure BackgroundScreenshotCaptureTask for KubeJS compat: {}", t.toString());
        }
    }
}
