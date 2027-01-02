package com.dns54.modpackfixes.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import com.dns54.modpackfixes.SableLayers;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sable sets up a full shader pass after every terrain layer, even when there is no sub-level to draw. */
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer", priority = 1500, remap = false)
public abstract class SableEmptyLayerMixin {
    @Shadow
    private ClientLevel level;

    @TargetHandler(
            mixin = "dev.ryanhcode.sable.mixin.sublevel_render.impl.sodium.SodiumWorldRendererMixin",
            name = "sable$drawRenderSources"
    )
    @Inject(method = "@MixinSquared:Handler", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void modpackFixes$skipWithoutSubLevels(CallbackInfo ci) {
        if (SableLayers.canSkip(this.level)) {
            ci.cancel();
        }
    }
}
