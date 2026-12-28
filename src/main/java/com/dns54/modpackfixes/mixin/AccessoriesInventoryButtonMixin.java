package com.dns54.modpackfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hides the button Accessories adds to the survival and creative inventories, which has no config
 * toggle and overlaps Apothic Attributes' button in its default position. {@code initLayer} only
 * registers that button's owo-lib layer, so the Accessories keybind and screen are unaffected.
 * Gated on The Aether, whose own button (left alone here) still opens the accessories menu.
 */
@Mixin(
        targets = "io.wispforest.accessories.client.AccessoriesClient",
        remap = false
)
public abstract class AccessoriesInventoryButtonMixin {
    @Inject(method = "initLayer()V", at = @At("HEAD"), cancellable = true, remap = false)
    private static void modpackFixes$hideInventoryButton(CallbackInfo ci) {
        ci.cancel();
    }
}
