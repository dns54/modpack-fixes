package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.ExposureCompatHelper;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restores Exposure's KubeJS screenshot-capture compatibility mixin.
 * Exposure targets the old class name KubeJSGameClientEventHandler, which was renamed to
 * KubeJSClientEventHandler in KubeJS 2101.7.x; because KubeJS binds the main RenderTarget
 * during AFTER_SKY, Exposure's offscreen capture target must be rebound on return.
 */
@Mixin(
        targets = "dev.latvian.mods.kubejs.client.KubeJSClientEventHandler",
        remap = false
)
public abstract class ExposureKubeJSCompatMixin {
    @Inject(
            method = "worldRender(Lnet/neoforged/neoforge/client/event/RenderLevelStageEvent;)V",
            at = @At("RETURN"),
            remap = false
    )
    private static void modpackFixes$rebindExposureRenderTarget(RenderLevelStageEvent event, CallbackInfo ci) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            ExposureCompatHelper.rebindIfCapturing();
        }
    }
}
