package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.LodestoneDepth;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import net.minecraft.client.renderer.texture.TextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lodestone particles that are drawn directly can still sample the depth copy through their shader. */
@Mixin(targets = "team.lodestar.lodestone.systems.particle.render_types.LodestoneWorldParticleRenderType", remap = false)
public abstract class LodestoneParticleUseMixin {
    @Inject(method = "begin", at = @At("HEAD"), remap = false)
    private void modpackFixes$markDepthNeeded(
            Tesselator tesselator, TextureManager manager, CallbackInfoReturnable<BufferBuilder> cir) {
        LodestoneDepth.markNeeded();
    }
}
