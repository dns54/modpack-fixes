package com.dns54.modpackfixes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Replicates the JEI internal-plugin side of EMI PR #1277 (fixes emilyploszaj/emi#1272).
 * When both EMI and JEI are installed, disables JEI's internal tag recipe categories and
 * tag recipe generation in JeiInternalPlugin while keeping IngredientInfoRecipeCategory intact
 * for EMI's info recipe integration.
 */
@Mixin(
        targets = "mezz.jei.library.plugins.jei.JeiInternalPlugin",
        remap = false
)
public abstract class JeiInternalPluginMixin {
    @WrapOperation(
            method = "registerCategories(Lmezz/jei/api/registration/IRecipeCategoryRegistration;)V",
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lmezz/jei/common/config/IClientConfig;showTagRecipesEnabled()Lnet/mezzdev/config/api/value/IConfigValue;"
                    )
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/lang/Boolean;booleanValue()Z",
                    ordinal = 0
            ),
            require = 0,
            remap = false
    )
    private boolean modpackFixes$disableJeiTagCategoriesWithEmi(Boolean value, Operation<Boolean> original) {
        return false;
    }

    @WrapOperation(
            method = "registerRecipes(Lmezz/jei/api/registration/IRecipeRegistration;)V",
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lmezz/jei/common/config/IClientConfig;showTagRecipesEnabled()Lnet/mezzdev/config/api/value/IConfigValue;"
                    )
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/lang/Boolean;booleanValue()Z",
                    ordinal = 0
            ),
            require = 0,
            remap = false
    )
    private boolean modpackFixes$disableJeiTagRecipesWithEmi(Boolean value, Operation<Boolean> original) {
        return false;
    }
}
