package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.LodestoneDepth;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lodestone copies the scene depth every frame, even when nothing of its own is drawn. Skips only the
 * copy itself: the target is still created and the main framebuffer is still bound afterwards.
 */
@Mixin(targets = "team.lodestar.lodestone.handlers.LodestoneRenderHandler", remap = false)
public abstract class LodestoneDepthCopyMixin {
    @WrapWithCondition(
            method = "copyDepthBuffer",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/pipeline/RenderTarget;copyDepthFrom(Lcom/mojang/blaze3d/pipeline/RenderTarget;)V",
                    remap = false
            ),
            require = 0,
            remap = false
    )
    private static boolean modpackFixes$copyOnlyWhenUsed(RenderTarget depthCache, RenderTarget source) {
        return LodestoneDepth.consume();
    }
}
