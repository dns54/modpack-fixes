package com.dns54.modpackfixes.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Velvet copies the scene depth after every frame for mods that read it through
 * {@code getStillDepthMap}. Skips the copy until something asks for that texture, then copies every
 * frame as before. Both targets are added by Velvet's own mixin, so this one needs a higher priority
 * number than Velvet's default 1000.
 */
@Mixin(value = RenderTarget.class, priority = 1500)
public abstract class VelvetDepthCopyMixin {
    @Unique
    private boolean modpackFixes$depthMapRequested;

    @Inject(method = "getStillDepthMap()I", at = @At("HEAD"), remap = false)
    private void modpackFixes$markDepthMapRequested(CallbackInfoReturnable<Integer> cir) {
        this.modpackFixes$depthMapRequested = true;
    }

    @Redirect(
            method = "freezeDepthMap()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glCopyTexSubImage2D(IIIIIIII)V",
                    remap = false
            ),
            require = 0,
            remap = false
    )
    private void modpackFixes$copyOnlyWhenRequested(
            int target, int level, int xOffset, int yOffset, int x, int y, int width, int height) {
        if (this.modpackFixes$depthMapRequested) {
            GL11.glCopyTexSubImage2D(target, level, xOffset, yOffset, x, y, width, height);
        }
    }
}
