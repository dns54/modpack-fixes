package com.dns54.modpackfixes.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Arrays;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Ascended Quark's wood modules turn themselves off when Every Compat is installed, which removes
 * their recipes but leaves their blocks registered. Every Compat sees those blocks and skips making
 * its own, so neither mod provides a recipe. Drops "everycomp" from the anti-overlap list of Ascended
 * Quark's modules, so they stay on and Every Compat keeps deferring to them.
 */
@Mixin(targets = "org.violetmoon.zeta.module.TentativeModule", remap = false)
public abstract class AscendedQuarkAntiOverlapMixin {
    @ModifyExpressionValue(
            method = "from",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/violetmoon/zeta/module/ZetaLoadModuleAnnotationData;antiOverlap()[Ljava/lang/String;",
                    remap = false
            ),
            remap = false
    )
    private static String[] modpackFixes$ignoreEveryCompat(String[] antiOverlap, @Local(ordinal = 0) Class<?> moduleClass) {
        if (!moduleClass.getName().startsWith("org.razordevs.ascended_quark.")) {
            return antiOverlap;
        }
        return Arrays.stream(antiOverlap).filter(modId -> !"everycomp".equals(modId)).toArray(String[]::new);
    }
}
