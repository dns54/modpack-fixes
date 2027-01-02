package com.dns54.modpackfixes.mixin;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.PostChain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Minecraft draws the glowing outline layer over the whole screen every frame, even when it is empty.
 * Skips only that draw, unless the outline effect ran since the last one.
 */
@Mixin(LevelRenderer.class)
public abstract class EntityOutlineBlitMixin {
    @Shadow
    private PostChain entityEffect;

    @Unique
    private boolean modpackFixes$outlineDrawn;

    @ModifyReceiver(
            method = "renderLevel",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/PostChain;process(F)V")
    )
    private PostChain modpackFixes$markOutlineDrawn(PostChain chain, float partialTicks) {
        if (chain == this.entityEffect) {
            this.modpackFixes$outlineDrawn = true;
        }
        return chain;
    }

    @WrapWithCondition(
            method = "doEntityOutline",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/RenderTarget;blitToScreen(IIZ)V")
    )
    private boolean modpackFixes$skipEmptyOutline(RenderTarget target, int width, int height, boolean disableBlend) {
        if (this.modpackFixes$outlineDrawn) {
            this.modpackFixes$outlineDrawn = false;
            return true;
        }
        // The state the draw would have left behind.
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.viewport(0, 0, width, height);
        return false;
    }
}
