package com.dns54.modpackfixes.mixin;

import com.dns54.modpackfixes.ScorchfulPoiFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents Scorchful's SPointsOfInterest#initialize from replacing PoiTypes.LEATHERWORKER's
 * matchingStates set with an ImmutableSet via accessor mixin, which destroys NeoForge's
 * PoiStateSet wrapper and breaks ExtendPoiTypesEvent for other mods (e.g. Amendments' cauldrons).
 * Scorchful's SAND_CAULDRONS are registered properly via ExtendPoiTypesEvent in ScorchfulPoiFix.
 */
@Mixin(
        targets = "com.github.thedeathlycow.scorchful.registry.SPointsOfInterest",
        remap = false
)
public abstract class ScorchfulPointsOfInterestMixin {
    @Inject(method = "initialize()V", at = @At("HEAD"), cancellable = true, remap = false)
    private static void modpackFixes$deferPoiRegistrationToNeoForgeEvent(CallbackInfo ci) {
        ScorchfulPoiFix.markLegacyInitCancelled();
        ci.cancel();
    }
}
