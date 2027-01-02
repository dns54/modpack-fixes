package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.LodestoneDepth;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Something queued geometry in a Lodestone buffer, so the next draw needs the scene depth. */
@Mixin(targets = "team.lodestar.lodestone.systems.rendering.buffer.LodestoneBufferSource", remap = false)
public abstract class LodestoneBufferUseMixin {
    @Inject(
            method = "getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;",
            at = @At("HEAD"),
            remap = false
    )
    private void modpackFixes$markDepthNeeded(RenderType renderType, CallbackInfoReturnable<VertexConsumer> cir) {
        LodestoneDepth.markNeeded();
    }
}
