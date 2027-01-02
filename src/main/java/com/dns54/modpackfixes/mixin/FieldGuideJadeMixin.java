package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.FieldGuideHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Field Guide looks up whether the Jade target is undiscovered on every tooltip update, but only uses
 * the answer when {@code hideUndiscoveredInJade} is on. Skips the lookup while it is off.
 */
@Mixin(targets = "com.evandev.fieldguide.compat.jade.JadeCompat", remap = false)
public abstract class FieldGuideJadeMixin {
    @Inject(
            method = "isLocked(Lsnownee/jade/api/Accessor;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 0,
            remap = false
    )
    private static void modpackFixes$skipUnusedLookup(CallbackInfoReturnable<Boolean> cir) {
        if (!FieldGuideHelper.hidesUndiscoveredInJade()) {
            cir.setReturnValue(false);
        }
    }
}
