package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.LocatorBarLayer;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * VanillaBackport draws the locator bar background inside the experience bar layer, but the
 * waypoint markers from RenderGuiEvent.Post, where the pose is back at z=0, behind every HUD layer.
 * With the depth test on, the bar hides the 5px coloured middle of each marker and leaves only its
 * black outline. That event also fires while the HUD is hidden with F1.
 * Skips those event listeners and draws the same things from {@link LocatorBarLayer} instead.
 * Upstream: VanillaBackport issue #531 and PR #541. The PR lifts the markers to a fixed z=3000, which
 * is still behind the experience bar once enough mods register GUI layers below it (200 z each).
 */
@Mixin(
        targets = "com.blackgear.vanillabackport.client.api.modules.waypoints.LocatorBarRenderer",
        remap = false
)
public abstract class VanillaBackportLocatorBarMixin implements LocatorBarLayer.Renderer {
    @Shadow(remap = false)
    public abstract void renderBackground(GuiGraphics graphics);

    @Shadow(remap = false)
    public abstract void renderWaypoints(GuiGraphics graphics);

    @Shadow(remap = false)
    private boolean shouldHideBackgroundForHud() {
        throw new AssertionError();
    }

    @Inject(method = "<init>()V", at = @At("RETURN"), remap = false)
    private void modpackFixes$captureRenderer(CallbackInfo ci) {
        LocatorBarLayer.setRenderer(this);
    }

    /** bootstrap() only registers the two RenderGuiEvent.Post listeners replaced by the layer. */
    @Inject(method = "bootstrap()V", at = @At("HEAD"), cancellable = true, remap = false)
    private static void modpackFixes$skipPostGuiListeners(CallbackInfo ci) {
        ci.cancel();
    }

    @Override
    public void modpackFixes$renderLocatorBar(GuiGraphics graphics) {
        // With an experience or jump bar on screen, VanillaBackport draws the background there.
        if (!this.shouldHideBackgroundForHud()) {
            this.renderBackground(graphics);
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 1.0F);
        this.renderWaypoints(graphics);
        graphics.pose().popPose();
    }
}
